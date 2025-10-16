package com.linktic.inventario.service;

import com.linktic.inventario.dto.ProductoInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class ProductoServiceClient {
    
    private final WebClient webClient;
    
    @Value("${productos.service.url:http://localhost:8081}")
    private String productosServiceUrl;
    
    @Value("${productos.service.api-key:api-key-123}")
    private String apiKey;
    
    @Autowired
    public ProductoServiceClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }
    
    public Mono<ProductoInfo> obtenerProducto(Long productoId) {
        return webClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("http")
                        .host("localhost")
                        .port(8081)
                        .path("/api/productos/{id}")
                        .build(productoId))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .retrieve()
                .bodyToMono(ProductoInfo.class)
                .timeout(java.time.Duration.ofSeconds(5))
                .onErrorResume(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode().value() == 404) {
                        return Mono.empty();
                    }
                    return Mono.error(ex);
                })
                .retry(2);
    }
}
