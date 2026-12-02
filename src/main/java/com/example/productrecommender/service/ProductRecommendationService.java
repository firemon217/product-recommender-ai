package com.example.productrecommender.service;

import com.example.productrecommender.dto.ProductRecommendationRequest;
import com.example.productrecommender.dto.ProductRecommendationResponse;
import com.example.productrecommender.llm.AiGateway;
import com.example.productrecommender.llm.LlmRequest;
import com.example.productrecommender.llm.LlmResponse;
import org.springframework.stereotype.Service;

@Service
public class ProductRecommendationService 
{
    private final AiGateway aiGateway;

    public ProductRecommendationService(AiGateway aiGateway) 
    {
        this.aiGateway = aiGateway;
    }

    public ProductRecommendationResponse recommend(ProductRecommendationRequest request) 
    {
        String prompt = buildPrompt(request.productDescription());

        LlmRequest llmRequest = new LlmRequest(prompt, 500, 0.4);
        LlmResponse response = aiGateway.generate(llmRequest);

        return new ProductRecommendationResponse(response.text(), response.provider(), response.fallback());
    }

    private String buildPrompt(String productDescription) {
        return """
                Ты — помощник интернет-магазина.
                Подбери 5 сопутствующих товаров к указанному товару.

                Требования:
                1. Учитывай назначение основного товара.
                2. Предлагай действительно полезные дополнения.
                3. Для каждого товара объясни, зачем он нужен.
                4. Не выдумывай цены, наличие и характеристики.
                5. Ответ дай на русском языке в виде нумерованного списка.

                Описание основного товара:
                %s
                """.formatted(productDescription);
    }
}
