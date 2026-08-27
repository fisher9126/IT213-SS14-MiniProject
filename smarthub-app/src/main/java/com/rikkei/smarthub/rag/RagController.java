package com.rikkei.smarthub.rag;

import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * Phân hệ 1 (RAG) - REST API tra cứu tri thức quy chế.
 *   GET  /api/v1/rag/ask?question=...
 *   POST /api/v1/rag/ingest?chunkSize=...
 */
@RestController
@RequestMapping("/api/v1/rag")
public class RagController {

    private final RagService ragService;
    private final DocumentIngestionService ingestionService;

    // Tài liệu quy chế mẫu đặt trong resources/docs (có thể thay bằng PDF thật).
    @org.springframework.beans.factory.annotation.Value("classpath:docs/quy-che-van-chuyen.md")
    private Resource defaultRegulationDoc;

    public RagController(RagService ragService, DocumentIngestionService ingestionService) {
        this.ragService = ragService;
        this.ingestionService = ingestionService;
    }

    @GetMapping("/ask")
    public AnswerResponse ask(@RequestParam String question) {
        return new AnswerResponse(question, ragService.ask(question));
    }

    /** Nạp tài liệu quy chế mặc định vào vector_store. */
    @PostMapping("/ingest")
    public IngestResponse ingest(@RequestParam(defaultValue = "500") int chunkSize) {
        int chunks = ingestionService.ingestText(defaultRegulationDoc, chunkSize);
        return new IngestResponse(chunks, chunkSize);
    }

    public record AnswerResponse(String question, String answer) {}
    public record IngestResponse(int chunksIngested, int chunkSize) {}
}
