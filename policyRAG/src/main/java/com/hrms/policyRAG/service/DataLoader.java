package com.hrms.policyRAG.service;

import org.springframework.ai.document.Document;

import java.util.List;

public interface DataLoader {
    List<Document> loadDocumentsFromPdf();
}
