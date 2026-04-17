package com.emailgenerator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;   // ✅ ADD THIS

@EnableScheduling   // ✅ ADD THIS
@SpringBootApplication
public class EmailGeneratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmailGeneratorApplication.class, args);
    }
}
