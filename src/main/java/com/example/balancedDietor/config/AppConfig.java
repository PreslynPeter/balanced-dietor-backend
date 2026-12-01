package com.example.balancedDietor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AppConfig {

    @Bean
    public RestClient aiWorkerRestClient(
            RestClient.Builder builder,
            @Value("${python.service.url}") String pythonServiceUrl) {
        return builder
                .baseUrl(pythonServiceUrl)
                .build();
    }
}