package com.wallet;

import com.wallet.service.GeminiAIService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AITestController {

    private final GeminiAIService geminiAIService;

    public AITestController(GeminiAIService geminiAIService) {
        this.geminiAIService = geminiAIService;
    }

    @GetMapping("/api/ai/chat")
    public String chat(
            @RequestParam Long userId,
            @RequestParam String question) {

        return geminiAIService.askAI(userId, question);
    }
}