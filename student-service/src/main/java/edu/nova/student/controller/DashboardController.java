
package edu.nova.student.controller;

import edu.nova.student.service.ChatbotContextService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final ChatbotContextService contextService;

    public DashboardController(ChatbotContextService contextService) {
        this.contextService = contextService;
    }

    @GetMapping("/resumen")
    public Map<String, Long> obtenerResumen() {
        return contextService.obtenerResumenDashboard();
    }
}
