package com.example.productrecommender.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableConfigurationProperties({OpenAiProperties.class, GroqProperties.class})
public class LlmConfig {

    @Bean
    public WebClient openAiWebClient(WebClient.Builder builder, OpenAiProperties properties) 
    {
        return builder.baseUrl(properties.baseUrl())
            .defaultHeader(
                    "Authorization",
                    "Bearer " + properties.apiKey()
            )
            .defaultHeader("Content-Type", "application/json")
            .build();
    }

    @Bean
    public WebClient groqWebClient(WebClient.Builder builder, GroqProperties properties) 
    {
        return builder.baseUrl(properties.baseUrl())
            .defaultHeader(
                    "Authorization",
                    "Bearer " + properties.apiKey()
            )
            .defaultHeader("Content-Type", "application/json")
            .build();
    }
}