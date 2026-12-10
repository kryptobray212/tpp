package ua.chernihiv.lab3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class Lab3Application {

    public static void main(String[] args) {
        // PostgreSQL не приймає застарілу назву часового поясу Europe/Kiev,
        // яку передає Java, тому для з'єднання з базою задаємо UTC
        System.setProperty("user.timezone", "UTC");
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(Lab3Application.class, args);
    }
}