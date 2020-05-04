package pt.unl.fct.di.apdc.geotrails.utils;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.EXPIRED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.JWT_TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNAUTHORIZED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNKNOWN;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.AUTH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.OS;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.ID;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.NAME;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.ROLE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.TYPE;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.google.cloud.language.v1.Document;
import com.google.cloud.language.v1.Document.Type;
import com.google.cloud.language.v1.LanguageServiceClient;
import com.google.cloud.language.v1.Sentiment;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ForbiddenException;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServerException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptableException;
import pt.unl.fct.di.apdc.geotrails.exceptions.UnauthorizedException;

public class Utils {

	public static int DURATION = 1000 * 60 * 60 * 15;
	private static final String SUBJECT = "Json Web Token for APDC Project";
	private static final byte[] JUNK = "5NUoFVk693LjF1USeYwKaA==".getBytes();

	public static String toString(LocalDateTime date) {
		return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(date);
	}

	public static <T> ResponseEntity<T> asResponse(Optional<T> param) {
		if (!param.isPresent())
			return ResponseEntity.status(HttpStatus.OK).build();
		else
			return ResponseEntity.status(HttpStatus.OK).body(param.get());
	}

	public static <T> ResponseEntity<T> asResponse(T param) {
		if (param == null)
			return ResponseEntity.status(HttpStatus.OK).build();
		else
			return ResponseEntity.status(HttpStatus.OK).body(param);
	}

	public static String buildToken(UserDAO user, String uuid, HttpServletRequest request) {
		return Jwts.builder().claim(ROLE, user.getRole()).claim(NAME, user.getUsername())
				.claim(TYPE, request.getHeader(OS)).claim(ID, uuid).setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + DURATION)).setSubject(SUBJECT)
				.signWith(SignatureAlgorithm.HS512, Base64.getEncoder().encodeToString(mix(request.getRemoteAddr())))
				.compact();
	}

	public static void handleHeaders(String token, HttpServletResponse response) {
		if (response.containsHeader(AUTH))
			response.setHeader(AUTH, token);
		else
			response.addHeader(AUTH, token);
	}

	public static void validate(HttpServletRequest request, HttpServletResponse response, int role) {
		String auth = request.getHeader(AUTH);
		if (auth == null)
			throw new NotAcceptableException(noHeader(AUTH));
		auth = auth.substring(7);
		String ip = Base64.getEncoder().encodeToString(request.getRemoteAddr().getBytes());
		Claims claims = Jwts.parser().setSigningKey(mix(ip)).parseClaimsJws(auth).getBody();
		int theRole = (int) claims.get(ROLE);
		if (theRole < role)
			throw new UnauthorizedException(UNAUTHORIZED);
		if (claims.getExpiration().getTime() < System.currentTimeMillis())
			throw new UnauthorizedException(EXPIRED);
		String type = (String) claims.get(TYPE);
		if (type.equals(request.getHeader(OS)))
			throw new ForbiddenException(JWT_TYPE);
		claims.setExpiration(new Date(System.currentTimeMillis() + DURATION));
		auth = Jwts.builder().setClaims(claims).setSubject(SUBJECT).signWith(SignatureAlgorithm.HS512, mix(ip))
				.compact();
		handleHeaders(auth, response);
	}

	public static Page<UserDTO> toDTO(Page<UserDAO> page) {
		List<UserDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(new UserDTO(obj)));
		return new PageImpl<UserDTO>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static byte[] mix(String ip) {
		byte[] ipBytes = ip.getBytes();
		byte[] mixed = new byte[ipBytes.length * 2];
		for (int i = 0, j = 0, k = 0; i < mixed.length; i++)
			if (i % 2 == 0)
				mixed[i] = ipBytes[j++];
			else
				mixed[i] = JUNK[k++];
		return mixed;
	}

	public static Sentiment evaluate(String text) {
		try (LanguageServiceClient client = LanguageServiceClient.create()) {
			Document document = Document.newBuilder().setContent(text).setType(Type.PLAIN_TEXT).build();
			return client.analyzeSentiment(document).getDocumentSentiment();
		} catch (IOException e) {
			throw new InternalServerException(UNKNOWN);
		}
	}

	private static final List<String> users = Arrays.asList("username", "name", "email", "role");
	private static final List<String> logs = Arrays.asList("key", "username");

	public static Pageable usersPage(Integer page, Integer size, String order) {
		return verifyPage(users, page, size, order);
	}

	public static Pageable logsPage(Integer page, Integer size, String order) {
		return verifyPage(logs, page, size, order);
	}

	private static Pageable verifyPage(List<String> collection, Integer page, Integer size, String order) {
		if (!collection.contains(order))
			throw new BadRequestException("");
		if (size < 5 || size > 25)
			throw new BadRequestException("");
		return PageRequest.of(page, size, Sort.by(order));
	}
}