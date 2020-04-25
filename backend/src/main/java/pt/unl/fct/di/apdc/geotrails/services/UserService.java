package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.of;
import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Entities.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.EXPIRED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.JWT_TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.WRONG_PWD;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.AUTH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.OS;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.ID;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.NAME;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.logged;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.buildToken;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.handleHeaders;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.usersPage;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Future;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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
		if (repository.existsById(user.getUsername()))
			throw new ConflictException(alreadyExists(USER, user.getUsername()));
		String uuid = UUID.randomUUID().toString();
		String token = buildToken(user, uuid, request);
		user.addUUID(uuid);
		repository.save(user);
		logs.save(new LogDAO(user.getUsername(), request));
		log.info(created(USER, user.getUsername()));
		handleHeaders("Bearer: " + token, response);
		return empty();
	}

	@Transactional
	public Optional<Void> login(CredentialsDTO credentials, HttpServletRequest request, HttpServletResponse response) {
		if (credentials == null || credentials.getPassword() == null || credentials.getUsername() == null)
			throw new BadRequestException(BAD_REQUEST);
		UserDAO me = getUser(credentials.getUsername()).get();
		if (!me.getHashedPassword().equals(DigestUtils.sha512Hex(credentials.getPassword())))
			throw new ForbiddenException(WRONG_PWD);
		String uuid = UUID.randomUUID().toString();
		String token = buildToken(me, uuid, request);
		me.addUUID(uuid);
		repository.save(me);
		logs.save(new LogDAO(credentials.getUsername(), request));
		log.info(logged(me.getUsername(), "in"));
		handleHeaders("Bearer " + token, response);
		return empty();
	}

	@Transactional
	public Optional<Void> logout(HttpServletRequest request, HttpServletResponse response) {
		String auth = request.getHeader(AUTH);
		if (auth == null)
			throw new NotAcceptableException(noHeader(AUTH));
		auth = auth.substring(7);
		String ip = Base64.getEncoder().encodeToString(request.getRemoteAddr().getBytes());
		Claims claims = Jwts.parser().setSigningKey(ip).parseClaimsJws(auth).getBody();
		UserDAO me = getUser((String) claims.get(NAME)).get();
		String uuid = (String) claims.get(ID);
		me.removeUUID(uuid);
		if (claims.getExpiration().getTime() < System.currentTimeMillis())
			throw new UnauthorizedException(EXPIRED);
		if (!claims.get(TYPE).equals(request.getHeader(OS)))
			throw new ForbiddenException(JWT_TYPE);
		repository.save(me);
		log.info(logged(me.getUsername(), "out"));
		handleHeaders(null, response);
		return empty();
	}

	public Optional<UserDAO> getUser(String username) {
		Optional<UserDAO> user = repository.findById(username);
		if (user.isPresent())
			return user;
		else
			throw new NotFoundException(notFound(USER, username));
	}

	@Transactional
	public Optional<Void> deleteUser(String username) {
		UserDAO me = getUser(username).get();
		repository.delete(me);
		return empty();
	}

	@Async
	public Optional<String> profilePic(String username, MultipartFile file) {
		return of(CloudStorage.uploadPublic(username, CloudStorageFolder.PROFILE_PICS, CloudStorageType.IMAGES, file));
	}

	@Async
	public Future<Page<UserDAO>> findAll(Integer page, Integer size, String order) {
		return new AsyncResult<Page<UserDAO>>(repository.findAll(usersPage(page, size, order)));
	}
	
	@Async
	public Future<Page<UserDAO>> findByName(String name, Integer page, Integer size, String order) {
		return new AsyncResult<Page<UserDAO>>(repository.findByName(name, usersPage(page, size, order)));
	}

	@Async
	public Optional<Void> deletePic(String username) {
		CloudStorage.delete(username, CloudStorageFolder.PROFILE_PICS);
		return empty();
	}

	@Transactional
	public Optional<Void> confirmEmail(String username) {
		UserDAO user = getUser(username).get();
		user.setConfirmed(true);
		repository.save(user);
		return empty();
	}
}