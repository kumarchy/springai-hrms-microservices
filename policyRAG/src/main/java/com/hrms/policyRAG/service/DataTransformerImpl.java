package com.hrms.policyRAG.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class DataTransformerImpl implements DataTransformer{
    @Override
    public List<Document> transform(List<Document> documents){
        var splitter = TokenTextSplitter.builder().build();
        return splitter.transform(documents);

    }
}
