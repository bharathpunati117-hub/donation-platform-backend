package com.donation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DonationPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(DonationPlatformApplication.class, args);
        System.out.println("========================================");
        System.out.println("🚀 Donation Platform Backend Started!");
        System.out.println("📍 API URL: http://localhost:8080/api");
        System.out.println("========================================");
    }
}