package saarthi_backend.controller;

import org.springframework.web.bind.annotation.*;

import saarthi_backend.Service.GeminiService;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class GeminiController {

    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/ask")
    public String askAI(@RequestParam String question) {
        return geminiService.askGemini(question);
    }
}
