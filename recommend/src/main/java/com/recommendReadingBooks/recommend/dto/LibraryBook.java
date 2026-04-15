package com.recommendReadingBooks.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LibraryBook {
    private String title; // 표제
    private String author; // 저작자
    private String publisher; // 발행자
    private String callNo; // 청구기호
    private String pubYear; // 출판 연도
    private String detailLink; // 상세 정보 링크
}
