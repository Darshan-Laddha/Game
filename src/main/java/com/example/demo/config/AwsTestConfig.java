package com.example.demo.config;

import io.awspring.cloud.s3.S3Template;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AwsTestConfig {

    @Bean
    public CommandLineRunner testCloud(S3Template s3Template) {
        return args -> {
            try {
                s3Template.createBucket("game-bucket");
                System.out.println("🚀 Success! Created bucket in LocalStack.");
            } catch (Exception e) {
                System.out.println("❌ Connection failed: " + e.getMessage());
            }
        };
    }
}
