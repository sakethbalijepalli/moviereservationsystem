package com.saketh.moviereservationsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MoviereservationsystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(MoviereservationsystemApplication.class, args);
    }
}