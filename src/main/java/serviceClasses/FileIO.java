package serviceClasses;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class FileIO {

    public static String toText(String path) {
        StringBuilder builder = new StringBuilder();
        try(BufferedReader reader = new BufferedReader(new FileReader(path))) {
            while (reader.ready()) {
                builder.append(reader.readLine()).append("\n");
            }
        } catch (IOException e) {
            System.out.println("An exception occurred: couldn't read the text file: " + path);
        }
        return builder.toString();
    }

}
