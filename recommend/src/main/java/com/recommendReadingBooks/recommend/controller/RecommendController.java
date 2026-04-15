package com.recommendReadingBooks.recommend.controller;

import com.recommendReadingBooks.recommend.dto.RecommendRequest;
import com.recommendReadingBooks.recommend.dto.RecommendResponse;
import com.recommendReadingBooks.recommend.service.DataLibraryService;
import com.recommendReadingBooks.recommend.service.GroqService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RecommendController {

    private final GroqService groqService;
    private final DataLibraryService dataLibraryService;

    @PostMapping("/recommend")
    public ResponseEntity<RecommendResponse> recommend(@RequestBody RecommendRequest request) {
        // 1단계: 장르 기반으로 실존 인기 도서 30권 조회
        // 실패해도 빈 목록으로 폴백 ➡️ LLM 단독 모드
        List<Map<String, String>> candidateBooks = dataLibraryService.getPopularBooks(request.getGenres());

        // 2단계 : 후보 목록 + 사용자 정보를 LLM에 전달해 최적 도서 선별
        RecommendResponse response = groqService.recommend(request, candidateBooks);
        return ResponseEntity.ok(response);
    }
}
