package pt.unl.fct.di.apdc.geotrails.utils;

import static be.quodlibet.boxable.HorizontalAlignment.CENTER;
import static be.quodlibet.boxable.VerticalAlignment.MIDDLE;
import static java.awt.Color.BLACK;
import static java.awt.Color.WHITE;
import static org.apache.pdfbox.pdmodel.font.PDType1Font.TIMES_BOLD;
import static org.apache.pdfbox.pdmodel.font.PDType1Font.TIMES_ROMAN;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.androidExpiration;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.expiration;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.EXPIRED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.JWT_TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.PDF_ERR;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNAUTHORIZED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNKNOWN;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.AUTH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.LANG;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.OS;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.ID;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.NAME;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.ROLE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.TYPE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Reports.TOTAL;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Reports.autoGen;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Reports.dHeaders;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Reports.lHeaders;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Reports.student;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Reports.titleLogs;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Reports.titleReport;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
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
import be.quodlibet.boxable.HorizontalAlignment;
import be.quodlibet.boxable.VerticalAlignment;
import ch.hsr.geohash.BoundingBox;
import ch.hsr.geohash.WGS84Point;
import ch.hsr.geohash.queries.GeoHashBoundingBoxQuery;
import ch.hsr.geohash.queries.GeoHashCircleQuery;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.daos.GeoPointDAO;
import pt.unl.fct.di.apdc.geotrails.daos.GroupDAO;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuestionDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;
import pt.unl.fct.di.apdc.geotrails.daos.ReportDAO;
import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CommentDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.GeoPointDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.GroupDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.NotificationDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuestionDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzResultsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.RatingDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.ReportDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.SentimentAnalysisDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Forbidden403Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServer500Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Unauthorized401Exception;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.office.Excel;
import pt.unl.fct.di.apdc.geotrails.utils.office.ExcelFormula;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.Align;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.CellStyle;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.PDF;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.PDFHyperlink;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.PDFImage;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.PDFParagraph;
import pt.unl.fct.di.apdc.geotrails.utils.pdf.PDFTable;
import pt.unl.fct.di.apdc.geotrails.utils.types.LatLng;
import pt.unl.fct.di.apdc.geotrails.utils.types.Marker;
import pt.unl.fct.di.apdc.geotrails.utils.types.Result;

@Slf4j
public class Utils {

	public static String toString(LocalDateTime date) {
		return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(date);
	}

	/**
	 * Base64 stuff
	 */
	
	public static String decode(String str) {
		return new String(Base64.getUrlDecoder().decode(str), StandardCharsets.UTF_8);
	}

	public static String encode(String str) {
		return new String(Base64.getUrlEncoder().encode(str.getBytes()), StandardCharsets.UTF_8);
	}

	/**
	 * JWT stuff
	 */

	private static final String SUBJECT = "Json Web Token for APDC Project";
	public static final String JUNK = "d31IXqHpsm2cwZP717eHioZ-HX-41K04Exk2Mfu-rjQ=";

	public static String buildToken(UserDAO user, String uuid, HttpServletRequest request) {
		String os = request.getHeader(OS);
		long end = 0;
		if (os.contains("android"))
			end = System.currentTimeMillis() + androidExpiration();
		else
			end = System.currentTimeMillis() + expiration();
		return Jwts.builder().claim(ROLE, user.getRole()).claim(NAME, user.getUsername()).claim(TYPE, os)
				.claim(ID, uuid).setIssuedAt(new Date(System.currentTimeMillis())).setExpiration(new Date(end))
				.claim(LANG, request.getHeader(LANG)).setSubject(SUBJECT).signWith(SignatureAlgorithm.HS512, JUNK)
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
		Claims claims = Jwts.parser().setSigningKey(JUNK).parseClaimsJws(auth).getBody();
		int theRole = (int) claims.get(ROLE);
		if (theRole < role)
			throw new Unauthorized401Exception(UNAUTHORIZED);
		if (claims.getExpiration().getTime() < System.currentTimeMillis())
			throw new Unauthorized401Exception(EXPIRED);
		String type = (String) claims.get(TYPE);
		if (!type.equals(request.getHeader(OS)))
			throw new Forbidden403Exception(JWT_TYPE);
		long end = 0;
		if (((String) claims.get(TYPE)).contains("android"))
			end = System.currentTimeMillis() + androidExpiration();
		else
			end = System.currentTimeMillis() + expiration();
		claims.setExpiration(new Date(end));
		auth = Jwts.builder().setClaims(claims).setSubject(SUBJECT).signWith(SignatureAlgorithm.HS512, JUNK).compact();
		handleHeaders("Bearer: " + auth, response);
		return new Object[] { claims.get(NAME), theRole, claims.get(LANG) };
	}

