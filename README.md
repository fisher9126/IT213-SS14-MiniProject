# SmartHub — AI-Powered Smart Logistics Operations Center

Đồ án môn **AI Integrated in Action (AI_PTIT_K24)** — hiện thực hóa bản đặc tả `SRS-AI-SMARTHUB-V1.0`.
Backend Java Spring Boot + Spring AI cho doanh nghiệp logistics RikkeiExpress, gồm 4 phân hệ:

| Phân hệ | Nội dung | Endpoint |
| --- | --- | --- |
| 1. RAG | Tra cứu quy chế vận chuyển, trích dẫn nguồn, chống ảo tưởng | `GET /api/v1/rag/ask`, `POST /api/v1/rag/ingest` |
| 2. Agent | Bóc tách sự cố từ ngôn ngữ tự nhiên, tự động cập nhật CSDL | `POST /api/v1/operations/chat` |
| 3. MCP | Đối soát dữ liệu qua MCP Server (Stdio) + Safe SQL | `POST /api/v1/analytics/ask` |
| 4. LLMOps | Giám sát Trace/Token/Latency qua Langfuse (OTLP) | (tự động) |

## Cấu trúc dự án

```
smarthub/
├── pom.xml                        # Parent (aggregator + BOM)
├── smarthub-app/                  # Backend chính: RAG + Agent + MCP Client + LLMOps
│   └── src/main/java/com/rikkei/smarthub/
│       ├── config/                # ChatClientConfig
│       ├── rag/                   # DocumentIngestionService, RagService, RagController
│       ├── agent/                 # model, repository, tools, OperationsService/Controller
│       └── analytics/             # AnalyticsService/Controller (dùng MCP tools)
└── smarthub-mcp-server/           # MCP Server độc lập chạy qua Stdio
    └── src/main/java/com/rikkei/mcpserver/
        ├── McpServerApplication, SafeSqlValidator, LogisticsAnalyticsTools
```

## Yêu cầu môi trường
- JDK 21, Maven 3.9+
- PostgreSQL 16 + extension `pgvector` (database tên `smarthub`)
- OpenAI API Key (chat `gpt-4o-mini`, embedding `text-embedding-3-small`)
- (Tùy chọn) Tài khoản Langfuse Cloud để nhận trace

### Khởi tạo PostgreSQL + pgvector nhanh bằng Docker
```bash
docker run -d --name smarthub-pg -p 5432:5432 \
  -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=smarthub \
  pgvector/pgvector:pg16
```

## Biến môi trường
```bash
export OPENAI_API_KEY=sk-xxxx
export DB_USERNAME=postgres
export DB_PASSWORD=postgres

# LLMOps (tùy chọn) — Langfuse nhận OTLP:
export LANGFUSE_OTLP_ENDPOINT=https://cloud.langfuse.com/api/public/otel/v1/traces
# Header = "Basic " + base64("<public_key>:<secret_key>")
export LANGFUSE_AUTH_HEADER="Basic cGstbGYtxxxx..."
```

## Build & Run
```bash
# 1. Build cả 2 module
mvn -f smarthub clean package

# 2. MCP Server KHÔNG cần chạy tay — smarthub-app tự spawn nó qua Stdio.
#    Chỉ cần đảm bảo file jar đã tồn tại:
#    smarthub-mcp-server/target/smarthub-mcp-server-1.0.0.jar

# 3. Chạy backend chính
mvn -f smarthub/smarthub-app spring-boot:run
```

## Thử nghiệm nhanh (cURL)
```bash
# Phân hệ 1 — nạp tài liệu quy chế rồi hỏi (thử chunkSize để nghiên cứu RQ-01)
curl -X POST "http://localhost:8080/api/v1/rag/ingest?chunkSize=500"
curl "http://localhost:8080/api/v1/rag/ask?question=Mức%20bồi%20thường%20hàng%20hư%20hỏng%20là%20bao%20nhiêu"

# Phân hệ 2 — Agent xử lý sự cố (bóc tách 4 thực thể + cập nhật CSDL)
curl -X POST http://localhost:8080/api/v1/operations/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Đơn RK-2026-001 gửi tuần trước bị ướt sũng hỏng đồ ở kho Hà Nội, đề nghị kiểm tra"}'

# Phân hệ 3 — phân tích dữ liệu qua MCP
curl -X POST http://localhost:8080/api/v1/analytics/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"Tổng hợp số đơn giao trễ của bưu cục HN-01"}'
```

## Ghi chú kỹ thuật theo SRS
- **RQ-01 (RAG):** `chunkSize` truyền qua tham số API; `similarityThreshold=0.65`, `topK=4` trong `RagService`. Đổi các giá trị này để đo ảnh hưởng đến độ chính xác.
- **RQ-02 (Agent / Zero Crash):** Mọi `@Tool` trong `OperationsTools` bọc try-catch, trả về thông điệp lỗi có cấu trúc thay vì ném ngoại lệ.
- **RQ-03 (MCP / Safe SQL):** `SafeSqlValidator` chỉ cho phép `SELECT`, chặn `DROP/DELETE/UPDATE/INSERT/ALTER...`, chặn stacked queries, tự ép `LIMIT 100`. `logback-spring.xml` đẩy log sang STDERR + tắt banner để tránh Stdio Pollution.
- **RQ-04 (LLMOps):** Trace xuất qua OTLP sang Langfuse (`management.otlp.tracing`). Chống vòng lặp vô hạn: đặt `max-iterations <= 6`. Trong Spring AI, giới hạn số vòng gọi tool được quản lý ở tầng `ToolCallingManager`; nếu cần cứng hóa, cấu hình một `ToolCallingManager` tùy biến hoặc kiểm đếm số lần tool được gọi trong một phiên (khuyến nghị bổ sung khi lên production).

## Tài liệu quy chế mẫu
`smarthub-app/src/main/resources/docs/quy-che-van-chuyen.md` — thay bằng PDF thật khi cần
(đã có sẵn `DocumentIngestionService.ingestPdf(...)` dùng `PagePdfDocumentReader`).
