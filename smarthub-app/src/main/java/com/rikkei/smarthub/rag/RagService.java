package com.rikkei.smarthub.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

/**
 * Phân hệ 1 (RAG) - Dịch vụ hỏi đáp quy chế vận chuyển.
 *
 * Sử dụng QuestionAnswerAdvisor để truy hồi ngữ cảnh từ Pgvector,
 * kết hợp System Prompt bắt buộc trích dẫn nguồn và chống ảo tưởng
 * (Anti-Hallucination).
 */
@Service
public class RagService {

    private static final String SYSTEM_PROMPT = """
            Bạn là trợ lý tra cứu quy chế vận chuyển của RikkeiExpress.
            Nguyên tắc BẮT BUỘC:
            1. CHỈ trả lời dựa trên ngữ cảnh (context) được cung cấp bên dưới.
            2. LUÔN trích dẫn nguồn cụ thể: tên tài liệu, số trang, hoặc số điều/khoản.
            3. Nếu ngữ cảnh KHÔNG chứa thông tin cần thiết, hãy trả lời lịch sự:
               "Tôi không tìm thấy thông tin này trong tài liệu quy chế."
               TUYỆT ĐỐI KHÔNG được bịa đặt hay suy diễn số liệu.
            4. Trả lời bằng tiếng Việt, ngắn gọn, chính xác.
            """;

    // RQ-01: Ngưỡng tương đồng Cosine để loại bỏ các đoạn không liên quan.
    private static final double SIMILARITY_THRESHOLD = 0.65;
    private static final int TOP_K = 4;

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public RagService(ChatClient chatClient, VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    public String ask(String question) {
        SearchRequest searchRequest = SearchRequest.builder()
                .topK(TOP_K)
                .similarityThreshold(SIMILARITY_THRESHOLD)
                .build();

        QuestionAnswerAdvisor qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(searchRequest)
                .build();

        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(question)
                .advisors(qaAdvisor)
                .call()
                .content();
    }
}
