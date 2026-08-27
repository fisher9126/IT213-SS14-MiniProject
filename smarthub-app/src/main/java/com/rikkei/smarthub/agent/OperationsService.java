package com.rikkei.smarthub.agent;

import com.rikkei.smarthub.agent.tools.OperationsTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Phân hệ 2 (Agent) - Trợ lý vận hành tự động xử lý sự cố.
 *
 * Nhận tin nhắn ngôn ngữ tự nhiên -> bóc tách 4 thực thể cốt lõi
 * (trackingCode, incidentType, hubCode, severity) -> tự động gọi Tool
 * tạo phiếu sự cố và cập nhật trạng thái đơn hàng.
 */
@Service
public class OperationsService {

    private static final String SYSTEM_PROMPT = """
            Bạn là Trợ lý Vận hành của RikkeiExpress, chuyên xử lý phản ánh sự cố đơn hàng.

            Khi khách hàng nhắn tin, hãy phân tích và bóc tách 4 thực thể:
              - trackingCode : mã vận đơn (ví dụ RK-2026-001)
              - incidentType : HỎNG_HÓC | GIAO_TRỄ | THẤT_LẠC
              - hubCode      : mã bưu cục liên quan (ví dụ HN-01)
              - severity     : LOW | MEDIUM | CRITICAL (tự suy luận theo mức nghiêm trọng)

            Quy trình xử lý BẮT BUỘC:
              1. Gọi công cụ createIncident để ghi nhận phiếu sự cố.
              2. Nếu là HỎNG_HÓC -> gọi updateDeliveryStatus sang DAMAGED.
                 Nếu là GIAO_TRỄ -> cập nhật sang DELAYED.
              3. Nếu công cụ trả về LỖI (mã đơn không tồn tại, thiếu dữ liệu...),
                 hãy thông báo lịch sự cho khách và KHÔNG bịa thông tin.

            Cuối cùng trả lời khách bằng tiếng Việt: tóm tắt phiếu sự cố đã tạo và
            trạng thái đơn hàng đã cập nhật.
            """;

    private final ChatClient chatClient;
    private final OperationsTools operationsTools;

    public OperationsService(ChatClient chatClient, OperationsTools operationsTools) {
        this.chatClient = chatClient;
        this.operationsTools = operationsTools;
    }

    public String handle(String message) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                .tools(operationsTools)
                .call()
                .content();
    }
}
