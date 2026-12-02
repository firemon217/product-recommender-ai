package com.example.productrecommender.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.llm")
public class LlmProperties 
{
    private String activeProvider = "internal";
    private String fallbackProvider = "internal";

    public String getActiveProvider() 
    {
        return activeProvider;
    }

    public void setActiveProvider(String activeProvider) 
    {
        this.activeProvider = activeProvider;
    }

    public String getFallbackProvider() 
    {
        return fallbackProvider;
    }

    public void setFallbackProvider(String fallbackProvider) 
    {
        this.fallbackProvider = fallbackProvider;
    }
}