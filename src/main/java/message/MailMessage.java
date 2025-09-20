package message;

import lombok.Getter;
import lombok.Setter;
import serviceClasses.FileIO;
import serviceClasses.SessionProperties;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public abstract class MailMessage {
    @Getter@Setter
    protected String title;
    @Getter@Setter
    protected String sendingForm;

    public MailMessage(String pathToPattern, String title) {
        this.title = title;
        sendingForm = FileIO.toText(pathToPattern);
    }

    public abstract boolean send();

    protected MimeMessage createMessage(String title, String text) throws MessagingException {
        MimeMessage message = new MimeMessage(createSession());
        message.setFrom(new InternetAddress(SessionProperties.MAIL_AUTH_PROPERTIES.getProperty("usernameFrom")));
        message.addRecipient(Message.RecipientType.TO,new InternetAddress(SessionProperties.MAIL_AUTH_PROPERTIES
                .getProperty("usernameTo")));
        message.setSubject(title);
        message.setText(text);
        return message;
    }

    private Session createSession() {
        return Session.getDefaultInstance(SessionProperties.MAIL_SESSION_PROPERTIES, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SessionProperties.MAIL_AUTH_PROPERTIES.getProperty("usernameFrom"),
                        SessionProperties.MAIL_AUTH_PROPERTIES.getProperty("password"));
            }
        });
    }
}
