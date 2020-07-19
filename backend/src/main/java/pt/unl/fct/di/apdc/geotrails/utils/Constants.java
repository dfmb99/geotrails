package pt.unl.fct.di.apdc.geotrails.utils;

import static java.lang.String.format;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;

public class Constants {

	private static Map<String, Map<String, String>> map;
	
	public static void setData(Map<String, Map<String, String>> newMap) {
		map = newMap;
	}
	
	public static long expiration() {
		return Long.parseLong(map.get("properties").get("expiration"));
	}
	
	public static long androidExpiration() {
		return Long.parseLong(map.get("properties").get("androidExpiration"));
	}
	
	public static final String APP = "geotrails";

	public static class Reports {
		public static final String TOTAL = "TOTAL:  ";
		
		public static String titleReport(String lang) {
			return map.get(lang).get("titleReport");
		}
		
		public static String titleLogs(String lang) {
			return map.get(lang).get("titleLogs");
		}
		
		public static String student(String lang) {
			return map.get(lang).get("student");
		}
		
		public static String students(String lang) {
			return map.get(lang).get("students");
		}
		
		public static String autoGen(String lang) {
			return map.get(lang).get("auto-gen");
		}
		
		public static List<String> dHeaders(String lang) {
			return Arrays.asList(map.get(lang).get("d-headers").split(","));
		}
		
		public static List<String> lHeaders(String lang) {
			return Arrays.asList(map.get(lang).get("l-headers").split(","));
		}
	}
	
	public static class Email {
		private static final String APPSPOT = "appspotmail.com";
		
		public static String email(String id) {
			return format("%s@%s.%s", id, APP, APPSPOT);
		}
		
		public static String confirmation(String lang) {
			return map.get(lang).get("confirmation");
		}
		
		public static String reset(String lang) {
			return map.get(lang).get("reset");
		}
		
		public static String resetPwd(String lang) {
			return map.get(lang).get("reset-pwd");
		}
		
		public static String report(String lang) {
			return map.get(lang).get("report-answer");
		}
		
		public static String feedback(String lang) {
			return map.get(lang).get("report-feedback");
		}
		
		public static String warn(String lang) {
			return map.get(lang).get("warn");
		}
	}

	public static class Success {
		private static final String CREATED = "The %s %s was created successfully.";
		private static final String LOGGED = "The user %s was logged %s.";
		private static final String GOT = "The %s %s was retrieved successfully.";
		private static final String DELETED = "The %s %s was deleted successfully.";
		private static final String MODIFIED = "The %s %s was modified successfully.";
		private static final String SENT = "The %s %s was sent successfully.";
		private static final String RETRIEVED = "%s were retrieved.";
		
		public static final String created(String type, Object id) {
			return format(CREATED, type, id);
		}
	
		public static final String logged(String id, Object type) {
			return format(LOGGED, id, type);
		}
		
		public static final String got(String type, Object id) {
			return format(GOT, type, id);
		}
		
		public static final String deleted(String type, Object id) {
			return format(DELETED, type, id);
		}
		
		public static final String modified(String type, Object id) {
			return format(MODIFIED, type, id);
		}
		
		public static final String sent(String type, Object id) {
			return format(SENT, type, id);
		}
		
		public static final String retrieved(String type, Object id) {
			return format(RETRIEVED, type, id);
		}
	}

	public static class Errors {
		private static final String NOT_FOUND = "The %s %s was not found.";
		private static final String NO_HEADER = "The %s header must be present.";
		private static final String ALREADY_EXISTS = "The %s with %s %s already exists.";
		private static final String MISSING = "The dependency %s %s does not exist.";
		public static final String BAD_REQUEST = "The data was not completed.";
		public static final String UNAUTHORIZED = "You do not have access to do that.";
		public static final String EXPIRED = "Your token has expired.";
		public static final String JWT_TYPE = "That token was not formed for this session.";
		public static final String WRONG_PWD = "The password is wrong.";
		public static final String UNKNOWN = "An unknown error has occurred.";
		public static final String CONFIRM = "Email confirmation needed.";
		public static final String RESETPWD = "The password needs to be reset.";
		public static final String PDF_ERR = "There was an unexpected error creating the report.";
		public static final String BANNED = "The user has been banned.";
		
		public static final String notFound(String type, Object id) {
			return format(NOT_FOUND, type, id);
		}
	
