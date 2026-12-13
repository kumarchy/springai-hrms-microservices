package com.hrms.policyRAG.controller;

import com.hrms.policyRAG.service.DataLoader;
import com.hrms.policyRAG.service.DataTransformer;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {
    private final DataLoader dataLoader;
    private final DataTransformer dataTransformer;
    private final VectorStore vectorStore;


    @Value("${admin.key}")
    private String adminKey;

    @PostMapping("/load-data")
    public ResponseEntity<String> loadData(@RequestHeader("Admin-Key") String key){
        if (!adminKey.equals(key)){
            return ResponseEntity.status(403).body("Forbidden! Enter the correct admin key.");
        }

        try {
            List<Document> documents = dataLoader.loadDocumentsFromPdf();
            var transformed = dataTransformer.transform(documents);
            vectorStore.add(transformed);

            return ResponseEntity.ok("Loaded " + transformed.size() + " documents into vector store");
        }catch (Exception e){
            return ResponseEntity.status(500).body("Failed to load data: " + e.getMessage());
        }
    }
}
