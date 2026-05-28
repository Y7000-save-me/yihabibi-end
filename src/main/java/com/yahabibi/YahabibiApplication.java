package com.yahabibi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class YahabibiApplication {

    public static void main(String[] args) {
        SpringApplication.run(YahabibiApplication.class, args);
    }
}
