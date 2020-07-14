package pt.unl.fct.di.apdc.geotrails.utils;

import static pt.unl.fct.di.apdc.geotrails.utils.Utils.encode;
import static java.lang.String.format;
import static javax.mail.Message.RecipientType.TO;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Email.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNKNOWN;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.sent;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.EMAIL;
import static java.util.regex.Pattern.quote;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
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
		String html = getHTML(format("confirmation-%s.html", lang)).replaceAll(quote("$name"), name)
				.replaceAll(quote("$path"), encode(name));
		send(email, name, confirmation(lang), html);
	}

	public static void resetEmail(String name, String email, String lang) {
		String html = getHTML(format("reset-%s.html", lang)).replaceAll(quote("$name"), name)
				.replaceAll(quote("$path"), encode(name));
		send(email, name, reset(lang), html);
	}

	public static void resetPassword(String token, String email, String lang) {
		String html = getHTML(format("reset-pwd-%s.html", lang)).replaceAll(quote("$name"), token)
				.replaceAll(quote("$path"), token);
		send(email, token, resetPwd(lang), html);
	}

	public static void reportEmail(String email, String name, String lang, String type, String desc) {
		String html = getHTML(format("report-answer-%s.html", lang))
				.replaceAll(quote("$type"), type)
				.replaceAll(quote("$desc"), desc);
		send(email, name, report(lang), html);
	}
	
	private static String[] colors = new String[] {"color: green;", "color: yellow;", "color:orange;", "color: red"};	
	public static void reportFeedbackEmail(String email, String name, String lang, Integer status, String desc, String answer) {
		String html = getHTML(format("report-feedback-%s.html", lang))
				.replaceAll(quote("$status"), status.toString())
				.replaceAll(quote("$desc"), desc)
				.replaceAll(quote("$answer"), answer)
				.replaceAll(quote("$style"), colors[status]);
		send(email, name, feedback(lang), html);
	}
	
	public static void warnEmail(String email, String name, String lang, String data, String cause, String decision) {
		String html = getHTML(format("warning-%s.html", lang))
				.replaceAll(quote("$data"), data)
				.replaceAll(quote("$cause"), cause)
				.replaceAll(quote("$decision"), decision);
		send(email, name, warn(lang), html);
	}
	
	private static void send(String email, String name, String subject, String data) {
		Session session = Session.getDefaultInstance(new Properties(), null);
		try {
			Message msg = new MimeMessage(session);
			msg.setFrom(new InternetAddress(email("noreply")));
			msg.addRecipient(TO, new InternetAddress(email, name));
			msg.setSubject(subject);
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

	private static String getHTML(String file) {
		return new String(CloudStorage.getPrivate(file, CloudStorageFolder.SYSTEM_EMAIL), StandardCharsets.UTF_8);
	}
}