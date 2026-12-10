package ua.chernihiv.rgr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class RgrApplication {

    public static void main(String[] args) {
        // PostgreSQL не приймає застарілу назву часового поясу Europe/Kiev,
        // яку передає Java на Windows, тому задаємо UTC
        System.setProperty("user.timezone", "UTC");
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(RgrApplication.class, args);
    }
}
