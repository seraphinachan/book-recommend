package com.recommendReadingBooks.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.List;

// 프론트로 보내는 응답 DTO

@Getter
@AllArgsConstructor
public class RecommendResponse {
    private List<BookItem> books;
}
