package com.recommendReadingBooks.recommend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.recommendReadingBooks.recommend.dto.LibraryResponse;
import com.recommendReadingBooks.recommend.service.LibraryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;

    @GetMapping("/library")
    public ResponseEntity<LibraryResponse> search(@RequestParam String title) {
        LibraryResponse response = libraryService.search(title);
        return ResponseEntity.ok(response);
    }
}
