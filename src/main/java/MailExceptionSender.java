import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MailExceptionSender {

    private final Exception EXCEPTION;
    private final String VALUE;
    private final String APP_NAME;
    private final Calendar CALENDAR;
    private final String SENDING_FORM;

    public MailExceptionSender(Exception exception, String appName) {
        this(exception, "UNDEFINED", appName);
    }

    public MailExceptionSender(Exception exception, String value, String appName) {
        this.EXCEPTION = exception;
        this.VALUE = value;
        this.APP_NAME = appName;
        CALENDAR = Calendar.getInstance();
        SENDING_FORM = FileIO.toText("src/main/resources/pattern/sendingForm");
    }

    public boolean sendException() {

        try{
            MimeMessage message = createMessage(createSession());
            Transport.send(message);
            System.out.println("Email was sent!");

        } catch (MessagingException e) {
            return false;
        }
        return true;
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

    private MimeMessage createMessage(Session session) throws MessagingException {
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(SessionProperties.MAIL_AUTH_PROPERTIES.getProperty("usernameFrom")));
        message.addRecipient(Message.RecipientType.TO,new InternetAddress(SessionProperties.MAIL_AUTH_PROPERTIES
                                                                                           .getProperty("usernameTo")));
        message.setSubject("Exception report");
        message.setText(getFullInfo());
        return message;
    }

    private String getFullInfo() {

        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.ENGLISH);
        String date = dateFormat.format(CALENDAR.getTime());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        String time = timeFormat.format(CALENDAR.getTime());

        String exception = String.valueOf(this.EXCEPTION);
        StringBuilder exceptionBuilder = new StringBuilder(exception);
        for(StackTraceElement element:this.EXCEPTION.getStackTrace()){
            exceptionBuilder.append("\n\t\t").append(element);
        }

        String osName = System.getProperty("os.name");
        String javaVersion = System.getProperty("java.version");
        return String.format(SENDING_FORM, date, time, exceptionBuilder, VALUE, APP_NAME, osName, javaVersion);
    }





}
