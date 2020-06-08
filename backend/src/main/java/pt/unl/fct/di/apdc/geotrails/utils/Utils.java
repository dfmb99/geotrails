package pt.unl.fct.di.apdc.geotrails.utils;

import static be.quodlibet.boxable.HorizontalAlignment.CENTER;
import static be.quodlibet.boxable.VerticalAlignment.MIDDLE;
import static java.awt.Color.BLACK;
import static java.awt.Color.WHITE;
import static org.apache.pdfbox.pdmodel.font.PDType1Font.TIMES_BOLD;
import static org.apache.pdfbox.pdmodel.font.PDType1Font.TIMES_ROMAN;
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

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.google.cloud.language.v1.Document;
import com.google.cloud.language.v1.Document.Type;
import com.google.cloud.language.v1.LanguageServiceClient;
import com.google.cloud.language.v1.Sentiment;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuestionDAO;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CommentDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuestionDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.RatingDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ForbiddenException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ImATeapotException;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServerException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptableException;
import pt.unl.fct.di.apdc.geotrails.exceptions.UnauthorizedException;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.Align;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.PDFBuilder;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.TableCellStyle;

@Slf4j
public class Utils {

	public static long DURATION = 43200000L;
	public static long MAIL_EXPIRATION_TIME = 43200000L;
	private static Color geotrails = new Color(62, 142, 65);
	private static final String SUBJECT = "Json Web Token for APDC Project";
	private static final byte[] JUNK = "Izz+r97En5uTOWtT".getBytes();
	private static final List<String> users = Arrays.asList("username", "name", "role");
	private static final List<String> logs = Arrays.asList("key", "username");
	private static final List<String> comments = Arrays.asList("id", "owner", "path", "instant");
	private static final List<String> paths = Arrays.asList("id", "owner", "title", "diff", "euclidean", "rating");
	private static final List<String> risk = Arrays.asList("id", "location");
	private static final List<String> questions = Arrays.asList("id", "diff", "random", "verified");
	private static final List<String> games = Arrays.asList("id", "owner", "name");
	private static final List<String> ratings = Arrays.asList("id", "owner", "path");
	private static final List<String> follow = Arrays.asList("title", "username", "path");
	private static final List<String> results = Arrays.asList("id", "owner", "quizz");
	
	/**
	 * Base64 stuff
	 */

	public static String toString(LocalDateTime date) {
		return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(date);
	}

	public static String decode(String str) {
		return new String(Base64.getUrlDecoder().decode(str), StandardCharsets.UTF_8);
	}

	public static String encode(String str) {
		return new String(Base64.getUrlEncoder().encode(str.getBytes()), StandardCharsets.UTF_8);
	}

	/**
	 * JWT stuff
	 */

	public static String buildToken(UserDAO user, String uuid, HttpServletRequest request) {
		String os = request.getHeader(OS);
		long end = 0;
		if (os.contains("android"))
			end = Long.MAX_VALUE;
		else
			end = System.currentTimeMillis() + DURATION;
		return Jwts.builder().claim(ROLE, user.getRole()).claim(NAME, user.getUsername()).claim(TYPE, os)
				.claim(ID, uuid).setIssuedAt(new Date(System.currentTimeMillis())).setExpiration(new Date(end))
				.setSubject(SUBJECT)
				.signWith(SignatureAlgorithm.HS512, Base64.getEncoder().encodeToString(mix(request.getRemoteAddr())))
				.compact();
	}

	public static void handleHeaders(String token, HttpServletResponse response) {
		if (response.containsHeader(AUTH))
			response.setHeader(AUTH, token);
		else
			response.addHeader(AUTH, token);
	}

	public static Object[] validate(HttpServletRequest request, HttpServletResponse response, int role) {
		String auth = request.getHeader(AUTH);
		if (auth == null)
			throw new NotAcceptableException(noHeader(AUTH));
		auth = auth.substring(7);
		String ip = Base64.getEncoder().encodeToString(mix(request.getRemoteAddr()));
		Claims claims = Jwts.parser().setSigningKey(ip).parseClaimsJws(auth).getBody();
		int theRole = (int) claims.get(ROLE);
		if (theRole < role)
			throw new UnauthorizedException(UNAUTHORIZED);
		if (claims.getExpiration().getTime() < System.currentTimeMillis())
			throw new UnauthorizedException(EXPIRED);
		String type = (String) claims.get(TYPE);
		if (!type.equals(request.getHeader(OS)))
			throw new ForbiddenException(JWT_TYPE);
		claims.setExpiration(new Date(System.currentTimeMillis() + DURATION));
		auth = Jwts.builder().setClaims(claims).setSubject(SUBJECT).signWith(SignatureAlgorithm.HS512, ip).compact();
		handleHeaders("Bearer: " + auth, response);
		return new Object[] {claims.get(NAME), theRole};
	}

	public static byte[] mix(String ip) {
		byte[] ipBytes = ip.getBytes();
		ByteBuffer buffer = ByteBuffer.allocate(ipBytes.length + JUNK.length);
		buffer.put(JUNK, 0, 6);
		buffer.put(ipBytes);
		buffer.put(JUNK, 6, 6);
		return buffer.array();
	}

	/**
	 * Type transposition
	 */

