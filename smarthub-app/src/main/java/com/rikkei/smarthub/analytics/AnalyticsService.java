package com.rikkei.smarthub.analytics;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

/**
 * Phân hệ 3 (MCP) - Đối soát & phân tích dữ liệu vận hành.
 *
 * Ban Giám đốc hỏi bằng ngôn ngữ tự nhiên; ChatClient sử dụng các công cụ
 * được MCP Server (smarthub-mcp-server) công khai qua Stdio Transport.
 * Spring AI tự chuyển MCP Tools thành Function Callbacks thông qua
 * ToolCallbackProvider được autoconfig của spring-ai-starter-mcp-client cung cấp.
 */
@Service
public class AnalyticsService {

    private static final String SYSTEM_PROMPT = """
            Bạn là chuyên viên phân tích dữ liệu vận hành của RikkeiExpress.
            Hãy dùng các công cụ dữ liệu sẵn có (qua MCP) để truy vấn và tổng hợp
            số liệu theo yêu cầu của ban giám đốc. Khi phù hợp, trình bày kết quả
            dưới dạng bảng hoặc báo cáo Markdown, kèm nhận xét ngắn gọn bằng tiếng Việt.
            Chỉ dựa trên dữ liệu công cụ trả về, không suy diễn số liệu.
            """;

    private final ChatClient chatClient;
    private final ToolCallbackProvider mcpToolCallbackProvider;

    public AnalyticsService(ChatClient chatClient, ToolCallbackProvider mcpToolCallbackProvider) {
        this.chatClient = chatClient;
        this.mcpToolCallbackProvider = mcpToolCallbackProvider;
    }

    public String ask(String question) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(question)
                .toolCallbacks(mcpToolCallbackProvider)
                .call()
                .content();
    }
}
