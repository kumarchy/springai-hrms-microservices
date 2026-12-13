package com.hrms.policyRAG.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DataLoaderImpl implements DataLoader{
    @Value("classpath:Sunrise_Care_Hospital_Patient_Policy_Handbook.pdf")
    private Resource pdfResource;

    @Override
    public List<Document> loadDocumentsFromPdf (){
        PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                .withPageTopMargin(0)
                .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                        .withNumberOfTopTextLinesToDelete(0)
                        .build())
                .withPagesPerDocument(0)
                .build();

        List<Document> allDocuments = new ArrayList<>();
        allDocuments.addAll(new PagePdfDocumentReader(pdfResource, config).read());

        return allDocuments;
    }
}
