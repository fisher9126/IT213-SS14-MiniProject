package com.rikkei.smarthub.analytics;

import org.springframework.web.bind.annotation.*;

/**
 * Phân hệ 3 (MCP) - REST API phân tích dữ liệu qua MCP Server.
 *   POST /api/v1/analytics/ask   body: { "question": "..." }
 */
@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @PostMapping("/ask")
    public AnalyticsResponse ask(@RequestBody AnalyticsRequest request) {
        return new AnalyticsResponse(analyticsService.ask(request.question()));
    }

    public record AnalyticsRequest(String question) {}
    public record AnalyticsResponse(String report) {}
}
