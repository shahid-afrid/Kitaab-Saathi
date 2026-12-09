package com.kitabsaathi.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

@Service
public class GeminiSuggestionService {
    private final String apiKey; private final RestClient client; private final ObjectMapper mapper;
    public GeminiSuggestionService(@Value("${kitab-saathi.gemini-api-key:}") String apiKey,ObjectMapper mapper){this.apiKey=apiKey;this.mapper=mapper;this.client=RestClient.create("https://generativelanguage.googleapis.com");}
    public Map<String,Object> suggest(String description){
        if(apiKey.isBlank()) return Map.of("available",false,"message","Smart Saathi is not configured yet; you can still publish manually.");
        try { String prompt="Return JSON with category, subject, course, language, and improvedDescription for this educational resource: "+description; String raw=client.post().uri(uri->uri.path("/v1beta/models/gemini-1.5-flash:generateContent").queryParam("key",apiKey).build()).body(Map.of("contents",new Object[]{Map.of("parts",new Object[]{Map.of("text",prompt)})})).retrieve().body(String.class); JsonNode root=mapper.readTree(raw); String text=root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText(); return Map.of("available",true,"reviewRequired",true,"suggestion",text); } catch(Exception ignored) { return Map.of("available",false,"message","Smart Saathi is temporarily unavailable; your draft was not changed."); }
    }
}
