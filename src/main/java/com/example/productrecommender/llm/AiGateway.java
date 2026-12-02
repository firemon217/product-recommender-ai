
package com.example.productrecommender.llm;

import com.example.productrecommender.config.LlmProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AiGateway 
{
    private static final Logger log = LoggerFactory.getLogger(AiGateway.class);
    private static final int MAX_ATTEMPTS = 2;

    private final Map<String, LlmClient> clients;
    private final LlmProperties properties;
    private final MeterRegistry meterRegistry;

    public AiGateway(List<LlmClient> clients, LlmProperties properties, MeterRegistry meterRegistry) 
    {
        this.clients = clients.stream().collect(Collectors.toMap(
            LlmClient::providerName,
            Function.identity()
        ));

        this.properties = properties;
        this.meterRegistry = meterRegistry;
    }

    public LlmResponse generate(LlmRequest request) 
    {
        String primaryName = properties.getActiveProvider();
        String fallbackName = properties.getFallbackProvider();

        LlmClient primary = clients.get(primaryName);

        if (primary == null) 
            throw new IllegalStateException("Unknown primary LLM provider: " + primaryName);

        LlmResponse response = tryGenerate(primary, request);

        if (response != null)
            return response;
        
        if (!fallbackName.equals(primaryName)) 
        {
            LlmClient fallback = clients.get(fallbackName);

            if (fallback != null) 
            {
                response = tryGenerate(fallback, request);

                if (response != null) 
                {
                    meterRegistry.counter("llm.fallback", "provider", fallbackName).increment();

                    log.warn("Fallback provider {} was used", fallbackName);

                    return new LlmResponse(response.text(), response.provider(), true);
                }
            }
        }

        meterRegistry.counter("llm.requests", "provider", primaryName, "status", "fallback").increment();

        log.error("All configured LLM providers failed");

        return LlmResponse.fallback("Сервис рекомендаций временно недоступен." + "Попробуйте позже.");
    }

    private LlmResponse tryGenerate(LlmClient client, LlmRequest request) {

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) 
        {
            try 
            {
                LlmResponse response = client.generate(request);
                meterRegistry.counter("llm.requests", "provider", client.providerName(), "status", "success").increment();
                return response;
            } catch (Exception exception) {

                log.warn("LLM provider {} failed, attempt {}/{}", client.providerName(), attempt, MAX_ATTEMPTS);

                if (attempt == MAX_ATTEMPTS) 
                {
                    meterRegistry.counter("llm.requests", "provider", client.providerName(), "status", "error").increment();
                }
            }
        }

        return null;
    }
}
