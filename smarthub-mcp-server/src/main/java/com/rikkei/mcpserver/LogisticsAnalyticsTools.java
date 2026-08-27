package com.rikkei.mcpserver;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Các công cụ MCP truy vấn dữ liệu logistics và xuất báo cáo Markdown (RQ-03).
 * Mọi truy vấn tự do đều đi qua SafeSqlValidator để đảm bảo an toàn CSDL.
 */
@Component
public class LogisticsAnalyticsTools {

    private final JdbcTemplate jdbcTemplate;
    private final SafeSqlValidator sqlValidator;

    public LogisticsAnalyticsTools(JdbcTemplate jdbcTemplate, SafeSqlValidator sqlValidator) {
        this.jdbcTemplate = jdbcTemplate;
        this.sqlValidator = sqlValidator;
    }

    @Tool(description = "Đếm số đơn hàng theo trạng thái của một bưu cục cụ thể. "
            + "Trả về số lượng đơn ở mỗi trạng thái.")
    public String countDeliveriesByHub(
            @ToolParam(description = "Mã bưu cục, ví dụ HN-01") String hubCode) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT status, COUNT(*) AS total FROM deliveries WHERE hub_code = ? GROUP BY status",
                hubCode);
        if (rows.isEmpty()) {
            return "Không có đơn hàng nào cho bưu cục " + hubCode + ".";
        }
        return toMarkdownTable(rows);
    }

    @Tool(description = "Liệt kê các đơn hàng đang bị giao trễ (status = DELAYED), "
            + "có thể lọc theo bưu cục.")
    public String listDelayedDeliveries(
            @ToolParam(description = "Mã bưu cục cần lọc; để trống nếu lấy tất cả", required = false)
            String hubCode) {
        List<Map<String, Object>> rows;
        if (hubCode == null || hubCode.isBlank()) {
            rows = jdbcTemplate.queryForList(
                    "SELECT tracking_code, customer_name, hub_code, cod_amount "
                            + "FROM deliveries WHERE status = 'DELAYED' LIMIT 100");
        } else {
            rows = jdbcTemplate.queryForList(
                    "SELECT tracking_code, customer_name, hub_code, cod_amount "
                            + "FROM deliveries WHERE status = 'DELAYED' AND hub_code = ? LIMIT 100",
                    hubCode);
        }
        return rows.isEmpty() ? "Không có đơn giao trễ nào." : toMarkdownTable(rows);
    }

    @Tool(description = "Thống kê số phiếu sự cố theo loại (incident_type) và mức độ nghiêm trọng.")
    public String incidentSummary() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT incident_type, severity, COUNT(*) AS total "
                        + "FROM incidents GROUP BY incident_type, severity ORDER BY total DESC");
        return rows.isEmpty() ? "Chưa có phiếu sự cố nào được ghi nhận." : toMarkdownTable(rows);
    }

    @Tool(description = "Thực thi một câu lệnh SELECT tùy ý (chỉ đọc) trên CSDL logistics "
            + "và trả về kết quả dạng bảng Markdown. Câu lệnh sẽ được kiểm duyệt an toàn trước khi chạy.")
    public String runReadOnlyQuery(
            @ToolParam(description = "Câu lệnh SQL SELECT hợp lệ trên các bảng deliveries, incidents")
            String sql) {
        try {
            String safeSql = sqlValidator.sanitize(sql);
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(safeSql);
            return rows.isEmpty() ? "Truy vấn không trả về dòng nào." : toMarkdownTable(rows);
        } catch (IllegalArgumentException e) {
            return "TỪ CHỐI THỰC THI: " + e.getMessage();
        } catch (Exception e) {
            return "LỖI TRUY VẤN: " + e.getMessage();
        }
    }

    /** Chuyển danh sách bản ghi thành bảng Markdown. */
    private String toMarkdownTable(List<Map<String, Object>> rows) {
        var columns = rows.get(0).keySet();
        StringBuilder sb = new StringBuilder();
        sb.append("| ").append(String.join(" | ", columns)).append(" |\n");
        sb.append("| ").append("--- | ".repeat(columns.size())).append("\n");
        for (Map<String, Object> row : rows) {
            sb.append("| ");
            for (String col : columns) {
                Object v = row.get(col);
                sb.append(v == null ? "" : v).append(" | ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
