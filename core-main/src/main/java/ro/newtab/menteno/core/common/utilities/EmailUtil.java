package ro.newtab.menteno.core.common.utilities;

import jakarta.activation.DataHandler;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;

import java.util.Date;
import java.util.Map;

public class EmailUtil {
    public static void sendEmail(Session session, String fromEmail, String fromName, String toEmail, String subject, String body) {
        try {
            MimeMessage msg = new MimeMessage(session);
            msg.addHeader("Content-type", "text/HTML; charset=UTF-8");
            msg.addHeader("format", "flowed");
            msg.addHeader("Content-Transfer-Encoding", "8bit");

            msg.setFrom(new InternetAddress(fromEmail, fromName));

            msg.setSubject(subject, "UTF-8");

            msg.setContent(body, "text/html");
            msg.setSentDate(new Date());
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail, false));
            System.out.println("Message is ready");
            Transport.send(msg);

            System.out.println("E-mail Sent Successfully!!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void sendEmailWithAttachment(Session session, String fromEmail, String fromName, String toEmail, String subject, String body, byte[] content, String attachmentName, String contentType) {
        try {
            MimeMessage msg = new MimeMessage(session);
            msg.addHeader("Content-type", "text/HTML; charset=UTF-8");
            msg.addHeader("format", "flowed");
            msg.addHeader("Content-Transfer-Encoding", "8bit");

            msg.setFrom(new InternetAddress(fromEmail, fromName));
            msg.setSubject(subject, "UTF-8");
            msg.setSentDate(new Date());
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail, false));

            Multipart multipart = new MimeMultipart();

            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setContent(body, "text/html");
            multipart.addBodyPart(messageBodyPart);

            BodyPart attachment = new MimeBodyPart();
            ByteArrayDataSource bds = new ByteArrayDataSource(content, contentType);
            attachment.setDataHandler(new DataHandler(bds));
            attachment.setFileName(attachmentName);
            multipart.addBodyPart(attachment);

            msg.setContent(multipart);

            Transport.send(msg);
            System.out.println("EMail Sent Successfully with attachment!!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String geContentFromTemplate(FreeMarkerConfigurer freeMarkerConfigurer, Map<String, Object> model, String template, String language) {
        StringBuilder content = new StringBuilder();

        try {
            content.append(FreeMarkerTemplateUtils.processTemplateIntoString(freeMarkerConfigurer.createConfiguration().getTemplate(language + "/" + template), model));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return content.toString();
    }

}
