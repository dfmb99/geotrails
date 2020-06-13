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
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Reports.*;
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
import java.util.LinkedList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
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
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CommentDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuestionDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzResultsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.RatingDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Forbidden403Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.ImATeapot418Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServer500Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Unauthorized401Exception;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.Align;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.PDFBuilder;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.TableCellStyle;
import pt.unl.fct.di.apdc.geotrails.utils.types.Result;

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
			throw new NotAcceptable406Exception(noHeader(AUTH));
		auth = auth.substring(7);
		String ip = Base64.getEncoder().encodeToString(mix(request.getRemoteAddr()));
		Claims claims = Jwts.parser().setSigningKey(ip).parseClaimsJws(auth).getBody();
		int theRole = (int) claims.get(ROLE);
		if (theRole < role)
			throw new Unauthorized401Exception(UNAUTHORIZED);
		if (claims.getExpiration().getTime() < System.currentTimeMillis())
			throw new Unauthorized401Exception(EXPIRED);
		String type = (String) claims.get(TYPE);
		if (!type.equals(request.getHeader(OS)))
			throw new Forbidden403Exception(JWT_TYPE);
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
	
	public static List<QuestionDTO> toQuestionDTO(List<QuestionDAO> daos) {
		List<QuestionDTO> dtos = new ArrayList<>(daos.size());
		daos.forEach((obj) -> dtos.add(QuestionDTO.newInstance(obj)));
		return dtos;
	}
	
	public static Page<QuizzDTO> toQuizzDTO(Page<QuizzDAO> page) {
		List<QuizzDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(QuizzDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}
	
	public static Page<QuizzResultsDTO> toQuizzResultsDTO(Page<QuizzResultsDAO> page) {
		List<QuizzResultsDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(QuizzResultsDTO.newInstance(obj)));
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
				throw new ImATeapot418Exception("That is offensive!!");
			}
			return text;
		} catch (IOException e) {
			throw new InternalServer500Exception(UNKNOWN);
		}
	}

	/**
	 * Pageables
	 */

	public static Pageable usersPage(String by, Integer page, Integer size, String order, String orderDir) {
		return verifyPage(users, by, page, size, order, orderDir);
	}

	public static Pageable logsPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(logs, by, page, size, order, orderDir);
	}

	public static Pageable commentsPage(String by, Integer page, Integer size, String order, String orderDir) {
		return verifyPage(comments, by, page, size, order, orderDir);
	}

	public static Pageable pathsPage(String by, Integer page, Integer size, String order, String orderDir) {
		return verifyPage(paths, by, page, size, order, orderDir);
	}

	public static Pageable riskPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(risk, by, page, size, order, orderDir);
	}

	public static Pageable questionPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(questions, by, page, size, order, orderDir);
	}

	public static Pageable gamesPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(games, by, page, size, order, orderDir);
	}

	public static Pageable ratingsPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(ratings, by, page, size, order, orderDir);
	}

	public static Pageable followsPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(follow, by, page, size, order, orderDir);
	}
	
	public static Pageable resultsPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(results, by, page, size, order, orderDir);
	}
	
	private static Pageable verifyPage(List<String> collection, String by, Integer page, Integer size, String order, String orderDir) {
		if (!collection.contains(by))
			throw new BadRequest400Exception(String.format("Can only find by %s", collection.toString()));
		if (!collection.contains(order))
			throw new BadRequest400Exception(String.format("The order should be one of %s.", collection.toString()));
		if (size < 5 || size > 25)
			throw new BadRequest400Exception("The size should be beetween 5 and 25.");
		if (!orderDir.equalsIgnoreCase("ASC") && !orderDir.equalsIgnoreCase("DESC"))
			throw new BadRequest400Exception("OrderDir must be ASC or DESC only.");
		return PageRequest.of(page, size, Sort.by(Direction.valueOf(orderDir.toUpperCase()), order));
	}

	/**
	 * Pdf
	 */

	private static final Function<String, TableCellStyle> evaluator = input -> {
		if (input.equals("0"))
			return new TableCellStyle(null, new Color(255, 255, 230), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else if (input.equals("1"))
			return new TableCellStyle(null, new Color(204, 255, 204), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else if (input.equals("-1"))
			return new TableCellStyle(null, new Color(255, 179, 179), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		return new TableCellStyle(null, WHITE, BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
	};
	
	private static final BiFunction<String, Boolean, TableCellStyle> biEvaluator = (input, bool) -> {
		if(!bool)
			return new TableCellStyle(null, BLACK, WHITE, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else if (input.equals("0"))
			return new TableCellStyle(null, new Color(255, 255, 230), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else if (input.equals("1"))
			return new TableCellStyle(null, new Color(204, 255, 204), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else if (input.equals("-1"))
			return new TableCellStyle(null, new Color(255, 179, 179), BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		return new TableCellStyle(null, WHITE, BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
	};
	
	private static final BiFunction<String, Boolean, TableCellStyle> footer = (string, bool) -> {
		if(bool)
			return new TableCellStyle(null, BLACK, BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else
			return new TableCellStyle(null, BLACK, WHITE, 11f, null, CENTER, MIDDLE, TIMES_BOLD); 
	};
	
	private static final Function<List<QuizzResultsDAO>, List<List<String>>> adapter = input -> {
		List<List<String>> result = new ArrayList<>(input.size());
		input.forEach(res -> {
			List<String> userResult = new LinkedList<>();
			userResult.add(res.getOwner());
			double grade = 0;
			for(Result questionRes : res.getResults()) {
				if(questionRes.getGiven() == null)
					userResult.add("0");
				else if(questionRes.getExpected().equals(questionRes.getGiven())) {
					userResult.add("1");
					grade += 1;
				} else {
					userResult.add("-1");
					grade -= 1;
				}
			}
			userResult.add(Double.toString(grade));
			result.add(userResult);
		});
		return result;
	};

	private static String logo = "https://storage.googleapis.com/geotrails.appspot.com/system/logopng.png";
	private static final TableCellStyle headers = new TableCellStyle(null, geotrails, WHITE, 15f, null, CENTER, MIDDLE,
			TIMES_BOLD);

	public static byte[] simplePdfResult(boolean frontPage, Integer hSize, List<QuizzResultsDAO> list, String pt) {
		log.info(list.toString());
		try(ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			PDFBuilder builder = PDFBuilder.newInstance();
			if (frontPage) {
				builder.withY(650).withText().withColor(geotrails).withTitle("Geotrails Score Report")
						.withFont(TIMES_BOLD, 32).withAlign(Align.CENTER).create().withImage(logo).create().withY(150)
						.withText().withTitle("This report was auto generated.").withFont(TIMES_ROMAN, 16)
						.withColor(BLACK).withAlign(Align.CENTER).create().newPage();
			}
			List<String> header = Stream.iterate("1", n -> Integer.toString(Integer.parseInt(n)+1))
					.limit(hSize).collect(Collectors.toList());
			header.add(0, "Alunos");
			header.add("T");
			builder.withTable()
					.withStyledHeaders(header, 3f, headers)
					.withConditionalAndLastStyelRows(adapter.apply(list), biEvaluator)
					.create();
			builder.create(stream);
			stream.close();
			return stream.toByteArray();
		} catch (IOException e) {
			throw new InternalServer500Exception("PDF Error");
		}
	}

	public static byte[] detailedPdfResult(boolean frontPage, List<QuizzResultsDAO> list, String pt) {
		try(ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			PDFBuilder builder = PDFBuilder.newInstance();
			if(frontPage) {
				builder.withY(650).withText().withColor(geotrails).withTitle("Geotrails Score Report")
						.withFont(TIMES_BOLD, 32).withAlign(Align.CENTER).create().withImage(logo).create().withY(150)
						.withText().withTitle("This report was auto generated.").withFont(TIMES_ROMAN, 16)
						.withColor(BLACK).withAlign(Align.CENTER).create().newPage();
			}
			for(int i = 0; i < list.size(); i++) {
				List<String> header = Arrays.asList("Answer expected", "Answer given", "Score");
				QuizzResultsDAO res = list.get(i);
				List<Result> results = res.getResults();
				List<List<String>> data = new ArrayList<>();
				double grade = 0;
				for(Result r : results) {
					List<String> row = new LinkedList<>();
					row.add(r.getExpected());
					row.add(r.getGiven() == null ? "-" : r.getGiven());
					if(r.getGiven() == null) 
						row.add("0");
					else if(r.getGiven().equals(r.getExpected())) {
						row.add("1");
						grade += 1;
					} else {
						row.add("-1");
						grade -= 1;
					}
					data.add(row);
				}
				builder.withText().withColor(BLACK).withFont(TIMES_ROMAN, 16).withParagraph("Aluno: " + res.getOwner()).create()
					.withTable(750).withStyledHeaders(header, 1f, headers)
					.withConditionalStyleRows(data, evaluator)
					.withConditionalAndLastStyelRow(Arrays.asList("", "", TOTAL + Double.toString(grade)), footer)
					.create();
				if(i != list.size()-1)
					builder.newPage();
			}
			builder.create(stream);
			stream.close();
			return stream.toByteArray();
		} catch (IOException e) {
			throw new InternalServer500Exception("PDF Error");
		}
	}
	
	public static final byte[] geotrailsLight = new byte[] {(byte)134, (byte)216, (byte)131};
	
	public static byte[] excelReport(QuizzDAO quizz, List<QuizzResultsDAO> results, String pt) {
		try(ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			List<Object> header = Stream.iterate(1, n -> n + 1)
					.limit(results.get(0).getResults().size()).collect(Collectors.toList());
			header.add(0, "Alunos");
			header.add("Total");
			List<List<Object>> data = new LinkedList<>();
			for(QuizzResultsDAO q : results) {
				List<Object> result = new LinkedList<>();
				result.add(q.getOwner());
				double res = 0;
				for(Result r : q.getResults()) {
					if(r.getGiven() == null)
						result.add(0);
					else if(r.getGiven().equals(r.getExpected())) {
						result.add(1);
						res++;
					} else {
						res--;
						result.add(-1);
					}
				}
				result.add(res);
				data.add(result);
			}
			ExcelBuilder.newInstance("Report").withFont("Arial", IndexedColors.WHITE.index, (short)14, false, true)
			.withStyle(HorizontalAlignment.CENTER, VerticalAlignment.CENTER, IndexedColors.BLACK.index, IndexedColors.BLACK.index, (short)0)
			.withHeader(header)
			.withFont("Arial", IndexedColors.BLACK.index, (short)11, false, false)
			.withStyle(HorizontalAlignment.CENTER, VerticalAlignment.CENTER, geotrailsLight, geotrailsLight, (short) 0)
			.withRows(data)
			.create(stream);
			return stream.toByteArray();
		} catch (IOException e) {
			throw new InternalServer500Exception("Excel Error");
		}
	}
}