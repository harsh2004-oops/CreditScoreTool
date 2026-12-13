package com.creditscore.scoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.creditscore")
public class CreditScoringApplication {
    public static void main(String[] args) {
        SpringApplication.run(CreditScoringApplication.class, args);
    }
}
