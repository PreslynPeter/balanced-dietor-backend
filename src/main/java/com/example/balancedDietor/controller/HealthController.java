package com.example.balancedDietor.controller;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@RestController
public class HealthController {

    private final RestClient aiWorker;

    public HealthController(RestClient aiWorkerRestClient) {
        this.aiWorker = aiWorkerRestClient;
    }

    @GetMapping("/api/public/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "ok",
            "ai", aiWorkerAwake() ? "up" : "waking"
        );
    }

    // Pokes the Python service. Any HTTP answer (even 404) means it's awake.
    // If it doesn't answer within 3s we report "waking"; the request keeps
    // running in the background, which is what actually wakes the service.
    private boolean aiWorkerAwake() {
        try {
            CompletableFuture.runAsync(() -> {
                try {
                    aiWorker.get().uri("/").retrieve().toBodilessEntity();
                } catch (RestClientResponseException ignored) {
                    // got an HTTP response, so the worker is up
                }
            }).get(3, TimeUnit.SECONDS);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}