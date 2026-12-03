
package edu.nova.student.controller;

import edu.nova.student.dto.ChatRequest;
import edu.nova.student.dto.ChatResponse;
import edu.nova.student.service.ChatbotService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> conversar(
            @RequestBody ChatRequest request) {

        return ResponseEntity.ok(
                chatbotService.responder(request)
        );
    }
}
