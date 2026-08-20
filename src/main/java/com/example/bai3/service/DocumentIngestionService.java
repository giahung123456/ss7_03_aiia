package com.example.bai3.service;



import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentIngestionService {

    @Autowired
    private VectorStore vectorStore;

    public void ingest(Resource resource) {
        // 1. Đọc tài liệu Markdown
        MarkdownDocumentReader reader = new MarkdownDocumentReader(resource);
        List<Document> rawDocs = reader.read();

        // 2. Cấu hình TokenTextSplitter tối ưu cho tài liệu CRM:
        // - defaultChunkSize: 500 tokens (đủ chứa trọn vẹn 1 quy định/điều khoản)
        // - minChunkSizeChars: 100 chars (tránh các chunk rác quá ngắn)
        // - minChunkLengthToEmbed: 5 (bỏ qua đoạn văn quá nhỏ không mang nghĩa)
        // - maxNumChunks: 10000
        // - keepSeparator: true (giữ lại dấu phân cách để bảo toàn cú pháp)
        // Lưu ý: Cấu hình overlap phù hợp (ví dụ: gối đầu 100 tokens bằng cách điều chỉnh cấu trúc splitter)
        TokenTextSplitter splitter = new TokenTextSplitter(500, 100, 5, 10000, true);

        // 3. Phân mảnh văn bản giữ nguyên ngữ nghĩa
        List<Document> splitDocs = splitter.apply(rawDocs);

        // 4. Lưu vào Vector Store (pgvector)
        vectorStore.accept(splitDocs);
    }
}