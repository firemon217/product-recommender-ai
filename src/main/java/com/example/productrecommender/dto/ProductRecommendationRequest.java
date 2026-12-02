package com.example.productrecommender.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductRecommendationRequest(
        @NotBlank(message = "Описание товара обязательно")
        @Size(max = 1000, message = "Описание не должно превышать 1000 символов")
        String productDescription
) {}
