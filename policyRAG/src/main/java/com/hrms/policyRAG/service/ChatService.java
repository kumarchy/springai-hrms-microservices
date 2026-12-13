package com.hrms.policyRAG.service;

import reactor.core.publisher.Flux;

public interface ChatService {
    Flux<String> getChatResponse(String userQuery, String conversatioId);
}
