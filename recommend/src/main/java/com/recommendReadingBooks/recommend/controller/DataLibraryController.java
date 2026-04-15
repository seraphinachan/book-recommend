package com.recommendReadingBooks.recommend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.recommendReadingBooks.recommend.dto.BookAvailability;
import com.recommendReadingBooks.recommend.dto.LibraryInfo;
import com.recommendReadingBooks.recommend.service.DataLibraryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DataLibraryController {

    private final DataLibraryService dataLibraryService;

    // GET /api/libraries?region=11&dtlRegion=11140
    // 시/도 코드, 구/군 코드로 도서관 목록 반환 (dtlRegion 미입력 시 시/도 전체)
    @GetMapping("/libraries")
    public List<LibraryInfo> getLibraries(
            @RequestParam String region,
            @RequestParam(required = false) String dtlRegion) {
        return dataLibraryService.getLibraries(region, dtlRegion);
    }

    // GET /api/library/available?libCode=111001&title=채식주의자&libName=강남도서관
    // 특정 도서관에서 해당 책의 소장/대출 가능 여부 반환
    @GetMapping("/library/available")
    public BookAvailability checkAvailability(
            @RequestParam String libCode,
            @RequestParam String title,
            @RequestParam String libName,
            @RequestParam(required = false) String isbn13) { // isbn13은 선택값
        return dataLibraryService.checkAvailability(libCode, title, libName, isbn13);
    }

    // GET /api/books/search?title=채식
    // 책 제목 자동완성 검색 (타이핑 중 호출)
    @GetMapping("/books/search")
    public List<Map<String, String>> searchBooks(@RequestParam String title) {
        return dataLibraryService.searchBookTitles(title);
    }
}
