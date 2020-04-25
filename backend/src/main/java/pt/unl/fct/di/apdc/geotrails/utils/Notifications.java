package pt.unl.fct.di.apdc.geotrails.utils;

import static javax.mail.Message.RecipientType.TO;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Email.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import org.springframework.stereotype.Component;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;

@Component
public class Notifications {

	public void confirmationEmail(String name, String email, String lang) {
		Session session = Session.getDefaultInstance(new Properties(), null);
		try {
			Message msg = new MimeMessage(session);
			msg.setFrom(new InternetAddress(email("noreply")));
			msg.addRecipient(TO, new InternetAddress(email, "Gonçalo"));
			msg.setSubject(lang.equalsIgnoreCase(Constants.Languages.EN) ? CONFIRMATION_EN : CONFIRMATION_PT);
			String data = new String(CloudStorage.getPrivate(String.format("confirmation-%s.html", lang), CloudStorageFolder.SYSTEM), StandardCharsets.UTF_8);
			data.replaceAll("$name", name);
			Multipart multi = new MimeMultipart();
			MimeBodyPart html = new MimeBodyPart();
			html.setContent(data, "text/html");
			multi.addBodyPart(html);
			msg.setContent(multi);
			Transport.send(msg);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}