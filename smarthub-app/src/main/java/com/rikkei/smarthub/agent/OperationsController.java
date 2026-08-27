package com.rikkei.smarthub.agent;

import org.springframework.web.bind.annotation.*;

/**
 * Phân hệ 2 (Agent) - REST API tiếp nhận tin nhắn phản ánh sự cố.
 *   POST /api/v1/operations/chat   body: { "message": "..." }
 */
@RestController
@RequestMapping("/api/v1/operations")
public class OperationsController {

    private final OperationsService operationsService;

    public OperationsController(OperationsService operationsService) {
        this.operationsService = operationsService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return new ChatResponse(operationsService.handle(request.message()));
    }

    public record ChatRequest(String message) {}
    public record ChatResponse(String reply) {}
}
