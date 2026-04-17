package com.emailgenerator.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;
    @SuppressWarnings("unchecked")

    public String generateEmail(String prompt) {

        WebClient webClient = WebClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        Map<String, Object> response = webClient.post()
                .uri("/v1/models/gemini-2.5-flash:generateContent")
                .header("x-goog-api-key", apiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        if (response == null) {
            return "No response from Gemini API.";
        }

        try {
        	List<Map<String, Object>> candidates =
        	        (List<Map<String, Object>>) response.get("candidates");
        	Map<String, Object> contentWrapper = candidates.get(0);
        	Map<String, Object> content =
        			(Map<String, Object>) contentWrapper.get("content");
        	      
        	List<Map<String, Object>> parts =
        	        (List<Map<String, Object>>) content.get("parts");

            return (String) parts.get(0).get("text");

        } catch (Exception e) {
            e.printStackTrace();
            return "Error extracting AI response.";
        }
    }
}