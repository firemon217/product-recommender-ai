
package com.example.productrecommender.service;

import com.example.productrecommender.dto.ProductRecommendationRequest;
import com.example.productrecommender.dto.ProductRecommendationResponse;
import com.example.productrecommender.llm.AiGateway;
import com.example.productrecommender.llm.LlmRequest;
import com.example.productrecommender.llm.LlmResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRecommendationServiceTest 
{
    @Mock
    private AiGateway aiGateway;

    @InjectMocks
    private ProductRecommendationService service;

    @Test
    void shouldReturnRecommendationsFromAiGateway() 
    {
        String description = "Ноутбук для работы и учёбы";

        when(aiGateway.generate(any(LlmRequest.class)))
                .thenReturn(new LlmResponse(
                        "1. Мышь — для удобной работы.\n"
                                + "2. Сумка — для переноски ноутбука.",
                        "internal",
                        false
                ));

        ProductRecommendationResponse response =
                service.recommend(
                        new ProductRecommendationRequest(description)
                );

        assertNotNull(response);
        assertTrue(response.recommendations().contains("Мышь"));
        assertEquals("internal", response.provider());
        assertFalse(response.fallback());

        verify(aiGateway, times(1)).generate(any(LlmRequest.class));
    }

    @Test
    void shouldPreserveFallbackStatus() 
    {
        when(aiGateway.generate(any(LlmRequest.class)))
                .thenReturn(LlmResponse.fallback("Не удалось получить рекомендации."));

        ProductRecommendationResponse response = service.recommend(
                new ProductRecommendationRequest("Игровой ноутбук"));

        assertTrue(response.fallback());
        assertEquals("fallback", response.provider());
        assertTrue(response.recommendations().contains("Не удалось"));
    }

    @Test
    void shouldIncludeProductDescriptionInPrompt() 
    {
        String description = "Беспроводные наушники";

        when(aiGateway.generate(any(LlmRequest.class))).thenReturn(new LlmResponse(
                "Чехол и зарядное устройство",
                "internal",
                false
        ));

        service.recommend(new ProductRecommendationRequest(description));

        var captor = org.mockito.ArgumentCaptor.forClass(LlmRequest.class);

        verify(aiGateway).generate(captor.capture());

        assertTrue(captor.getValue().prompt().contains(description));
        assertEquals(500, captor.getValue().maxTokens());
    }
}