		public static final String noHeader(String header) {
			return format(NO_HEADER, header);
		}
	
		public static final String alreadyExists(String type, String var, Object id) {
			return format(ALREADY_EXISTS, type, var, id);
		}
		
		public static final String missing(String type, Object id) {
			return format(MISSING, type, id);
		}
	}

	public static class Sterotype {
		public static final String USER = "user";
		public static final String FILE = "file";
		public static final String LOG = "log";
		public static final String EMAIL = "email";
		public static final String PATH = "path";
		public static final String COMMENT = "comment";
		public static final String RATING = "rating";
		public static final String QUESTION = "question";
		public static final String QUIZZ = "quizz";
		public static final String RESULT = "result";
		public static final String FOLLOW = "path follow";
		public static final String RESULTS = "quizz results";
		public static final String REPORT = "report";
		public static final String GAME = "game";
		public static final String NOTIFICATION = "notification";
		public static final String GROUP = "group";
		public static final String GEOPOINT = "geoPoint";
		public static final String SENTIMENT = "sentiment";
		public static final List<String> ENTITIES = Arrays.asList(USER, LOG, PATH, COMMENT, RATING, QUESTION, QUIZZ, RESULT, REPORT, NOTIFICATION, GROUP, GEOPOINT, SENTIMENT);
	}
	
	public static class Languages {
		public static final String PT = "pt";
		public static final String EN = "en";
		
		public static final List<String> LANGUAGES = Arrays.asList(PT, EN);
	}
	
	public static class Rest {
		public static final String USERS = "rest/user";
		public static final String SYSTEM = "rest/system";
		public static final String PATH = "rest/path";
		public static final String QUESTIONS = "rest/question";
		public static final String QUIZZ = "rest/quizz";
		public static final String CRON = "cron";
		public static final String REPORT = "rest/report";
		public static final String GAME = "rest/game";
		public static final String GROUP = "rest/group";
		public static final String GEOPOINT = "rest/geopoint";
	}

	public static class Headers {
		public static final String LATLON = "X-AppEngine-CityLatLong";
		public static final String CITY = "X-AppEngine-City";
		public static final String COUNTRY = "X-AppEngine-Country";
		public static final String AUTH = "Authorization";
		public static final String OS = "User-Agent";
		public static final String LANG = "Accept-Language";
	}

	public static class JWT {
		public static final String ROLE = "role";
		public static final String NAME = "username";
		public static final String TYPE = "type";
		public static final String ID = "uuid";
	}

	public static class Roles {
		public static final int END_USER = 1;
		public static final int PREMIUM = 2;
		public static final int BACK_OFFICE = 3;
		public static final int ROOT = 4;
	}
	
	public enum Stats {
		
		DATASTORE("datastore"),
		GCS_OBJ_COUNT("metric.type=\"storage.googleapis.com/storage/object_count\" AND resource.label.bucket_name=\"geotrails.appspot.com\""),
		GCS_TOT_BYTES("metric.type=\"storage.googleapis.com/storage/total_bytes\" AND resource.label.bucket_name=\"geotrails.appspot.com\""),
		GAE_MEM("metric.type=\"appengine.googleapis.com/system/memory/usage\" AND resource.label.version_id=\"1\""),
		GAE_CPU("metric.type=\"appengine.googleapis.com/system/cpu/usage\" AND resource.label.version_id=\"1\""),
		GAE_BILL("metric.type=\"appengine.googleapis.com/system/billed_instance_estimate_count\" AND resource.label.version_id=\"1\""),
		GAE_INST("metric.type=\"appengine.googleapis.com/system/instance_count\" AND resource.label.version_id=\"1\""),
		GAE_IN("metric.type=\"appengine.googleapis.com/system/network/received_bytes_count\" AND resource.label.version_id=\"1\""),
		GAE_OUT("metric.type=\"appengine.googleapis.com/system/network/sent_bytes_count\" AND resource.label.version_id=\"1\"");
		
		final String filter;
		
		Stats(String filter) {
			this.filter = filter;
		}
		
		public static Stats parse(String name) {
			try {
				return valueOf(name.toUpperCase());
			} catch (IllegalArgumentException e) {
				throw new BadRequest400Exception("");
			}
		}
		
		public String filter() {
			return filter;
		}
	}
}