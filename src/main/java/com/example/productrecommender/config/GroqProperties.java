package com.example.productrecommender.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.llm.groq")
public record GroqProperties(String baseUrl, String apiKey, String model, Duration timeout) {}