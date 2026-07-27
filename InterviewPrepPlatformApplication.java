package com.interviewprep.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI-Based Interview Preparation Platform
 * <p>
 * Entry point for the Spring Boot application. This platform allows users to:
 * - Register/login
 * - Browse a question bank by topic and difficulty
 * - Start mock interview sessions
 * - Submit answers and receive AI-assisted evaluation & feedback
 * - Track progress and performance history
 */
@SpringBootApplication
public class InterviewPrepPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(InterviewPrepPlatformApplication.class, args);
    }
}
