package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.CONFIRM;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.EXPIRED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.JWT_TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.RESETPWD;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.WRONG_PWD;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.AUTH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.LANG;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.OS;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.ID;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.NAME;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.logged;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.modified;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.buildToken;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.handleHeaders;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Future;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.google.gson.Gson;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CredentialsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.EmailChangeDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PasswordChangeDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ForbiddenException;
import pt.unl.fct.di.apdc.geotrails.exceptions.LockedException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptableException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.exceptions.UnauthorizedException;
import pt.unl.fct.di.apdc.geotrails.exceptions.UpdateRequiredException;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Notifications;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Slf4j
@Service
public class UserService {

	@Autowired
	private UserRepository repository;

	@Autowired
	private LogRepository logs;

	@Autowired
	private Gson g;

	@Transactional
	public Optional<Void> register(UserDAO user, HttpServletRequest request) {
		if (request.getHeader(OS) == null)
			throw new NotAcceptableException(noHeader(OS));
		if (request.getHeader(LANG) == null)
			throw new NotAcceptableException(noHeader(LANG));
		if (repository.existsById(user.getUsername()))
			throw new ConflictException(alreadyExists(USER, user.getUsername()));
		if (repository.existsByEmail(user.getEmail()))
			throw new ConflictException(alreadyExists(USER, user.getEmail()));
		logs.save(new LogDAO(user.getUsername(), request));
		Notifications.confirmationEmail(user.getUsername(), user.getEmail(), request.getHeader(LANG));
		repository.save(user);
		log.info(created(USER, user.getUsername()));
		return empty();
	}

	@SuppressWarnings("unchecked")
	public Optional<Void> registerWith(String type, HttpServletRequest request) {
		if (request.getHeader(OS) == null)
			throw new NotAcceptableException(noHeader(OS));
		if (request.getHeader(LANG) == null)
			throw new NotAcceptableException(noHeader(LANG));
		if (request.getHeader(AUTH) == null)
			throw new NotAcceptableException(noHeader(AUTH));
		String token = new String(Base64.getDecoder().decode(request.getHeader(AUTH)), StandardCharsets.UTF_8);
		Map<String, Object> data = g.fromJson(token, HashMap.class);
		UserDAO user = null;
		switch (type) {
		case "google":
			user = fromGoogle(data);
			break;
		case "facebook":
			user = fromFacebook(data);
			break;
		case "instagram":
			user = fromInstagram(data);
			break;
		case "twitter":
			user = fromTwitter(data);
			break;
		}
		
		return empty();
	}

	@Transactional
	public Optional<Void> login(CredentialsDTO credentials, HttpServletRequest request, HttpServletResponse response) {
		if (credentials == null || credentials.getPassword() == null || credentials.getUsername() == null)
			throw new BadRequestException(BAD_REQUEST);
		if (request.getHeader(OS) == null)
			throw new NotAcceptableException(noHeader(OS));
		UserDAO me = getUser(credentials.getUsername());
		if (!me.getHashedPassword().equals(DigestUtils.sha512Hex(credentials.getPassword())))
			throw new ForbiddenException(WRONG_PWD);
		String uuid = UUID.randomUUID().toString();
		String token = buildToken(me, uuid, request);
		me.addUUID(uuid);
		repository.save(me);
		logs.save(new LogDAO(credentials.getUsername(), request));
		log.info(logged(me.getUsername(), "in"));
		handleHeaders("Bearer: " + token, response);
		return empty();
	}

