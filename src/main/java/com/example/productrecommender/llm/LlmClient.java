package com.example.productrecommender.llm;

public interface LlmClient 
{
    String providerName();

    LlmResponse generate(LlmRequest request);
}