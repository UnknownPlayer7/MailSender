package message;

import javax.mail.*;
import javax.mail.internet.MimeMessage;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ExceptionMessage extends MailMessage{

    protected final String APP_NAME;
    protected final Calendar CALENDAR;
    protected final Exception EXCEPTION;
    protected final String VALUE;

    public ExceptionMessage(Exception exception, String value, String appName) {
        super("src/main/resources/pattern/sendingForm", "Exception");
        EXCEPTION = exception;
        VALUE = value;
        APP_NAME = appName;
        CALENDAR = Calendar.getInstance();
    }

    @Override
    public boolean send() {

        try{
            MimeMessage message = createMessage("Exception message", createText());
            Transport.send(message);
            System.out.println("Email was sent!");

        } catch (MessagingException e) {
            System.out.println(e.getMessage());
            return false;
        }
        return true;
    }

    private String createText() {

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
        return String.format(sendingForm, date, time, exceptionBuilder, VALUE, APP_NAME, osName, javaVersion);
    }





}
