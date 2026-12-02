package com.boost.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BoostBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BoostBackendApplication.class, args);
    }
}
