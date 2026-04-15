package com.recommendReadingBooks.recommend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import com.recommendReadingBooks.recommend.dto.AladinBookDetail;
import com.recommendReadingBooks.recommend.service.AladinService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/aladin")
@RequiredArgsConstructor
public class AladinController {

    private final AladinService aladinService;

    // ─────────────────────────────────────────────
    // GET /api/aladin/book?isbn13=9791234567890
    // isbn13으로 알라딘 도서 상세 정보 반환
    // ─────────────────────────────────────────────
    @GetMapping("/book")
    public ResponseEntity<AladinBookDetail> getBookDetail(
            @RequestParam String isbn13) {

        AladinBookDetail detail = aladinService.getBookDetail(isbn13);

        // 조회 실패 또는 없는 책이면 204 No Content
        if (detail == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(detail);
    }
}
