package com.recommendReadingBooks.recommend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**") // /api 하위 모든 엔드포인트 허용
                .allowedOrigins(
                        "http://localhost:3000", // /api 하위 모든 엔드포인트 허용
                        "http://localhost:5173" // Vite 개발 서버 (선택에 따라)
                )
                .allowedMethods("GET", "POST")
                .allowedHeaders("*");
    }
}
