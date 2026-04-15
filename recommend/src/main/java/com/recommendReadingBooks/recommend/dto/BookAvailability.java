package com.recommendReadingBooks.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 특정 도서관의 도서 소장 및 대출 가능 여부
@Getter
@AllArgsConstructor
public class BookAvailability {
    private boolean hasBook; // 소장 여부
    private boolean loanAvailable; // 대출 가능 여부
    private String libName; // 도서관명 (사용자에게 보여줄 때 필요)
}
