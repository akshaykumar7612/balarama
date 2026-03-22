package com.balarama.app;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BalaramaAppApplication {

    public static void main(String[] args) {
        // Ensure all date/time persistence uses IST (Asia/Kolkata)
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(BalaramaAppApplication.class, args);
    }
}