package com.example.productrecommender.llm;

public record LlmResponse(String text, String provider, boolean fallback) 
{
    public static LlmResponse fallback(String message) 
    {
        return new LlmResponse(message, "fallback", true);
    }
}