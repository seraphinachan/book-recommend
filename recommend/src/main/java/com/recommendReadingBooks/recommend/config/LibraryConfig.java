package com.recommendReadingBooks.recommend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class LibraryConfig {

    @Bean
    public RestClient libraryRestClient() {
        return RestClient.builder()
                .baseUrl("https://www.nl.go.kr")
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
