package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.CONFIRM;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.EXPIRED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.JWT_TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.RESETPWD;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.WRONG_PWD;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BANNED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.missing;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.AUTH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.LANG;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.OS;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.ID;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.NAME;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.PATH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.logged;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.modified;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.buildToken;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.handleHeaders;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Future;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.google.cloud.language.v1.Sentiment;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathFollowerDAO;
import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CredentialsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.EmailChangeDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PasswordChangeDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Conflict409Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Forbidden403Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.ImATeapot418Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Locked423Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Unauthorized401Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.UpdateRequired426Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.NotificationRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathFollowRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuizzRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.SentimentAnalysisRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Notifications;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;
import pt.unl.fct.di.apdc.geotrails.utils.types.BadSentiment;

@Slf4j
@Service
public class UserService {

	@Autowired
	private UserRepository repository;

	@Autowired
	private LogRepository logs;

	@Autowired
	private QuizzRepository quizzes;

	@Autowired
	private PathFollowRepository follow;

	@Autowired
	private PathRepository paths;

	@Autowired
	private NotificationRepository notifs;

	@Autowired
	private SentimentAnalysisRepository sentiments;

	@Transactional
	public Optional<Void> register(UserDAO user, HttpServletRequest request) {
		doRegisterCheck(request);
		if (repository.existsById(user.getUsername()))
			throw new Conflict409Exception(alreadyExists(USER, "username", user.getUsername()));
		if(repository.existsByEmail(user.getEmail()))
				throw new Conflict409Exception(alreadyExists(USER, "email", user.getEmail()));
		String lang = request.getHeader(LANG);
		Notifications.confirmationEmail(user.getUsername(), user.getEmail(), lang);
		repository.save(user);
		log.info(created(USER, user.getUsername()));
		sentiment(user.getUsername(), user.getUsername(), user.getName());
		return empty();
	}

	@Transactional
	public Optional<String> with(Map<String, String> data, HttpServletRequest request, HttpServletResponse response) {
		String username = data.get("username");
		String name = data.get("name");
		String email = data.get("email");
		String type = data.get("type");
		String id = data.get("id");
		String photo = data.get("photo");
		doRegisterCheck(request);
		Optional<UserDAO> user = null;
		if (type.equals("google"))
			user = repository.findByGoogle(id);
		else
			user = repository.findByFacebook(id);
		if (!user.isPresent())
			user = repository.findByEmail(email);
		UserDAO me = null;
		if (repository.existsById(username))
			throw new Conflict409Exception(alreadyExists(USER, "username", username));
		if (!user.isPresent())
			me = UserDAO.newInstance(username, name, email, photo, type, id);
		else
			me = user.get();
		if (type.equals("google"))
			me.setGoogle(id);
		else
			me.setFacebook(id);
		if (me.getPhoto() == null)
			me.setPhoto(photo);
		String uuid = UUID.randomUUID().toString();
		me.addUUID(uuid);
		logs.save(new LogDAO(username, request));
		String token = buildToken(me, uuid, request);
		handleHeaders("Bearer: " + token, response);
		repository.save(me);
		sentiment(username, username, name);
		return me.getPhoto() == null ? empty() : of(me.getPhoto());
	}

	@Transactional
	public Optional<String> login(CredentialsDTO credentials, HttpServletRequest request,
			HttpServletResponse response) {
		if (credentials == null || credentials.getPassword() == null || credentials.getUsername() == null)
			throw new BadRequest400Exception(BAD_REQUEST);
		if (request.getHeader(OS) == null)
			throw new NotAcceptable406Exception(noHeader(OS));
		UserDAO me = getUser(credentials.getUsername());
		if (!me.getHashedPassword().equals(DigestUtils.sha512Hex(credentials.getPassword())))
			throw new Forbidden403Exception(WRONG_PWD);
		if (!me.getConfirmed())
			throw new Locked423Exception(CONFIRM);
		if (me.getBlocked())
			throw new UpdateRequired426Exception(RESETPWD);
		if (me.getBanned())
			throw new ImATeapot418Exception(BANNED);
		String uuid = UUID.randomUUID().toString();
		String token = buildToken(me, uuid, request);
		me.addUUID(uuid);
		repository.save(me);
		logs.save(new LogDAO(credentials.getUsername(), request));
		log.info(logged(me.getUsername(), "in"));
		handleHeaders("Bearer: " + token, response);
		return me.getPhoto() == null ? empty() : of(me.getPhoto());
	}

	@Transactional
	public Optional<Void> logout(HttpServletRequest request, HttpServletResponse response) {
		String auth = request.getHeader(AUTH);
		if (auth == null)
			throw new NotAcceptable406Exception(noHeader(AUTH));
		auth = auth.substring(7);
		Claims claims = Jwts.parser().setSigningKey(Utils.JUNK).parseClaimsJws(auth).getBody();
		UserDAO me = getUser((String) claims.get(NAME));
		String uuid = (String) claims.get(ID);
		me.removeUUID(uuid);
		if (claims.getExpiration().getTime() < System.currentTimeMillis())
			throw new Unauthorized401Exception(EXPIRED);
		if (!((String) claims.get(TYPE)).equals(request.getHeader(OS)))
			throw new Forbidden403Exception(JWT_TYPE);
		repository.save(me);
		log.info(logged(me.getUsername(), "out"));
		handleHeaders(null, response);
		return empty();
	}

