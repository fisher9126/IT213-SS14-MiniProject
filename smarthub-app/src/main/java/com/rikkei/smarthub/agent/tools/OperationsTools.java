package com.rikkei.smarthub.agent.tools;

import com.rikkei.smarthub.agent.model.*;
import com.rikkei.smarthub.agent.repository.DeliveryRepository;
import com.rikkei.smarthub.agent.repository.IncidentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Phân hệ 2 (Agent) - Các công cụ Java (Function Calling) để AI tự động
 * ghi nhận sự cố và cập nhật trạng thái đơn hàng.
 *
 * RQ-02 + Tiêu chuẩn phòng vệ (Zero Crash Policy): mọi công cụ đều bắt
 * ngoại lệ và trả về THÔNG ĐIỆP CÓ CẤU TRÚC để Agent hiểu và phản hồi
 * người dùng thay vì làm sập ứng dụng.
 */
@Component
public class OperationsTools {

    private static final Logger log = LoggerFactory.getLogger(OperationsTools.class);

    private static final Set<String> VALID_INCIDENT_TYPES =
            Set.of("HỎNG_HÓC", "GIAO_TRỄ", "THẤT_LẠC");

    private final DeliveryRepository deliveryRepository;
    private final IncidentRepository incidentRepository;

    public OperationsTools(DeliveryRepository deliveryRepository,
                           IncidentRepository incidentRepository) {
        this.deliveryRepository = deliveryRepository;
        this.incidentRepository = incidentRepository;
    }

    @Tool(description = """
            Tạo mới một phiếu sự cố (incident) trong hệ thống khi khách hàng phản ánh
            đơn hàng gặp vấn đề. Trả về kết quả thực thi dạng văn bản.""")
    @Transactional
    public String createIncident(
            @ToolParam(description = "Mã vận đơn, ví dụ RK-2026-001") String trackingCode,
            @ToolParam(description = "Loại sự cố: HỎNG_HÓC, GIAO_TRỄ hoặc THẤT_LẠC") String incidentType,
            @ToolParam(description = "Mã bưu cục xử lý, ví dụ HN-01") String hubCode,
            @ToolParam(description = "Mức độ nghiêm trọng: LOW, MEDIUM hoặc CRITICAL") String severity,
            @ToolParam(description = "Mô tả chi tiết sự cố") String description) {
        try {
            if (deliveryRepository.findByTrackingCode(trackingCode).isEmpty()) {
                return "LỖI: Không tìm thấy đơn hàng có mã '" + trackingCode
                        + "'. Vui lòng kiểm tra lại mã vận đơn.";
            }
            String normalizedType = incidentType == null ? "" : incidentType.trim().toUpperCase();
            if (!VALID_INCIDENT_TYPES.contains(normalizedType)) {
                return "LỖI: Loại sự cố '" + incidentType
                        + "' không hợp lệ. Chỉ chấp nhận: HỎNG_HÓC, GIAO_TRỄ, THẤT_LẠC.";
            }
            Severity sev;
            try {
                sev = Severity.valueOf(severity == null ? "" : severity.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                return "LỖI: Mức độ nghiêm trọng '" + severity
                        + "' không hợp lệ. Chỉ chấp nhận: LOW, MEDIUM, CRITICAL.";
            }

            Incident incident = new Incident();
            incident.setTrackingCode(trackingCode);
            incident.setIncidentType(normalizedType);
            incident.setHubCode(hubCode);
            incident.setSeverity(sev);
            incident.setDescription(description);
            incident.setStatus(IncidentStatus.OPEN);
            Incident saved = incidentRepository.save(incident);

            log.info("Đã tạo phiếu sự cố #{} cho đơn {}", saved.getId(), trackingCode);
            return "THÀNH CÔNG: Đã tạo phiếu sự cố #" + saved.getId()
                    + " (loại " + normalizedType + ", mức " + sev + ") cho đơn " + trackingCode
                    + ", trạng thái OPEN.";
        } catch (Exception e) {
            log.error("Lỗi khi tạo phiếu sự cố cho {}", trackingCode, e);
            return "LỖI HỆ THỐNG: Không thể tạo phiếu sự cố lúc này. Vui lòng thử lại sau.";
        }
    }

    @Tool(description = """
            Cập nhật trạng thái giao hàng của một đơn hàng trong bảng deliveries.
            Dùng sau khi ghi nhận sự cố để phản ánh tình trạng thực tế của đơn.""")
    @Transactional
    public String updateDeliveryStatus(
            @ToolParam(description = "Mã vận đơn cần cập nhật") String trackingCode,
            @ToolParam(description = "Trạng thái mới: IN_TRANSIT, DELIVERED, DELAYED hoặc DAMAGED")
            String newStatus) {
        try {
            var deliveryOpt = deliveryRepository.findByTrackingCode(trackingCode);
            if (deliveryOpt.isEmpty()) {
                return "LỖI: Không tìm thấy đơn hàng '" + trackingCode + "' để cập nhật.";
            }
            DeliveryStatus status;
            try {
                status = DeliveryStatus.valueOf(newStatus == null ? "" : newStatus.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                return "LỖI: Trạng thái '" + newStatus
                        + "' không hợp lệ. Chỉ chấp nhận: IN_TRANSIT, DELIVERED, DELAYED, DAMAGED.";
            }

            Delivery delivery = deliveryOpt.get();
            delivery.setStatus(status);
            deliveryRepository.save(delivery);

            log.info("Đã cập nhật đơn {} sang {}", trackingCode, status);
            return "THÀNH CÔNG: Đơn " + trackingCode + " đã được cập nhật sang trạng thái " + status + ".";
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật trạng thái đơn {}", trackingCode, e);
            return "LỖI HỆ THỐNG: Không thể cập nhật trạng thái đơn lúc này. Vui lòng thử lại sau.";
        }
    }
}
