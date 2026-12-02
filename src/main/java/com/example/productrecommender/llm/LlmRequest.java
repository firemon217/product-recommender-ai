package com.example.productrecommender.llm;

public record LlmRequest(String prompt, int maxTokens, double temperature) { }