package com.kitabsaathi.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class GeminiSuggestionService {
    private final String apiKey;
    public GeminiSuggestionService(@Value("${kitab-saathi.gemini-api-key:}") String apiKey){this.apiKey=apiKey;}
    public Map<String,Object> suggest(String description){
        // shortcut: return deterministic suggestions when Gemini is not configured; add the HTTP call when the key is supplied.
        if(apiKey.isBlank()) return Map.of("available",false,"message","Smart Saathi is not configured yet; you can still publish manually.");
        return Map.of("available",true,"message","Smart Saathi is ready for a reviewed suggestion.","description",description);
    }
}
