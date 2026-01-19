package ro.newtab.menteno.core.common.service;

public interface EmailService {
    void sendEmail(String emailTo, String subject, String body, String language);

    void sendEmailWithAttachment(String emailTo, String subject, String body, byte[] content, String attachmentFileName, String contentType, String language);
}
