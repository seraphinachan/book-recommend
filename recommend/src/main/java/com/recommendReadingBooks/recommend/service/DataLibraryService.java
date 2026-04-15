package com.recommendReadingBooks.recommend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recommendReadingBooks.recommend.dto.BookAvailability;
import com.recommendReadingBooks.recommend.dto.LibraryInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DataLibraryService {

    // DataLibraryConfig에서 등록한 RestClient 빈 주입
    private final RestClient dataLibraryRestClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // application.yaml의 datalibrary.api.url 값 주입
    @Value("${datalibrary.api.url}")
    private String apiBaseUrl;

    // application.yaml의 datalibrary.api.key 값 주입
    @Value("${datalibrary.api.key}")
    private String apiKey;

    // ─────────────────────────────────────────────
    // 1. 지역별 도서관 목록 조회 (libSrch API)
    // sido: 지역 코드 (예: 11=서울, 31=경기)
    // ─────────────────────────────────────────────
    public List<LibraryInfo> getLibraries(String region, String dtlRegion) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(apiBaseUrl + "/libSrch")
                .queryParam("authKey", apiKey)
                .queryParam("region", region)
                .queryParam("format", "json")
                .queryParam("pageSize", "200");

        // 구/군 코드가 있으면 추가 필터링
        if (dtlRegion != null && !dtlRegion.isBlank()) {
            builder.queryParam("dtl_region", dtlRegion);
        }

        String url = builder.toUriString();

        String response = dataLibraryRestClient.get()
                .uri(url)
                .retrieve()
                .body(String.class);

        return parseLibraries(response);
    }

    // ─────────────────────────────────────────────
    // 2. 도서 소장 여부 확인 (2단계 과정)
    // 1단계: 책 제목으로 ISBN 검색
    // 2단계: ISBN + 도서관 코드로 소장 여부 확인
    // ─────────────────────────────────────────────
    public BookAvailability checkAvailability(String libCode, String title, String libName, String isbn13) {

        // [RAG - Retrieval 재사용]
        // 추천 단계에서 이미 조회한 ISBN을 그대로 사용 → 이중 검색 방지
        String isbnToUse = (isbn13 != null && !isbn13.isBlank())
                ? isbn13
                : searchIsbn(title); // ISBN 없을 때만 title로 재검색

        if (isbnToUse == null || isbnToUse.isBlank()) {
            return new BookAvailability(false, false, libName);
        }
        return checkBookExist(libCode, isbnToUse, libName);
    }

    // ─────────────────────────────────────────────
    // 책 제목으로 ISBN 검색 (srchBooks API)
    // ─────────────────────────────────────────────
    private String searchIsbn(String title) {
        try {
            java.net.URI uri = UriComponentsBuilder
                    .fromUriString(apiBaseUrl + "/srchBooks")
                    .queryParam("authKey", apiKey)
                    .queryParam("title", title)
                    .queryParam("format", "json")
                    .queryParam("pageSize", "1")
                    .encode()
                    .build()
                    .toUri();

            String response = dataLibraryRestClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            JsonNode docs = root.path("response").path("docs");

            if (docs.isArray() && docs.size() > 0) {
                return docs.get(0).path("doc").path("isbn13").asText();
            }
        } catch (Exception e) {
            // ISBN 검색 실패 시 null 반환 → 상위에서 미소장 처리
        }
        return null;
    }

    // ─────────────────────────────────────────────
    // 도서관 소장 여부 확인 (bookExist API)
    // ─────────────────────────────────────────────
    private BookAvailability checkBookExist(String libCode, String isbn, String libName) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(apiBaseUrl + "/bookExist")
                    .queryParam("authKey", apiKey)
                    .queryParam("libCode", libCode)
                    .queryParam("isbn13", isbn)
                    .queryParam("format", "json")
                    .toUriString();

            String response = dataLibraryRestClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            JsonNode result = objectMapper.readTree(response)
                    .path("response").path("result");

            // API 응답: "Y" / "N" 문자열을 boolean으로 변환
            // 필드명: loanAvailable (loanAvail 아님 주의)
            boolean hasBook = "Y".equals(result.path("hasBook").asText());
            boolean loanAvail = "Y".equals(result.path("loanAvailable").asText());

            return new BookAvailability(hasBook, loanAvail, libName);

        } catch (Exception e) {
            return new BookAvailability(false, false, libName);
        }
    }

    // ─────────────────────────────────────────────
    // libSrch API 응답 파싱
    // 응답 구조: response.libs[].lib
    // ─────────────────────────────────────────────
    private List<LibraryInfo> parseLibraries(String response) {
        List<LibraryInfo> result = new ArrayList<>();
        try {
            JsonNode libs = objectMapper.readTree(response)
                    .path("response").path("libs");

            for (JsonNode libNode : libs) {
                JsonNode lib = libNode.path("lib");
                result.add(new LibraryInfo(
                        lib.path("libCode").asText(),
                        lib.path("libName").asText(),
                        lib.path("address").asText(),
                        lib.path("tel").asText(),
                        lib.path("closed").asText(),
                        lib.path("operatingTime").asText(),
                        lib.path("homepage").asText()));
            }
        } catch (Exception e) {
            throw new RuntimeException("도서관 목록 파싱 실패", e);
        }
        return result;
    }

    // ─────────────────────────────────────────────
    // 장르 → KDC(한국십진분류) 코드 매핑
    // loanItemSrch API의 kdc 파라미터에 사용
    // ─────────────────────────────────────────────
    private static final Map<String, String> GENRE_KDC_MAP = Map.ofEntries(
            Map.entry("소설/시/희곡", "8"),
            Map.entry("에세이", "8"),
            Map.entry("인문학", "1"),
            Map.entry("사회과학", "3"),
            Map.entry("자기계발", "3"),
            Map.entry("경제/경영", "3"),
            Map.entry("역사", "9"),
            Map.entry("과학", "4"),
            Map.entry("예술/대중문화", "6"),
            Map.entry("종교/역학", "2"),
            Map.entry("컴퓨터/IT", "5"),
            Map.entry("건강/취미", "5"),
            Map.entry("여행", "9"),
            Map.entry("요리/살림", "5"),
            Map.entry("만화", "8"),
            Map.entry("청소년", "8"),
            Map.entry("어린이", "8"));

    // ─────────────────────────────────────────────
    // 3. 책 제목 자동완성 검색 (srchBooks API)
    // 타이핑 중 실시간 검색에 사용
    // 반환: [{title, author}, ...]
    // ─────────────────────────────────────────────
    public List<Map<String, String>> searchBookTitles(String query) {
        List<Map<String, String>> result = new ArrayList<>();
        String trimmed = query.trim();
        // 2글자 미만이면 검색 생략
        if (trimmed.length() < 2)
            return result;
        try {
            // .encode().build().toUri() ➡️ URI 객체로 전달해야 RestClient가 재인코딩하지 않음
            java.net.URI uri = UriComponentsBuilder
                    .fromUriString(apiBaseUrl + "/srchBooks")
                    .queryParam("authKey", apiKey)
                    .queryParam("title", trimmed)
                    .queryParam("format", "json")
                    .queryParam("pageSize", "8")
                    .encode()
                    .build()
                    .toUri();

            String response = dataLibraryRestClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);

            JsonNode docs = objectMapper.readTree(response)
                    .path("response").path("docs");

            for (JsonNode docNode : docs) {
                JsonNode doc = docNode.path("doc");
                String title = doc.path("bookname").asText();
                String author = doc.path("authors").asText();
                // 제목이 있는 경우만 추가
                if (!title.isBlank()) {
                    result.add(Map.of("title", title, "author", author));
                }
            }
        } catch (Exception e) {
            // 검색 실패 시 빈 목록 반환
        }
        return result;
    }

    // ─────────────────────────────────────────────
    // 4. 장르 기반 인기 대출 도서 조회 (loanItemSrch API)
    // 선택한 장르를 KDC 코드로 변환 후 최근 90일 인기 도서 조회
    // 최대 2개 KDC 코드, 각 15권 → 최대 30권 반환
    // ─────────────────────────────────────────────
    public List<Map<String, String>> getPopularBooks(List<String> genres) {
        List<Map<String, String>> result = new ArrayList<>();

        // 선택된 장르에서 고유 KDC 코드 추출 (순서 유지, 최대 2개)
        Set<String> kdcCodes = new LinkedHashSet<>();
        for (String genre : genres) {
            String kdc = GENRE_KDC_MAP.getOrDefault(genre, null);
            if (kdc != null)
                kdcCodes.add(kdc);
            if (kdcCodes.size() >= 2)
                break; // 최대 2개 KDC
        }

        if (kdcCodes.isEmpty())
            return result;

        // 날짜 범위: 오늘 기준 최근 90일
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String endDt = LocalDate.now().minusDays(1).format(fmt);
        String startDt = LocalDate.now().minusDays(90).format(fmt);

        // KDC별로 API 호출 후 결과 합산
        int pageSize = kdcCodes.size() == 1 ? 30 : 15; // 1개면 30권, 2개면 각 15권
        for (String kdc : kdcCodes) {
            result.addAll(fetchPopularByKdc(kdc, startDt, endDt, pageSize));
        }
        return result;
    }

    // loanItemSrch API 단일 호출 (KDC 1개)
    private List<Map<String, String>> fetchPopularByKdc(
            String kdc, String startDt, String endDt, int pageSize) {
        List<Map<String, String>> result = new ArrayList<>();
        try {
            java.net.URI url = UriComponentsBuilder
                    .fromUriString(apiBaseUrl + "/loanItemSrch")
                    .queryParam("authKey", apiKey)
                    .queryParam("startDt", startDt)
                    .queryParam("endDt", endDt)
                    .queryParam("kdc", kdc)
                    .queryParam("pageSize", String.valueOf(pageSize))
                    .queryParam("format", "json")
                    .encode()
                    .build()
                    .toUri();

            String response = dataLibraryRestClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            JsonNode docs = objectMapper.readTree(response)
                    .path("response").path("docs");

            for (JsonNode docNode : docs) {
                JsonNode doc = docNode.path("doc");
                String title = doc.path("bookname").asText();
                String author = doc.path("authors").asText();
                // [RAG - Retrieval] ISBN: 소장 여부 확인 시 재검색 없이 직접 사용
                String isbn13 = doc.path("isbn13").asText();
                // class_nm: "문학 > 한국문학 > 소설" 형태의 세부 분류
                // LLM에게 전달해 책별로 다른 추천 이유를 생성하게 함
                String classNm = doc.path("class_nm").asText();
                if (!title.isBlank()) {
                    result.add(Map.of(
                            "title", title,
                            "author", author,
                            "isbn13", isbn13,
                            "classNm", classNm));
                }
            }
        } catch (Exception e) {
            // 실패 시 빈 목록 반환 ➡️ LLM 단독 모드로 폴백
        }
        return result;
    }
}
