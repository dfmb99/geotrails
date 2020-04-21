package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Entities.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.buildToken;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.handleHeaders;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CredentialsDTO;
import pt.unl.fct.di.apdc.geotrails.utils.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.utils.ConflictException;
import pt.unl.fct.di.apdc.geotrails.utils.ForbiddenException;
import pt.unl.fct.di.apdc.geotrails.utils.NotAcceptableException;
import pt.unl.fct.di.apdc.geotrails.utils.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.utils.UnauthorizedException;
import pt.unl.fct.di.apdc.geotrails.utils.UserRepository;

@Service
public class UserService {

	@Autowired
	private UserRepository repository;

	private static final Logger log = LoggerFactory.getLogger(UserService.class);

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
		log.info("User logged out.");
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
}