	public Optional<Void> checkValid(String username) {
		UserDAO me = getUser(username);
		if (!me.getConfirmed())
			throw new Locked423Exception(CONFIRM);
		if (me.getBlocked())
			throw new UpdateRequired426Exception(RESETPWD);
		if (me.getBanned())
			throw new ImATeapot418Exception(BANNED);
		return empty();
	}
	
	@Cacheable("users") 
	public UserDAO getUser(String username) {
		Optional<UserDAO> user = doGet(username);
		if (user.isPresent()) {
			log.info(got(USER, username));
			return user.get();
		} else
			throw new NotFound404Exception(notFound(USER, username));
	}

	@Transactional
	public Optional<UserDAO> update(UserDTO update) {
		UserDAO user = getUser(update.getUsername());
		user.merge(update);
		log.info(modified(USER, update.getUsername()));
		repository.save(user);
		return of(user);
	}

	@Transactional
	public Optional<UserDAO> updatePassword(PasswordChangeDTO change) {
		UserDAO user = getUser(change.getUsername());
		if (!user.getHashedPassword().equals(DigestUtils.sha512Hex(change.getOld())))
			throw new Forbidden403Exception(WRONG_PWD);
		user.setHashedPassword(DigestUtils.sha512Hex(change.getPwd()));
		log.info(modified(USER, change.getUsername()));
		repository.save(user);
		return of(user);
	}

	@Transactional
	public Optional<Void> resetPassword(String username, String lang) {
		UserDAO user = getUser(username);
		user.setBlocked(true);
		user.getUuids().clear();
		String uuid = UUID.randomUUID().toString();
		String token = uuid + "," + Utils.encode(user.getUsername());
		user.addUUID(uuid);
		Notifications.resetPassword(token, user.getEmail(), lang);
		repository.save(user);
		return empty();
	}

	@Transactional
	public Optional<Void> doResetPassword(String token, String pwd) {
		String[] tokenizer = token.split(",");
		String uuid = tokenizer[0].trim();
		String username = Utils.decode(tokenizer[1].trim());
		UserDAO user = doGet(username).get();
		if (!user.getUuids().contains(uuid))
			throw new Forbidden403Exception("UUID not found.");
		user.setHashedPassword(DigestUtils.sha512Hex(pwd));
		user.setBlocked(false);
		repository.save(user);
		return empty();
	}

	@Transactional
	public Optional<UserDAO> updateEmail(EmailChangeDTO change, HttpServletRequest request) {
		UserDAO user = doGet(change.getUsername()).get();
		user.setEmail(change.getEmail());
		user.setConfirmed(false);
		Notifications.resetEmail(change.getUsername(), user.getEmail(), request.getHeader(LANG));
		log.info(modified(USER, change.getUsername()));
		repository.save(user);
		return of(user);
	}

	public Optional<Void> resendEmail(String username, HttpServletRequest request) {
		UserDAO user = doGet(username).get();
		Notifications.resetEmail(username, user.getEmail(), request.getHeader(LANG));
		return empty();
	}

	@Transactional
	public Optional<Void> deleteUser(String username) {
		UserDAO me = getUser(username);
		repository.delete(me);
		List<PathDAO> deleted = paths.deleteByOwner(username);
		try {
			follow.deleteByUsername(username);
			deleted.forEach(d -> follow.deleteByPath(d.getId()));
			quizzes.deleteByOwner(username);
		} catch (EmptyResultDataAccessException e) {}
		log.info(deleted(USER, username));
		return empty();
	}

	@Transactional
	public Optional<Void> confirmEmail(String username) {
		UserDAO user = doGet(username).get();
		user.setConfirmed(true);
		log.info(modified(USER, username));
		repository.save(user);
		return empty();
	}

	@Transactional
	public Optional<Void> promote(String promotee, String username, Integer role) {
		UserDAO promoter = doGet(promotee).get();
		UserDAO promoted = getUser(username);
		if (promoter.getRole() <= role)
			throw new Unauthorized401Exception(
					String.format("The user %s doesn't have credentials enough to do that.", username));
		promoted.setRole(role);
		repository.save(promoted);
		return empty();
	}

	@Transactional
	public Optional<Void> deletePic(String username) {
		UserDAO user = getUser(username);
		user.setPhoto(null);
		repository.save(user);
		CloudStorage.delete(user.getEmail(), CloudStorageFolder.PROFILE_PICS, null);
		return empty();
	}

	@Transactional
	public Optional<String> profilePic(String username, MultipartFile file) {
		UserDAO user = getUser(username);
		String url = CloudStorage.uploadPublic(user.getEmail(), CloudStorageFolder.PROFILE_PICS, null, file);
		user.setPhoto(url);
		repository.save(user);
		return of(url);
	}

