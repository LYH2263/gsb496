package com.homework;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HomeworkSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(HomeworkSystemApplication.class, args);
    }
}
