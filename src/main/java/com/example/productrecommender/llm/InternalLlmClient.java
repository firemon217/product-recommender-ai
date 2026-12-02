package com.example.productrecommender.llm;

import org.springframework.stereotype.Component;

@Component
public class InternalLlmClient implements LlmClient 
{
    @Override
    public String providerName() {
        return "internal";
    }

    @Override
    public LlmResponse generate(LlmRequest request) 
    {
        String answer = """
                Рекомендации сопутствующих товаров:

                1. Беспроводная мышь.
                2. Сумка для ноутбука.
                3. Внешний монитор.
                4. Подставка для ноутбука.
                5. USB-C адаптер.
                """;

        return new LlmResponse(answer, providerName(), false);
    }
}