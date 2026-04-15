package com.recommendReadingBooks.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 도서관 한 곳의 기본 정보
@Getter
@AllArgsConstructor
public class LibraryInfo {
    private String libCode; // 도서관 고유 코드 (bookExist 호출 시 사용)
    private String libName; // 도서관명
    private String address; // 주소
    private String tel; // 전화번호
    private String closed; // 휴관일
    private String operatingTime; // 운영시간
    private String homepage; // 홈페이지
}