	public static Page<UserDTO> toUserDTO(Page<UserDAO> page) {
		List<UserDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		log.info(Long.toString(page.get().count()));
		page.get().forEach((obj) -> dtos.add(UserDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static Page<CommentDTO> toCommentDTO(Page<CommentDAO> page) {
		List<CommentDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(CommentDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static Page<PathDTO> toPathDTO(Page<PathDAO> page) {
		List<PathDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(PathDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static Page<RatingDTO> toRatingDTO(Page<RatingDAO> page) {
		List<RatingDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(RatingDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}
	
	public static Page<QuestionDTO> toQuestionDTO(Page<QuestionDAO> page) {
		List<QuestionDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(QuestionDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}

	/**
	 * Google Cloud Natural Language
	 */

	public static String evaluate(String text) {
		if (text == null || text.isEmpty())
			return text;
		try (LanguageServiceClient client = LanguageServiceClient.create()) {
			Document document = Document.newBuilder().setContent(text).setType(Type.PLAIN_TEXT).build();
			Sentiment sentiment = client.analyzeSentiment(document).getDocumentSentiment();
			if (sentiment.getScore() < -0.5f) {
				throw new ImATeapotException("That is offensive!!");
			}
			return text;
		} catch (IOException e) {
			throw new InternalServerException(UNKNOWN);
		}
	}

	/**
	 * Pageables
	 */

	public static Pageable usersPage(String by, Integer page, Integer size, String order) {
		return verifyPage(users, by, page, size, order);
	}

	public static Pageable logsPage(Integer page, String by, Integer size, String order) {
		return verifyPage(logs, by, page, size, order);
	}

	public static Pageable commentsPage(String by, Integer page, Integer size, String order) {
		return verifyPage(comments, by, page, size, order);
	}

	public static Pageable pathsPage(String by, Integer page, Integer size, String order) {
		return verifyPage(paths, by, page, size, order);
	}

	public static Pageable riskPage(Integer page, String by, Integer size, String order) {
		return verifyPage(risk, by, page, size, order);
	}

	public static Pageable questionPage(Integer page, String by, Integer size, String order) {
		return verifyPage(questions, by, page, size, order);
	}

	public static Pageable gamesPage(Integer page, String by, Integer size, String order) {
		return verifyPage(games, by, page, size, order);
	}

	public static Pageable ratingsPage(Integer page, String by, Integer size, String order) {
		return verifyPage(ratings, by, page, size, order);
	}

	public static Pageable followsPage(Integer page, String by, Integer size, String order) {
		return verifyPage(follow, by, page, size, order);
	}
	
	public static Pageable resultsPage(Integer page, String by, Integer size, String order) {
		return verifyPage(results, by, page, size, order);
	}
	
	private static Pageable verifyPage(List<String> collection, String by, Integer page, Integer size, String order) {
		if (!collection.contains(by))
			throw new BadRequestException(String.format("Can only find by %s", collection.toString()));
		if (!collection.contains(order))
			throw new BadRequestException(String.format("The order should be one of %s.", collection.toString()));
		if (size < 5 || size > 25)
			throw new BadRequestException("The size should be beetween 5 and 25.");
		return PageRequest.of(page, size, Sort.by(order));
	}

	/**
	 * Pdf
	 */

	private static final Function<String, TableCellStyle> evaluator = input -> {
		if (input.equals("1"))
			return new TableCellStyle(null, new Color(204, 255, 204), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else if (input.equals("0"))
			return new TableCellStyle(null, new Color(255, 255, 230), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else if (input.equals("-1"))
			return new TableCellStyle(null, new Color(255, 179, 179), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else
			return new TableCellStyle(null, geotrails, BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
	};

	private static String logo = "https://storage.googleapis.com/geotrails.appspot.com/system/logopng.png";
	private static final TableCellStyle headers = new TableCellStyle(null, geotrails, WHITE, 15f, null, CENTER, MIDDLE,
			TIMES_BOLD);

	public static void simplePdfResult(boolean frontPage) {
		try(ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			PDFBuilder builder = PDFBuilder.newInstance();
			if (frontPage) {
				builder.withY(650).withText().withColor(geotrails).withTitle("Geotrails Score Report")
						.withFont(TIMES_BOLD, 32).withAlign(Align.CENTER).create().withImage(logo).create().withY(150)
						.withText().withTitle("This report was auto generated.").withFont(TIMES_ROMAN, 16)
						.withColor(BLACK).withAlign(Align.CENTER).create().newPage();
			}
			builder.withTable()
					.withStyledHeaders(Arrays.asList("Alunos", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11",
							"12", "13"), 3f, headers)
					.withConditionalStyleRow(Arrays.asList("Pedro Antunes", "1", "0", "-1", "1", "1", "0", "-1", "0",
							"1", "1", "1", "-1", "0"), evaluator)
					.create();
			builder.create(stream);
			stream.close();
			CloudStorage.uploadPrivate("attempt.pdf", CloudStorageFolder.SYSTEM, "attempts", stream.toByteArray());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void detailedPdfResult(boolean frontPage) {
		try(ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			PDFBuilder builder = PDFBuilder.newInstance();
			if(frontPage) {
				builder.withY(650).withText().withColor(geotrails).withTitle("Geotrails Score Report")
				.withFont(TIMES_BOLD, 32).withAlign(Align.CENTER).create().withImage(logo).create().withY(150)
				.withText().withTitle("This report was auto generated.").withFont(TIMES_ROMAN, 16)
				.withColor(BLACK).withAlign(Align.CENTER).create().newPage();
			}
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}