package com.recommendReadingBooks.recommend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class DataLibraryConfig {

    @Value("${datalibrary.api.key}")
    private String baseUrl;

    // data4library.kr 전용 RestClient 빈
    // API 키는 쿼리 파라미터로 전달하므로 헤더 설정 없음
    @Bean
    public RestClient dataLibraryRestClient() {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}