	@Transactional
	public Optional<String> profilePicRaw(String username, byte[] photo) {
		UserDAO user = getUser(username);
		String url = CloudStorage.uploadPublic(user.getEmail(), CloudStorageFolder.PROFILE_PICS, null, photo);
		user.setPhoto(url);
		repository.save(user);
		return of(url);
	}

	public Optional<boolean[]> getPreferences(String username) {
		return of(getUser(username).getPreferences());
	}
	
	@Transactional
	public Optional<Void> setPreferences(String username, boolean[] preferences) {
		UserDAO user = getUser(username);
		user.setPreferences(preferences);
		log.info(modified(USER, username));
		repository.save(user);
		return empty();
	}

	private PathDAO getPath(Long id) {
		Optional<PathDAO> path = paths.findById(id);
		if (path.isPresent()) {
			log.info(got(PATH, id));
			return path.get();
		} else
			throw new FailedDependency424Exception(missing(PATH, id));
	}

	@Transactional
	public Optional<Void> followPath(String username, Long path) {
		PathDAO p = getPath(path);
		existsById(username);
		UserDAO u = doGet(username).get();
		if (follow.findByUsernameAndPath(username, path).isPresent())
			throw new Conflict409Exception("");
		if(u.getPreferences()[0]) {
			Optional<NotificationDAO> notification = notifs.findByOwnerAndType(username, 0);
			NotificationDAO notif;
			if (!notification.isPresent())
				notif = new NotificationDAO(null, p.getOwner(), null, new ArrayList<String>(), Long.toString(path),
						p.getTitle(), 0);
			else
				notif = notification.get();
			notif.setEventTime(System.currentTimeMillis());
			notif.getParams().add(0, username);
			notifs.save(notif);
		}
		follow.save(PathFollowerDAO.newInstance(path, username, p.getTitle()));
		return empty();
	}

	@Transactional
	public Optional<Void> unfollowPath(String username, Long path) {
		Optional<PathFollowerDAO> opt = follow.findByUsernameAndPath(username, path);
		if (!opt.isPresent())
			throw new NotFound404Exception("");
		follow.delete(opt.get());
		return empty();
	}

	@Transactional
	public Optional<Void> deleteNotif(Long id) {
		notifs.deleteById(id);
		return empty();
	}

	@Async
	public Future<Page<NotificationDAO>> myNotifs(String username, Integer page, Integer size) {
		return new AsyncResult<Page<NotificationDAO>>(notifs.findByOwner(username, PageRequest.of(page, size)));
	}

	@Async
	public Future<Page<PathDAO>> followed(String username, Integer page, Integer size) {
		Page<PathFollowerDAO> followed = follow.findByUsername(username,
				Utils.followsPage(page, "username", size, "title", "ASC"));
		List<PathDAO> paths = new ArrayList<>(followed.getNumberOfElements());
		for (PathFollowerDAO p : followed) {
			PathDAO path = this.paths.findById(p.getPath()).get();
			path.setFavourite(true);
			paths.add(path);
		}
		return new AsyncResult<Page<PathDAO>>(
				new PageImpl<>(paths, followed.getPageable(), followed.getTotalElements()));
	}

	/**/

	@Async
	public Future<Page<UserDAO>> find(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.usersPage(by, page, size, order, orderDir);
		Page<UserDAO> users = null;
		switch (by) {
		case "username":
			users = repository.findAll(pageable);
			break;
		case "name":
			users = repository.findByName(value, pageable);
			break;
		case "role":
			users = repository.findByRole(Integer.parseInt(value), pageable);
			break;
		}
		return users == null ? null : new AsyncResult<Page<UserDAO>>(users);
	}

	private void doRegisterCheck(HttpServletRequest request) {
		if (request.getHeader(OS) == null)
			throw new NotAcceptable406Exception(noHeader(OS));
		if (request.getHeader(LANG) == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
	}

	private Optional<UserDAO> doGet(String username) {
		return repository.findById(username);
	}

	private void existsById(String owner) {
		if (!repository.existsById(owner))
			throw new FailedDependency424Exception(missing(USER, owner));
	}

	private void sentiment(String owner, String... text) {
		Optional<SentimentAnalysisDAO> opt = sentiments.findByOwner(owner);
		SentimentAnalysisDAO sentiment = null;
		for (String s : text) {
			if (s != null) {
				Sentiment sent = Utils.evaluate(s);
				if (sent.getScore() < 0f) {
					sentiment = opt.isPresent() ? opt.get()
							: new SentimentAnalysisDAO(null, owner, null, null, null, new ArrayList<BadSentiment>());
					sentiment.getOccurrences()
							.add(new BadSentiment(System.currentTimeMillis(), s, USER, (double) sent.getScore()));
				}
			}
		}
		if (sentiment != null)
			sentiments.save(sentiment);
	}
}