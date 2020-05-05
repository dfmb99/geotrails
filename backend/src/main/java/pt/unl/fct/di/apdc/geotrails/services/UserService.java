package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.EXPIRED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.JWT_TYPE;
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
import java.util.Base64;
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
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CredentialsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ForbiddenException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptableException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.exceptions.UnauthorizedException;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageType;
import pt.unl.fct.di.apdc.geotrails.utils.Notifications;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
public class UserService {

	@Autowired
	private UserRepository repository;

	@Autowired
	private LogRepository logs;

	@Transactional
	public Optional<Void> register(UserDAO user, HttpServletRequest request, HttpServletResponse response) {
		if (request.getHeader(OS) == null)
			throw new NotAcceptableException(noHeader(OS));
		if(request.getHeader(LANG) == null)
			throw new NotAcceptableException(noHeader(LANG));
		if (repository.existsById(user.getUsername()))
			throw new ConflictException(alreadyExists(USER, user.getUsername()));
		if (repository.existsByEmail(user.getEmail()))
			throw new ConflictException(alreadyExists(USER, user.getEmail()));
		String uuid = UUID.randomUUID().toString();
		String token = buildToken(user, uuid, request);
		user.addUUID(uuid);
		logs.save(new LogDAO(user.getUsername(), request));
		Notifications.confirmationEmail(user.getUsername(), user.getEmail(), request.getHeader(LANG));
		repository.save(user);
		log.info(created(USER, user.getUsername()));
		handleHeaders("Bearer: " + token, response);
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
		Optional<UserDAO> user = repository.findById(username);
		if (user.isPresent()) {
			log.info(got(USER, username));
			return user.get();
		} else
			throw new NotFoundException(notFound(USER, username));
	}

	@Transactional
	public Optional<UserDAO> update(String username, UserDTO update) {
		UserDAO user = getUser(username);
		user.merge(update);
		log.info(modified(USER, username));
		repository.save(user);
		return of(user);
	}

	@Transactional
	public Optional<UserDAO> updatePassword(String username, String oldPassword, String password) {
		UserDAO user = getUser(username);
		if (!user.getHashedPassword().equals(DigestUtils.sha512Hex(oldPassword)))
			throw new ForbiddenException(WRONG_PWD);
		user.setHashedPassword(DigestUtils.sha512Hex(password));
		log.info(modified(USER, username));
		repository.save(user);
		return of(user);
	}

	@Transactional
	public Optional<UserDAO> updateEmail(String username, String email, HttpServletRequest request) {
		UserDAO user = getUser(username);
		user.setEmail(email);
		user.setConfirmed(false);
		Notifications.resetEmail(username, user.getEmail(), request.getHeader(LANG));
		log.info(modified(USER, username));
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
		UserDAO user = getUser(username);
		user.setConfirmed(true);
		log.info(modified(USER, username));
		repository.save(user);
		return empty();
	}

	@Async
	public Optional<Void> deletePic(String username) {
		CloudStorage.delete(username, CloudStorageFolder.PROFILE_PICS);
		return empty();
	}

	@Async
	public Optional<String> profilePic(String username, MultipartFile file) {
		getUser(username);
		return of(CloudStorage.uploadPublic(username, CloudStorageFolder.PROFILE_PICS, CloudStorageType.IMAGES, file));
	}

	@Async
	public Future<Page<UserDAO>> find(String by, String value, Integer page, Integer size, String order) {
		Pageable pageable = Utils.usersPage(by, page, size, order);
		switch (by) {
		case "id":
			return new AsyncResult<Page<UserDAO>>(repository.findAll(pageable));
		case "name":
			return new AsyncResult<Page<UserDAO>>(repository.findByName(value, pageable));
		case "role":
			return new AsyncResult<Page<UserDAO>>(repository.findByRole(Integer.parseInt(value), pageable));
		}
		return null;
	}
}