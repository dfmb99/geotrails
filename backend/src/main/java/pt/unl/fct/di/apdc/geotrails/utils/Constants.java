package pt.unl.fct.di.apdc.geotrails.utils;

import static java.lang.String.format;
import java.util.Arrays;
import java.util.List;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;

public class Constants {

	public static final String APP = "geotrails";

	public static class Reports {
		public static final String TOTAL = "TOTAL:  ";
		public static final String STUDENT_PT = "Aluno: ";
		public static final String STUDENT_EN = "Student:";
		public static final String STUDENTS_PT = "Alunos: ";
		public static final String STUDENTS_EN = "Students:";
		public static final String TITLE_PT = "Classificações Geotrails";
		public static final String TITLE_EN = "Geotrails Score Report";
		
		public static String title(String lang) {
			switch(lang.toUpperCase()) {
			case Languages.EN: return TITLE_EN;
			case Languages.PT: return TITLE_PT;
			}
			return null;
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
		public static final String RISK = "riskzone";
		public static final String QUESTION = "question";
		public static final String QUIZZ = "quizz";
		public static final String RESULT = "result";
		public static final String FOLLOW = "path follow";
		public static final String RESULTS = "quizz results";
		public static final List<String> ENTITIES = Arrays.asList(USER, LOG, PATH, COMMENT, RATING, RISK, QUESTION, QUIZZ, RESULT);
	}
	
	public static class Languages {
		public static final String PT = "pt";
		public static final String EN = "en";
	}
	
	public static class Email {
		private static final String APPSPOT = "appspotmail.com";
		public static final String CONFIRMATION_PT = "Confirmação de email.";
		public static final String CONFIRMATION_EN = "Email confirmation";
		public static final String RESET_PT = "Trocar de email.";
		public static final String RESET_EN = "Email reset.";
		public static final String RESET_PWD_PT = "Trocar de password.";
		public static final String RESET_PWD_EN = "Change Password.";
		
		public static String email(String id) {
			return format("%s@%s.%s", id, APP, APPSPOT);
		}
	}

	public static class Rest {
		public static final String USERS = "rest/user";
		public static final String SYSTEM = "rest/system";
		public static final String PATH = "rest/path";
		public static final String QUESTIONS = "rest/question";
		public static final String QUIZZ = "rest/quizz";
		public static final String CRON = "cron";
	}

	public static class Success {
		private static final String CREATED = "The %s %s was created successfully.";
		private static final String LOGGED = "The user %s was logged %s.";
		private static final String GOT = "The %s %s was retrieved successfully.";
		private static final String DELETED = "The %s %s was deleted successfully.";
		private static final String MODIFIED = "The %s %s was modified successfully.";
		private static final String SENT = "The %s %s was sent successfully.";
		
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
	}

	public static class Errors {
		public static final String NOT_FOUND = "The %s %s was not found.";
		public static final String BAD_REQUEST = "The data was not completed.";
		public static final String NO_HEADER = "The %s header must be present.";
		public static final String UNAUTHORIZED = "You do not have access to do that.";
		public static final String EXPIRED = "Your token has expired.";
		public static final String JWT_TYPE = "That token was not formed for this session.";
		public static final String ALREADY_EXISTS = "The %s with %s %s already exists.";
		public static final String WRONG_PWD = "The password is wrong.";
		public static final String UNKNOWN = "An unknown error has occurred.";
		public static final String MISSING = "The dependency %s %s does not exist.";
		public static final String CONFIRM = "Email confirmation needed.";
		public static final String RESETPWD = "The password needs to be reset.";
		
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