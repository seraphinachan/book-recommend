package com.recommendReadingBooks.recommend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recommendReadingBooks.recommend.dto.LibraryBook;
import com.recommendReadingBooks.recommend.dto.LibraryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LibraryService {

    private final RestClient libraryRestClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${library.api.key}")
    private String apiKey;

    public LibraryResponse search(String title) {
        String rawResponse = libraryRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/NL/search/openApi/search.do")
                        .queryParam("key", apiKey)
                        .queryParam("kwd", title)
                        .queryParam("apiType", "json")
                        .queryParam("pageNum", "1")
                        .queryParam("pageSize", 5)
                        .build())
                .retrieve()
                .body(String.class);

        return parseResponse(rawResponse);
    }

    private LibraryResponse parseResponse(String rawResponse) {
        try {
            JsonNode root = objectMapper.readTree(rawResponse);

            int total = root.path("total").asInt(0);
            JsonNode results = root.path("result");

            List<LibraryBook> books = new ArrayList<>();
            if (results.isArray()) {
                for (JsonNode item : results) {
                    String bookTitle = item.path("titleInfo").asText()
                            .replaceAll("<[^>]*>", "");
                    String author = item.path("authorInfo").asText();
                    String publisher = item.path("pubInfo").asText();
                    String callNo = item.path("callNo").asText();
                    String pubYear = item.path("pubYearInfo").asText();
                    String detailLink = "https://www.nl.go.kr" + item.path("detailLink").asText();

                    books.add(new LibraryBook(bookTitle, author, publisher, callNo, pubYear, detailLink));
                }
            }

            return new LibraryResponse(total, books);

        } catch (Exception e) {
            throw new RuntimeException("도서관 API 응답 파싱 실패", e);
        }
    }
}
