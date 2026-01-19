package ro.newtab.menteno.core.common.service.impl;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.config.AppProperties;
import ro.newtab.menteno.core.common.service.EmailService;
import ro.newtab.menteno.core.common.utilities.EmailUtil;

import java.util.Properties;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final AppProperties appProperties;
    private final TranslationService translationService;

    @Async
    public void sendEmail(String emailTo, String subject, String body, String language) {
        Properties props = new Properties();
        props.put("mail.smtp.host", appProperties.getEmail().getHost());
        props.put("mail.smtp.socketFactory.port", appProperties.getEmail().getPort());
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", appProperties.getEmail().getPort());

        Authenticator auth = new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(appProperties.getEmail().getFrom(), appProperties.getEmail().getPassword());
            }
        };

        Session session = Session.getDefaultInstance(props, auth);
        EmailUtil.sendEmail(session, appProperties.getEmail().getFrom(), translationService.translate("email.from",
                new String[]{}, language), emailTo, subject, body);
    }

    @Async
    public void sendEmailWithAttachment(String emailTo, String subject, String body, byte[] content, String attachmentFileName, String contentType, String language) {
        Properties props = new Properties();
        props.put("mail.smtp.host", appProperties.getEmail().getHost());
        props.put("mail.smtp.socketFactory.port", appProperties.getEmail().getPort());
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", appProperties.getEmail().getPort());

        Authenticator auth = new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(appProperties.getEmail().getFrom(), appProperties.getEmail().getPassword());
            }
        };

        Session session = Session.getDefaultInstance(props, auth);
        EmailUtil.sendEmailWithAttachment(session, appProperties.getEmail().getFrom(), translationService.translate("email.from",
                new String[]{}, language), emailTo, subject, body, content, attachmentFileName, contentType);
    }
}
