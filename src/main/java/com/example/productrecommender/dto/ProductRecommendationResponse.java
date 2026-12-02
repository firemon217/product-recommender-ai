package com.example.productrecommender.dto;

public record ProductRecommendationResponse(String recommendations, String provider, boolean fallback) {}
