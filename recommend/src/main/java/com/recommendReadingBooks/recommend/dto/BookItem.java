package com.recommendReadingBooks.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 추천 도서 1권을 나타내는 DTO

@Getter
@AllArgsConstructor
public class BookItem {
    private String title; // 책 제목
    private String author; // 저자
    private String reason; // 추천 이유
    private String aladinUrl; // 알라딘 검색 링크
    // [RAG] loanItemSrch에서 조회한 실존 ISBN을 저장
    // 소장 여부 확인 시 title 재검색 없이 직접 사용
    private String isbn13;
}
