package tech.hemantsharma.findmycab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class FindMyCabApplication {

    public static void main(String[] args) {
        SpringApplication.run(FindMyCabApplication.class, args);
    }

}
