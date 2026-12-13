package com.hrmsAssistant.config;

import io.netty.channel.ChannelOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

//@Configuration
//public class WebClientConfig {
//
//    // Resolves service ids such as "policy-rag-service" through Eureka.
//    // Note: this bean replaces Spring Boot's default WebClient.Builder for the whole application, so any
//    // other WebClient built from it would also try to resolve host names through Eureka. If you later add
//    // a client that calls an external API with WebClient, create that one with WebClient.create() instead.
//    @Bean
//    @LoadBalanced
//    public WebClient.Builder webClientBuilder() {
//        return WebClient.builder();
//    }
//
//    @Bean
//    public WebClient policyServiceWebClient(WebClient.Builder webClientBuilder,
//                                            @Value("${policy.service.api-key:}") String apiKey) {
//        HttpClient httpClient = reactor.netty.http.client.HttpClient.create()
//                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 3000)
//                .responseTimeout(Duration.ofSeconds(30));       // the policy service makes its own LLM call
//
//        // clone(): the shared builder must not keep this baseUrl and connector for other users
//        WebClient.Builder builder = webClientBuilder.clone()
//                .baseUrl("http://policy-rag-service")
//                .clientConnector(new ReactorClientHttpConnector(httpClient));
//
//        if (!apiKey.isBlank()) {
//            builder.defaultHeader("X-Internal-Key", apiKey);     // only if the policy service checks it
//        }
//        return builder.build();
//    }
//}

@Configuration
public class WebClientConfig {
    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder(){
        return WebClient.builder();
    }

    @Bean
    public WebClient policyServiceWebClient(WebClient.Builder webClientBuilder){
        return webClientBuilder
                .baseUrl("http://POLICY-RAG-SERVICE")
                .build();
    }
}