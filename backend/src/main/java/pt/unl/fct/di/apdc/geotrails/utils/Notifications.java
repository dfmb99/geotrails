package pt.unl.fct.di.apdc.geotrails.utils;

import static pt.unl.fct.di.apdc.geotrails.utils.Utils.encode;
import static java.lang.String.format;
import static javax.mail.Message.RecipientType.TO;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Email.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNKNOWN;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.sent;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Languages.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.EMAIL;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.regex.Pattern;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;

@Slf4j
public class Notifications {

	public static void confirmationEmail(String name, String email, String lang) {
		doSendHTML(email, name, encode(name), lang.equals(EN) ? CONFIRMATION_EN : CONFIRMATION_PT,
				format("confirmation-%s.html", lang));
	}

	public static void resetEmail(String name, String email, String lang) {
		doSendHTML(email, name, encode(name), lang.equals(EN) ? RESET_EN : RESET_PT, format("reset-%s.html", lang));
	}

	public static void resetPassword(String token, String email, String lang) {
		doSendHTML(email, token, token, lang.equals(EN) ? RESET_PWD_EN : RESET_PWD_PT,
				format("reset-pwd-%s.html", lang));
	}

	private static void doSendHTML(String email, String name, String path, String subject, String file) {
		Session session = Session.getDefaultInstance(new Properties(), null);
		try {
			Message msg = new MimeMessage(session);
			msg.setFrom(new InternetAddress(email("noreply")));
			msg.addRecipient(TO, new InternetAddress(email, name));
			msg.setSubject(subject);
			String data = new String(CloudStorage.getPrivate(String.format(file), CloudStorageFolder.SYSTEM_EMAIL),
					StandardCharsets.UTF_8);
			data = data.replaceAll(Pattern.quote("$name"), name);
			data = data.replaceAll(Pattern.quote("$path"), path);
			data = data.replaceAll(Pattern.quote("$time"), Long.toString(Utils.MAIL_EXPIRATION_TIME));
			Multipart multi = new MimeMultipart();
			MimeBodyPart html = new MimeBodyPart();
			html.setContent(data, "text/html");
			multi.addBodyPart(html);
			msg.setContent(multi);
			Transport.send(msg);
			log.info(sent(EMAIL, name));
		} catch (MessagingException | UnsupportedEncodingException e) {
			log.error(UNKNOWN, e);
		}
	}
}