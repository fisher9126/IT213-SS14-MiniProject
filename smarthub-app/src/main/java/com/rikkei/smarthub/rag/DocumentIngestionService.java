package com.rikkei.smarthub.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Phân hệ 1 (RAG) - Pipeline nạp tài liệu quy chế vào vector_store.
 *
 * Quy trình: Đọc tài liệu (PDF) -> Chunking (TokenTextSplitter)
 *            -> Embedding -> Lưu vào Pgvector.
 *
 * RQ-01: Chunk size & overlap được cấu hình tại đây để thử nghiệm
 * ảnh hưởng tới độ chính xác truy hồi ngữ cảnh.
 */
@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * Nạp một tài liệu PDF quy chế vào kho vector.
     *
     * @param pdf        tài liệu PDF cần nạp
     * @param chunkSize  kích thước tối đa mỗi chunk (ký tự token) - RQ-01
     * @return số lượng chunk đã ghi vào vector_store
     */
    public int ingestPdf(Resource pdf, int chunkSize) {
        PagePdfDocumentReader reader = new PagePdfDocumentReader(pdf,
                PdfDocumentReaderConfig.builder()
                        .withPagesPerDocument(1)
                        .build());
        List<Document> pages = reader.read();

        // TokenTextSplitter: defaultChunkSize, minChunkSizeChars, minChunkLengthToEmbed,
        //                    maxNumChunks, keepSeparator
        TokenTextSplitter splitter = new TokenTextSplitter(
                chunkSize, 350, 5, 10000, true);
        List<Document> chunks = splitter.apply(pages);

        vectorStore.add(chunks);
        return chunks.size();
    }

    /**
     * Nạp một tài liệu văn bản/Markdown quy chế vào kho vector.
     *
     * @param textDoc   tài liệu văn bản (.md/.txt) cần nạp
     * @param chunkSize kích thước tối đa mỗi chunk - RQ-01
     * @return số lượng chunk đã ghi vào vector_store
     */
    public int ingestText(Resource textDoc, int chunkSize) {
        TextReader reader = new TextReader(textDoc);
        reader.getCustomMetadata().put("source", textDoc.getFilename());
        List<Document> docs = reader.read();

        TokenTextSplitter splitter = new TokenTextSplitter(
                chunkSize, 350, 5, 10000, true);
        List<Document> chunks = splitter.apply(docs);

        vectorStore.add(chunks);
        return chunks.size();
    }
}
