package com.kitabsaathi.ai;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final GeminiSuggestionService gemini; private final SessionService sessions;
    public AiController(GeminiSuggestionService gemini,SessionService sessions){this.gemini=gemini;this.sessions=sessions;}
    public record Suggestion(@NotBlank String description){}
    @PostMapping("/suggest") public Map<String,Object> suggest(@RequestBody Suggestion body,HttpServletRequest request){sessions.require(AuthController.token(request));return gemini.suggest(body.description());}
}
