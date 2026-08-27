package com.rikkei.smarthub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SmartHub - AI-Powered Smart Logistics Operations Center.
 *
 * Core backend tích hợp 4 phân hệ:
 *   1. RAG        - Tra cứu tri thức quy chế vận chuyển.
 *   2. Agent      - Tự động xử lý sự cố qua Function Calling.
 *   3. MCP Client - Đối soát dữ liệu qua Model Context Protocol.
 *   4. LLMOps     - Giám sát Trace/Token/Latency qua Langfuse (OTLP).
 */
@SpringBootApplication
public class SmartHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartHubApplication.class, args);
    }
}
