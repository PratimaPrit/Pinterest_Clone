package com.pinterest.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Fallback controller for circuit breaker fallback responses.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/users")
    public Mono<ResponseEntity<Map<String, Object>>> userServiceFallback() {
        return Mono.just(createFallbackResponse("User service is temporarily unavailable"));
    }

    @GetMapping("/content")
    public Mono<ResponseEntity<Map<String, Object>>> contentServiceFallback() {
        return Mono.just(createFallbackResponse("Content service is temporarily unavailable"));
    }

    @GetMapping("/search")
    public Mono<ResponseEntity<Map<String, Object>>> searchServiceFallback() {
        return Mono.just(createFallbackResponse("Search service is temporarily unavailable"));
    }

    @GetMapping("/business")
    public Mono<ResponseEntity<Map<String, Object>>> businessServiceFallback() {
        return Mono.just(createFallbackResponse("Business service is temporarily unavailable"));
    }

    private ResponseEntity<Map<String, Object>> createFallbackResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("fallback", true);
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}
