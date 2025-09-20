package serviceClasses;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class SessionProperties {

    public final static Properties MAIL_SESSION_PROPERTIES = loadProperties("src/main/resources/property/mailSessionConfig.properties");
    public final static Properties MAIL_AUTH_PROPERTIES = loadProperties("src/main/resources/property/mailAuthConfig.properties");

    private static Properties loadProperties(String path) {
        Properties properties = new Properties();
        try{
            properties.load(new FileInputStream(path));
        } catch (IOException e) {
            System.out.println("An exception occurred: couldn't read the text file: " + path);
        }
        return properties;
    }



}
