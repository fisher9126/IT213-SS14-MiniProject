package com.rikkei.mcpserver;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * SmartHub MCP Server (Phân hệ 3).
 *
 * Chạy như một tiến trình độc lập qua Stdio Transport, công khai các công cụ
 * truy vấn dữ liệu logistics cho AI Client (smarthub-app).
 *
 * LƯU Ý STDIO POLLUTION: toàn bộ log được đẩy sang STDERR (xem logback-spring.xml)
 * và banner bị tắt để giữ STDOUT hoàn toàn sạch cho gói tin JSON-RPC.
 */
@SpringBootApplication
public class McpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
    }

    /** Đăng ký các @Tool trong LogisticsAnalyticsTools thành MCP Tools. */
    @Bean
    public ToolCallbackProvider logisticsTools(LogisticsAnalyticsTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }
}