	/**
	 * Type transposition
	 */

	public static Page<UserDTO> toUserDTO(Page<UserDAO> page) {
		List<UserDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(UserDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static Page<CommentDTO> toCommentDTO(Page<CommentDAO> page) {
		List<CommentDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(CommentDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static Page<PathDTO> toPathDTO(Page<PathDAO> page) {
		return new PageImpl<>(toPathDTO(page.getContent()), page.getPageable(), page.getTotalElements());
	}

	public static List<PathDTO> toPathDTO(List<PathDAO> paths) {
		List<PathDTO> dtos = new ArrayList<>(paths.size());
		paths.forEach((obj) -> dtos.add(PathDTO.newInstance(obj)));
		return dtos;
	}

	public static Page<RatingDTO> toRatingDTO(Page<RatingDAO> page) {
		List<RatingDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(RatingDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static Page<QuestionDTO> toQuestionDTO(Page<QuestionDAO> page) {
		return new PageImpl<>(toQuestionDTO(page.getContent()), page.getPageable(), page.getTotalElements());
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

	public static Page<ReportDTO> toReportDTO(Page<ReportDAO> page) {
		List<ReportDTO> dtos = new ArrayList<>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(ReportDTO.newInstance(obj)));
		return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static List<GroupDTO> toGroupDTO(List<GroupDAO> page) {
		List<GroupDTO> dtos = new ArrayList<GroupDTO>(page.size());
		page.forEach((obj) -> dtos.add(GroupDTO.newInstance(obj)));
		return dtos;
	}

	public static Page<NotificationDTO> toNotificationDTO(Page<NotificationDAO> page) {
		List<NotificationDTO> dtos = new ArrayList<NotificationDTO>(page.getNumberOfElements());
		page.get().forEach((obj) -> dtos.add(NotificationDTO.newInstance(obj)));
		return new PageImpl<NotificationDTO>(dtos, page.getPageable(), page.getTotalElements());
	}

	public static List<GeoPointDTO> toPointDTO(List<GeoPointDAO> daos) {
		List<GeoPointDTO> points = new ArrayList<GeoPointDTO>(daos.size());
		daos.forEach(d -> points.add(GeoPointDTO.newInstance(d)));
		return points;
	}

	public static Page<GeoPointDTO> toPointDTO(Page<GeoPointDAO> daos) {
		return new PageImpl<GeoPointDTO>(toPointDTO(daos.getContent()), daos.getPageable(), daos.getTotalElements());
	}
	
	public static Page<SentimentAnalysisDTO> toSentimentDTO(Page<SentimentAnalysisDAO> page) {
		return new PageImpl<SentimentAnalysisDTO>(toSentimentDTO(page.getContent()), page.getPageable(),
				page.getTotalElements());
	}

	public static List<SentimentAnalysisDTO> toSentimentDTO(List<SentimentAnalysisDAO> list) {
		List<SentimentAnalysisDTO> dtos = new ArrayList<SentimentAnalysisDTO>(list.size());
		list.forEach(s -> dtos.add(SentimentAnalysisDTO.newInstance(s)));
		return dtos;
	}

	/**
	 * Google Cloud Natural Language
	 */

	public static Sentiment evaluate(String text) {
		if (text == null || text.isEmpty())
			return null;
		try (LanguageServiceClient client = LanguageServiceClient.create()) {
			Document document = Document.newBuilder().setContent(text).setType(Type.PLAIN_TEXT).build();
			return client.analyzeSentiment(document).getDocumentSentiment();
		} catch (IOException e) {
			throw new InternalServer500Exception(UNKNOWN);
		}
	}

	/**
	 * Pageables
	 */

	private static final List<String> users = Arrays.asList("username", "name", "role", "score");
	private static final List<String> logs = Arrays.asList("key", "username");
	private static final List<String> comments = Arrays.asList("id", "owner", "path", "instant", "group", "title");
	private static final List<String> paths = Arrays.asList("id", "owner", "title", "diff", "euclidean", "rating");
	private static final List<String> risk = Arrays.asList("id", "location");
	private static final List<String> questions = Arrays.asList("id", "diff", "random", "verified");
	private static final List<String> games = Arrays.asList("id", "owner", "name");
	private static final List<String> ratings = Arrays.asList("id", "owner", "path");
	private static final List<String> follow = Arrays.asList("title", "username", "path");
	private static final List<String> results = Arrays.asList("id", "owner", "quizz");
	private static final List<String> reports = Arrays.asList("id", "owner", "status", "type");
	private static final List<String> groups = Arrays.asList("id", "owner", "name");
	private static final List<String> points = Arrays.asList("id", "type");
	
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

	public static Pageable reportsPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(reports, by, page, size, order, orderDir);
	}

	public static Pageable groupsPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(groups, by, page, size, order, orderDir);
	}
	
	public static Pageable pointsPage(Integer page, String by, Integer size, String order, String orderDir) {
		return verifyPage(points, by, page, size, order, orderDir);
	}

	private static Pageable verifyPage(List<String> collection, String by, Integer page, Integer size, String order,
			String orderDir) {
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
	 * Geo-hash
	 */

	public static boolean isClose(WGS84Point point, List<Marker> points, int distance) {
		GeoHashCircleQuery query = new GeoHashCircleQuery(point, distance * 1000);
		LatLng p = points.get(0).getPoint();
		return query.contains(new WGS84Point(p.getLat(), p.getLng()));
	}
	
	public static boolean isClose(LatLng point, BoundingBox box) {
		GeoHashBoundingBoxQuery query = new GeoHashBoundingBoxQuery(box);
		return query.contains(new WGS84Point(point.getLat(), point.getLng()));
	}

	/**
	 * Pdf
	 */
	private static Color geotrails = new Color(62, 142, 65);
	private static String logo = "https://storage.googleapis.com/geotrails.appspot.com/system/logopng.png";
	private static CellStyle headerStyle = new CellStyle(null, geotrails, WHITE, 15f, null, CENTER, MIDDLE,
			TIMES_ROMAN);

	private static final BiFunction<String, Integer[], CellStyle> condition = (s, i) -> {
		if (i[0] == 0)
			return new CellStyle(null, geotrails, WHITE, 11f, null, null, MIDDLE, TIMES_ROMAN);
		if (i[0] == i[1] - 1)
			return Double.parseDouble(s) < (i[1] / 2)
					? new CellStyle(null, new Color(255, 189, 189).brighter(), BLACK, 11f, null, null, MIDDLE,
							TIMES_ROMAN)
					: new CellStyle(null, new Color(169, 255, 161).brighter(), BLACK, 11f, null, null, MIDDLE,
							TIMES_ROMAN);
		if (s.equals("1"))
			return new CellStyle(null, new Color(169, 255, 161), BLACK, 11f, null, null, MIDDLE, TIMES_ROMAN);
		else if (s.equals("0"))
			return new CellStyle(null, new Color(255, 252, 179), BLACK, 11f, null, null, MIDDLE, TIMES_ROMAN);
		if (s.equals("-1"))
			return new CellStyle(null, new Color(255, 189, 189), BLACK, 11f, null, null, MIDDLE, TIMES_ROMAN);
		return null;
	};

	private static final BiFunction<String, Integer[], CellStyle> footer = (s, i) -> {
		if (i[0] != i[1] - 1)
			return new CellStyle(null, BLACK, BLACK, 11f, null, CENTER, MIDDLE, TIMES_ROMAN);
		else
			return new CellStyle(null, BLACK, WHITE, 11f, null, CENTER, MIDDLE, TIMES_BOLD);
	};

	public static String simplePdfResult(boolean frontPage, List<QuizzResultsDAO> results, String lang) {
		try (ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			int size = results.get(0).getResults().size();
			PDF pdf;
			if (size > 10)
				pdf = PDF.newInstanceHorizontal();
			else
				pdf = PDF.newInstance();
			if (frontPage)
				addFrontPage(pdf, titleReport(lang), lang);
			PDFTable table = new PDFTable(pdf);
			List<String> headers = Stream.iterate("1", n -> Integer.toString(Integer.parseInt(n) + 1)).limit(size)
					.collect(Collectors.toList());
			headers.add(0, student(lang));
			headers.add(TOTAL);
			table.addStyledHeaders(headers, 2.5f, 2.5f, headerStyle);
			for (QuizzResultsDAO result : results) {
				List<String> res = new LinkedList<>();
				res.add(result.getOwner());
				result.getResults().forEach(
						r -> res.add(r.getGiven() == null ? "0" : r.getExpected().equals(r.getGiven()) ? "1" : "-1"));
				double grade = 0;
				for (int i = 1; i < res.size(); i++)
					grade += Double.parseDouble(res.get(i));
				res.add(Double.toString(Math.max(0, grade)));
				table.addConditionalStyleRow(res, condition);
			}
			pdf.drawTable(table);
			pdf.drawPagination();
			pdf.create(stream);
			return CloudStorage.uploadPublic("report.pdf", CloudStorageFolder.SYSTEM_STAGING, null,
					stream.toByteArray());
		} catch (IOException e) {
			throw new InternalServer500Exception(PDF_ERR);
		}
	}

	public static String detailedPdfResult(boolean frontPage, List<QuizzResultsDAO> results, String lang) {
		try (ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			PDF pdf = PDF.newInstance();
			if (frontPage)
				addFrontPage(pdf, titleReport(lang), lang);
			for (int i = 0; i < results.size(); i++) {
				QuizzResultsDAO res = results.get(i);
				PDFHyperlink hyper = new PDFHyperlink(pdf);
				hyper.setText(student(lang) + res.getOwner());
				hyper.setFont(PDType1Font.TIMES_BOLD);
				hyper.setSize(12f);
				hyper.setHyperlink("https://www.google.pt/");
				hyper.setColor(geotrails);
				pdf.drawHyperlink(hyper);
				PDFTable table = new PDFTable(pdf);
				table.addStyledHeaders(dHeaders(lang), headerStyle);
				double grade = 0;
				for (Result r : res.getResults()) {
					List<String> data = new LinkedList<>();
					data.add(toString(r.getExpected()));
					data.add(toString(r.getGiven()));
					if (r.getGiven() == null)
						data.add("0");
					else if (r.getGiven().equals(r.getExpected())) {
						data.add("1");
						grade += 1;
					} else {
						data.add("-1");
						grade -= 1;
					}
					table.addStyledRow(data, new CellStyle(null, new Color(169, 255, 161), Color.BLACK, 11f, null,
							HorizontalAlignment.CENTER, VerticalAlignment.MIDDLE, PDType1Font.TIMES_ROMAN));
				}
				table.addConditionalStyledFooter(Arrays.asList("", "", grade + ""), footer);
				pdf.drawTable(table);
				if (i != results.size() - 1)
					pdf.newPage();
			}
			pdf.drawPagination();
			pdf.create(stream);
			return CloudStorage.uploadPublic("report.pdf", CloudStorageFolder.SYSTEM_STAGING, null,
					stream.toByteArray());
		} catch (IOException e) {
			throw new InternalServer500Exception(PDF_ERR);
		}
	}

	public static void logsPdf(List<LogDAO> logs, String lang) {
		try (ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			PDF pdf = PDF.newInstanceHorizontal();
			addFrontPage(pdf, titleLogs(lang), lang);
			PDFTable table = new PDFTable(pdf);
			table.addStyledHeaders(lHeaders(lang), headerStyle);
			for (LogDAO log : logs) {
				List<String> list = new ArrayList<>(7);
				list.add(decode(log.getUsername()));
				list.add(log.getIp());
				list.add(log.getLoginLatLon());
				list.add(log.getCity());
				list.add(log.getCountry());
				Instant instant = Instant.ofEpochMilli(log.getLoginInstant());
				LocalDateTime date = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
				list.add(formatter.format(date));
				list.add(log.getType().equalsIgnoreCase("android") ? "android" : "web");
				table.addStyledRow(list,
						new CellStyle(null, new Color(62, 142, 65, 222).brighter().brighter().brighter(), BLACK, 10f,
								null, CENTER, MIDDLE, TIMES_ROMAN));
			}
			pdf.drawTable(table);
			pdf.drawPagination();
			pdf.create(stream);
			CloudStorage.uploadPublic(String.format("Logs%s.pdf", lang), CloudStorageFolder.SYSTEM_STAGING, null,
					stream.toByteArray());
		} catch (IOException e) {
			throw new InternalServer500Exception(PDF_ERR);
		}
	}

	public static String excelReport(List<QuizzResultsDAO> results, String lang) {
		try (ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
			log.info(titleReport(lang));
			Excel excel = Excel.newInstance(titleReport(lang));
			List<Object> header = Stream.iterate(1, n -> n + 1).limit(results.get(0).getResults().size())
					.collect(Collectors.toList());
			log.info(header.toString());
			header.add(0, "Alunos");
			header.add("Total");
			excel.setStyle(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER,
					org.apache.poi.ss.usermodel.VerticalAlignment.CENTER, BLACK, BLACK, 0);
			excel.setFont("System", WHITE, 11, false, true);
			excel.setHeader(header);
			excel.setStyle(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER,
					org.apache.poi.ss.usermodel.VerticalAlignment.CENTER, new Color(169, 255, 161),
					new Color(169, 255, 161), 0);
			int number = 2;
			for (QuizzResultsDAO result : results) {
				List<Object> res = new LinkedList<>();
				res.add(result.getOwner());
				for (Result r : result.getResults()) {
					if (r.getGiven() == null)
						res.add(0);
					else if (r.getGiven().equals(r.getExpected()))
						res.add(1);
					else
						res.add(-1);
				}
				String str = String.format("SUM(%s%d:%s%d)", 'B', number, ((char) (65 + result.getResults().size())),
						number);
				res.add(new ExcelFormula(str));
				excel.addRow(res);
				excel.addConditionalFormatting(new String[] { str + "<8", str + ">7" },
						new Color[] { Color.RED, Color.GREEN },
						new String[] { ((char) (66 + result.getResults().size())) + "" + number,
								((char) (66 + result.getResults().size())) + "" + number++ });
			}
			excel.create(stream);
			return CloudStorage.uploadPublic("report.xlsx", CloudStorageFolder.SYSTEM_STAGING, null,
					stream.toByteArray());
		} catch (IOException e) {
			throw new InternalServer500Exception("Excel Error");
		}
	}

	private static String toString(Integer arg) {
		return arg != null ? Character.toString((char) (97 + arg)) : "-";
	}

	private static void addFrontPage(PDF pdf, String titleText, String lang) {
		if (pdf.isHorizontal())
			pdf.setY(480);
		else
			pdf.setY(650);
		PDFParagraph title = new PDFParagraph(pdf);
		title.setAlign(Align.CENTER);
		title.setFont(PDType1Font.TIMES_BOLD);
		title.setSize(32);
		title.setColor(geotrails);
		title.setTitle();
		title.setText(titleText);
		pdf.drawText(title);
		pdf.drawImage(new PDFImage(pdf, logo));
		pdf.setY(150);
		PDFParagraph footer = new PDFParagraph(pdf);
		footer.setAlign(Align.CENTER);
		footer.setTitle();
		footer.setText(autoGen(lang));
		pdf.drawText(footer);
		pdf.newPage();
	}
}