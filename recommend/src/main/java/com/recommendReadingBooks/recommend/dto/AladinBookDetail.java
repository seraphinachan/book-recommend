package com.recommendReadingBooks.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 알라딘 API에서 가져온 도서 상세 정보
@Getter
@AllArgsConstructor
public class AladinBookDetail {
    private String cover; // 표지 이미지 URL
    private int priceSales; // 판매가 (할인가)
    private int priceStandard; // 정가
    private String description; // 책 소개
    private String link; // 알라딘 상품 페이지 링크
}
