import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Properties;

public class MailExceptionSender {

    private Exception exception;
    private String value;
    private Calendar calendar;
    private String appName;
    private String sendingForm = """
            Date: %s
            Time: %s
            
            ERROR RECEIVED:
            -----------------------------------
            %s
            -----------------------------------
            EXCEPTION WAS INVOKED BY THE VALUE:
            -----------------------------------
            %s
            -----------------------------------
            Application: %s;
            OS Version: %s;
            JRE Version: %s.
            """;

    public MailExceptionSender(Exception exception, String appName) {
        this.calendar = Calendar.getInstance();
        this.exception = exception;
        this.appName = appName;
        this.value = "UNDEFINED";
    }

    public MailExceptionSender(Exception exception,String value, String appName) {
        this.calendar = Calendar.getInstance();
        this.exception = exception;
        this.value = value;
        this.appName = appName;
    }

    public boolean sendException() {

        Properties properties = loadProperties("prompt.properties");
        Properties userProperties = loadProperties("userPrompt.properties");

        Session session = Session.getDefaultInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(userProperties.getProperty("usernameFrom"),
                                                    userProperties.getProperty("password"));
            }
        });

        try{

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(userProperties.getProperty("usernameFrom")));
            message.addRecipient(Message.RecipientType.TO,new InternetAddress(userProperties.getProperty("usernameTo")));
            message.setSubject("Exception report");
            message.setText(getFullInfo());
            Transport.send(message);
            System.out.println("Email was sent!");

        } catch (MessagingException e) {
            System.out.println("Couldn't create session for mail: " + e.getMessage());
            return false;
        }
        return true;
    }

    private String getFullInfo() {

        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.ENGLISH);
        String date = dateFormat.format(calendar.getTime());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        String time = timeFormat.format(calendar.getTime());

        String exception = String.valueOf(this.exception);
        StringBuilder exceptionBuilder = new StringBuilder(exception);
        for(StackTraceElement element:this.exception.getStackTrace()){
            exceptionBuilder.append("\n\t\t").append(element);
        }

        String osName = System.getProperty("os.name");
        String javaVersion = System.getProperty("java.version");
        return String.format(sendingForm, date, time, exceptionBuilder,value, appName, osName, javaVersion);
    }

    private Properties loadProperties(String fileName) {
        Properties properties = new Properties();
        try{
            Path resourcePath = Paths.get(this.getClass().getResource(fileName).toURI());
            properties.load(new FileInputStream(resourcePath.toString()));
        } catch (IOException | URISyntaxException e) {
            System.out.println("Couldn't find/read properties file: " + e.getMessage());
        }
        return properties;
    }



}
