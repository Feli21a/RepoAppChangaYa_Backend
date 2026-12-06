package com.changaya.changaya_backend.apis;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ChatGPTClient {

    private final WebClient webClient;

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.url}")
    private String apiUrl;

    /** Modelo de OpenAI. Se cambia con la variable OPENAI_MODELO, sin tocar código. */
    @Value("${openai.modelo:gpt-4o-mini}")
    private String modelo;

    public ChatGPTClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String enviarPrompt(String prompt) {
        Map<String, Object> request = Map.of(
                "model", modelo,
                "messages", List.of(Map.of("role", "user", "content", prompt)),
                "max_tokens", 200
        );

        try {
            String response = this.webClient.post()
                    .uri(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            //Parsear JSON
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            return root.path("choices").get(0).path("message").path("content").asText();

        } catch (WebClientResponseException.TooManyRequests e) {
            return "Error: Demasiadas peticiones a la API de OpenAI. Intenta de nuevo en unos segundos.";
        } catch (Exception e) {
            return "Error inesperado: " + e.getMessage();
        }
    }
}
