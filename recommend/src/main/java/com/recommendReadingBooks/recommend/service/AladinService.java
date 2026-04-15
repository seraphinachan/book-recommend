package com.recommendReadingBooks.recommend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.recommendReadingBooks.recommend.dto.AladinBookDetail;

@Service
public class AladinService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // application.yaml의 aladin.api.key 값 주입
    @Value("${aladin.api.key}")
    private String apiKey;

    // ─────────────────────────────────────────────
    // ISBN13으로 알라딘 도서 상세 정보 조회
    // TTB ItemLookUp API 사용
    // ─────────────────────────────────────────────
    public AladinBookDetail getBookDetail(String isbn13) {
        try {
            // .encode().build().toUri ➡️ 한글 제목 이중 인코딩 방지
            java.net.URI uri = UriComponentsBuilder
                    .fromUriString("http://www.aladin.co.kr/ttb/api/ItemLookUp.aspx")
                    .queryParam("ttbkey", apiKey)
                    .queryParam("itemId", isbn13)
                    .queryParam("itemIdType", "ISBN13")
                    .queryParam("output", "js") // JSON 형식
                    .queryParam("Version", "20131101")
                    .queryParam("Cover", "Big") // 큰 표지 이미지
                    .encode()
                    .build()
                    .toUri();

            String response = RestClient.create().get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);

            return parseBookDetail(response);
        } catch (Exception e) {
            // 조회 실패 시 null 반환 ➡️ 프론트에서 표지 없이 표시
            return null;
        }
    }

    // ─────────────────────────────────────────────
    // 알라딘 API 응답 파싱
    // 응답 구조: item[0] 에 도서 정보 포함
    // ─────────────────────────────────────────────
    private AladinBookDetail parseBookDetail(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        JsonNode item = root.path("item");

        // 검색 결과 없으면 null 반환
        if (!item.isArray() || item.size() == 0) {
            return null;
        }

        JsonNode book = item.get(0);
        return new AladinBookDetail(
                book.path("cover").asText(),
                book.path("priceSales").asInt(),
                book.path("priceStandard").asInt(),
                book.path("description").asText(),
                book.path("link").asText());
    }
}
