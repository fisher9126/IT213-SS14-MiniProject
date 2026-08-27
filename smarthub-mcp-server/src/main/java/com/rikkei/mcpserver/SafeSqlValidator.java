package com.rikkei.mcpserver;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Safe SQL Validator (RQ-03).
 *
 * Bộ kiểm duyệt câu lệnh SQL do AI sinh ra trước khi thực thi:
 *   - CHỈ cho phép câu lệnh SELECT.
 *   - Từ chối mọi lệnh phá hoại/ghi dữ liệu: DROP, DELETE, UPDATE, INSERT, ALTER, TRUNCATE...
 *   - Chặn multi-statement (dấu ';' ở giữa) để ngăn SQL Injection dạng stacked queries.
 *   - Tự động ép LIMIT 100 nếu truy vấn chưa có LIMIT.
 */
@Component
public class SafeSqlValidator {

    private static final List<String> FORBIDDEN = List.of(
            "DROP", "DELETE", "UPDATE", "INSERT", "ALTER", "TRUNCATE",
            "CREATE", "GRANT", "REVOKE", "MERGE", "CALL", "EXEC", "COPY");

    private static final int MAX_ROWS = 100;

    /**
     * Kiểm duyệt và chuẩn hóa câu lệnh. Ném IllegalArgumentException nếu không an toàn.
     */
    public String sanitize(String rawSql) {
        if (rawSql == null || rawSql.isBlank()) {
            throw new IllegalArgumentException("Câu lệnh SQL rỗng.");
        }
        String sql = rawSql.trim();
        if (sql.endsWith(";")) {
            sql = sql.substring(0, sql.length() - 1).trim();
        }

        // Chặn stacked queries.
        if (sql.contains(";")) {
            throw new IllegalArgumentException("Không cho phép nhiều câu lệnh trong một truy vấn.");
        }

        String upper = sql.toUpperCase(Locale.ROOT);
        if (!upper.startsWith("SELECT") && !upper.startsWith("WITH")) {
            throw new IllegalArgumentException("Chỉ cho phép câu lệnh SELECT.");
        }
        for (String kw : FORBIDDEN) {
            // so khớp theo ranh giới từ để tránh chặn nhầm tên cột chứa chuỗi con
            if (upper.matches(".*\\b" + kw + "\\b.*")) {
                throw new IllegalArgumentException("Phát hiện từ khóa nguy hiểm bị cấm: " + kw);
            }
        }

        // Ép LIMIT để tránh trả về quá nhiều dòng.
        if (!upper.contains("LIMIT")) {
            sql = sql + " LIMIT " + MAX_ROWS;
        }
        return sql;
    }
}
