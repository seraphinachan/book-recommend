package com.recommendReadingBooks.recommend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

// 프론트에서 받는 요청 DTO

@Getter
@Setter
public class RecommendRequest {
    private List<String> recentBooks; // 최근 읽은 책 (2~3권)
    private List<String> genres; // 선호 장르 (멀티셀렉트)
    private String keywords; // 관심 키워드 (자유 입력, 예: "성장, 힐링, 가족")
}
