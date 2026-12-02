package com.example.productrecommender.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record ProductRecommendationRequest(
        @NotBlank(message = "Описание товара обязательно")
        @Size(max = 1000, message = "Описание не должно превышать 1000 символов")
        String productDescription,

        @Pattern(
                regexp = "basic|extended",
                message = "Уровень контекста должен быть basic или extended"
        )
        String contextLevel
) {
    public ProductRecommendationRequest(String productDescription) {
        this(productDescription, "basic");
    }
}