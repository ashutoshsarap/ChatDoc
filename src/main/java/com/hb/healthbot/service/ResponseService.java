package com.hb.healthbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hb.healthbot.model.UserQuery;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class ResponseService {

    private final WebClient webClient;

    public ResponseService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiKey;

    public String generateQueryResponse(UserQuery userQuery) {

        String prompt=buildPrompt(userQuery);

        Map<String,Object> requestBody=Map.of(
                "contents", new Object[]{
                        Map.of(
                                "parts", new Object[]{
                                        Map.of("text", prompt)
                                }
                        )
                }
        );

        String response=webClient.post()
                .uri(geminiApiUrl + geminiKey)
                .header("Content-Type","application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return extractResponseContent(response);

    }

    private String extractResponseContent(String response) {
        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response);
            return rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        }catch (Exception e){
            return "Error processing request  "+e.getMessage();
        }
    }

    private String buildPrompt(UserQuery userQuery) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("Respond like a friendly doctor: give simple explanations, possible causes, and care tips, but never give a confirmed diagnosis or prescriptions, make sure the answer must strictly be less than 1400 characters for the following query");
        prompt.append(userQuery.getQuery());
        return prompt.toString();

    }

}
