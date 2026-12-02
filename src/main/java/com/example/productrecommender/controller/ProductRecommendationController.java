package com.example.productrecommender.controller;

import com.example.productrecommender.dto.ProductRecommendationRequest;
import com.example.productrecommender.dto.ProductRecommendationResponse;
import com.example.productrecommender.service.ProductRecommendationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/recommendations")
public class ProductRecommendationController 
{
    private final ProductRecommendationService service;

    public ProductRecommendationController(ProductRecommendationService service) 
    {
        this.service = service;
    }

    @PostMapping
    public ProductRecommendationResponse recommend(@Valid @RequestBody ProductRecommendationRequest request) 
    {
        return service.recommend(request);
    }
}