	@Transactional
	public Optional<Void> logout(HttpServletRequest request, HttpServletResponse response) {
		String auth = request.getHeader(AUTH);
		if (auth == null)
			throw new NotAcceptableException(noHeader(AUTH));
		auth = auth.substring(7);
		String ip = Base64.getEncoder().encodeToString(Utils.mix(request.getRemoteAddr()));
		Claims claims = Jwts.parser().setSigningKey(ip).parseClaimsJws(auth).getBody();
		UserDAO me = getUser((String) claims.get(NAME));
		String uuid = (String) claims.get(ID);
		me.removeUUID(uuid);
		if (claims.getExpiration().getTime() < System.currentTimeMillis())
			throw new UnauthorizedException(EXPIRED);
		if (!((String) claims.get(TYPE)).equals(request.getHeader(OS)))
			throw new ForbiddenException(JWT_TYPE);
		repository.save(me);
		log.info(logged(me.getUsername(), "out"));
		handleHeaders(null, response);
		return empty();
	}

	public UserDAO getUser(String username) {
		Optional<UserDAO> user = doGet(username);
		if (user.isPresent()) {
			log.info(got(USER, username));
			UserDAO u = user.get();
			if (!u.getConfirmed())
				throw new LockedException(CONFIRM);
			if (u.getBlocked())
				throw new UpdateRequiredException(RESETPWD);
			u.setPhoto(CloudStorage.getPublic(username, CloudStorageFolder.PROFILE_PICS, null));
			return u;
		} else
			throw new NotFoundException(notFound(USER, username));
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
			throw new ForbiddenException(WRONG_PWD);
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
			throw new ForbiddenException("UUID not found.");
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

	@Transactional
	public Optional<Void> deleteUser(String username) {
		UserDAO me = getUser(username);
		repository.delete(me);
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
			throw new UnauthorizedException(
					String.format("The user %s doesn't have credentials enough to do that.", username));
		promoted.setRole(role);
		repository.save(promoted);
		return empty();
	}

	public Optional<Void> deletePic(String username) {
		CloudStorage.delete(username, CloudStorageFolder.PROFILE_PICS, null);
		return empty();
	}

	@Async
	public Future<String> profilePic(String username, MultipartFile file) {
		getUser(username);
		return new AsyncResult<>(CloudStorage.uploadPublic(username, CloudStorageFolder.PROFILE_PICS, null, file));
	}

	@Async
	public Future<Page<UserDAO>> find(String by, String value, Integer page, Integer size, String order) {
		Pageable pageable = Utils.usersPage(by, page, size, order);
		switch (by) {
		case "username":
			return new AsyncResult<Page<UserDAO>>(repository.findAll(pageable));
		case "name":
			return new AsyncResult<Page<UserDAO>>(repository.findByName(value, pageable));
		case "role":
			return new AsyncResult<Page<UserDAO>>(repository.findByRole(Integer.parseInt(value), pageable));
		}
		return null;
	}

	private Optional<UserDAO> doGet(String username) {
		return repository.findById(username);
	}
	
	private static UserDAO fromGoogle(Map<String, Object> data) {
		String username = data.get("username").toString();
		String name = data.get("name").toString();
		String email = data.get("email").toString();
		String photo = data.get("photo").toString();
		return UserDAO.newInstance(username, name, email, photo, "google");
	}

	/**
	 * https://www.youtube.com/watch?v=_9HWMwr8VlM
	 */
	private static UserDAO fromFacebook(Map<String, Object> data) {
		String username = data.get("username").toString();
		String name = data.get("name").toString();
		String email = data.get("email").toString();
		String photo = data.get("photo").toString();
		return UserDAO.newInstance(username, name, email, photo, "facebook");
	}

	private static UserDAO fromInstagram(Map<String, Object> data) {
		String username = data.get("username").toString();
		String name = data.get("name").toString();
		String email = data.get("email").toString();
		String photo = data.get("photo").toString();
		return UserDAO.newInstance(username, name, email, photo, "instagram");
	}

	private static UserDAO fromTwitter(Map<String, Object> data) {
		String username = data.get("username").toString();
		String name = data.get("name").toString();
		String email = data.get("email").toString();
		String photo = data.get("photo").toString();
		return UserDAO.newInstance(username, name, email, photo, "twitter");
	}
}