package com.example.productrecommender.llm;

import com.example.productrecommender.config.OpenAiProperties;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
public class OpenAiLlmClient implements LlmClient {

    private final WebClient webClient;
    private final OpenAiProperties properties;

    public OpenAiLlmClient(WebClient openAiWebClient, OpenAiProperties properties) 
    {
        this.webClient = openAiWebClient;
        this.properties = properties;
    }

    @Override
    public String providerName() {
        return "openai";
    }

    @Override
    public LlmResponse generate(LlmRequest request) 
    {
        if (properties.apiKey() == null || properties.apiKey().isBlank())
        {
            throw new IllegalStateException("OpenAI API key is not configured");
        }

        Map<String, Object> body = Map.of("model", properties.model(), "messages", List.of(
            Map.of(
                "role", "user",
                "content", request.prompt()
            )
        ), "max_tokens", request.maxTokens(), "temperature", request.temperature());

        try 
        {
            Map response = webClient.post()
                .uri("/chat/completions")
                .bodyValue(body)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        clientResponse -> clientResponse
                                .createException()
                )
                .bodyToMono(Map.class)
                .block(properties.timeout());

            if (response == null) 
            {
                throw new IllegalStateException("OpenAI returned an empty response");
            }

            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");

            if (choices == null || choices.isEmpty()) 
            {
                throw new IllegalStateException("OpenAI returned no choices");
            }

            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");

            if (message == null || message.get("content") == null) 
                {
                throw new IllegalStateException("OpenAI returned empty content");
            }

            String answer = message.get("content").toString();

            return new LlmResponse(answer, providerName(), false);

        } catch (Exception exception) {
            throw new IllegalStateException("OpenAI request failed", exception);
        }
    }
}