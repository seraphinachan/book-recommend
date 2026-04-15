package com.recommendReadingBooks.recommend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recommendReadingBooks.recommend.dto.BookItem;
import com.recommendReadingBooks.recommend.dto.RecommendRequest;
import com.recommendReadingBooks.recommend.dto.RecommendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GroqService {

    private final RestClient groqRestClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ─────────────────────────────────────────────
    // 추천 요청 메인 메서드
    // candidateBooks: data4library에서 가져온 실존 도서 목록
    // 비어 있으면 LLM이 자유롭게 추천 (폴백)
    // ─────────────────────────────────────────────
    public RecommendResponse recommend(
            RecommendRequest request,
            List<Map<String, String>> candidateBooks) {

        String prompt = buildPrompt(request, candidateBooks);

        String jsonBody;
        try {
            Map<String, Object> body = Map.of(
                    "model", "llama-3.3-70b-versatile",
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)),
                    "max_tokens", 1024);
            jsonBody = objectMapper.writeValueAsString(body);
        } catch (Exception e) {
            throw new RuntimeException("요청 바디 생성 실패", e);
        }

        String rawResponse = groqRestClient.post()
                .uri("/openai/v1/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(jsonBody)
                .retrieve()
                .body(String.class);

        return parseResponse(rawResponse);
    }

    // ─────────────────────────────────────────────
    // 프롬프트 생성
    // 후보 목록이 있으면: 목록에서 선별 모드
    // 후보 목록이 없으면: 자유 추천 모드 (폴백)
    // ─────────────────────────────────────────────
    private String buildPrompt(
            RecommendRequest request,
            List<Map<String, String>> candidateBooks) {

        String recentBooks = String.join(", ", request.getRecentBooks());
        String genres = String.join(", ", request.getGenres());
        String keywords = (request.getKeywords() != null && !request.getKeywords().isBlank())
                ? request.getKeywords()
                : "없음";

        // 후보 목록이 없으면 기존 방식으로 폴백
        if (candidateBooks == null || candidateBooks.isEmpty()) {
            return """
                    다음 조건에 맞는 도서를 3~5권 추천해줘.

                    최근 읽은 책: %s
                    선호 장르: %s
                    관심 키워드: %s

                    중요 규칙:
                    - 모든 텍스트는 반드시 한국어로 작성해.
                    - 책 제목은 한국에서 출판된 번역서 제목 또는 한국 원서 제목을 사용해.
                    - 저자명은 반드시 한국어 표기로만 작성해. (예: 유발 하라리, 알베르 카뮈)
                    - 외국 문자(아랍어, 일본어, 중국어, 영어 등)를 절대 사용하지 마.
                    - 추천 이유는 키워드와 독서 취향을 연결해서 2~3문장으로 작성해.

                    반드시 아래 JSON 배열 형식으로만 응답해. 다른 텍스트는 절대 포함하지 마.
                    [{"title": "책 제목", "author": "저자명", "reason": "추천 이유"}]
                    """.formatted(recentBooks, genres, keywords);
        }

        // [RAG - Augmented] 후보 목록에 isbn13 + 세부 분류(classNm) 포함
        // classNm을 전달해 LLM이 각 책의 특성을 파악하고 다양한 이유를 생성하게 함
        StringBuilder bookList = new StringBuilder();
        for (int i = 0; i < candidateBooks.size(); i++) {
            Map<String, String> book = candidateBooks.get(i);
            bookList.append(i + 1)
                    .append(". 제목: ").append(book.get("title"))
                    .append(" / 저자: ").append(book.get("author"))
                    .append(" / 분류: ").append(book.get("classNm"))
                    .append(" / isbn13: ").append(book.get("isbn13"))
                    .append("\n");
        }

        // [RAG - Augmented] 후보 목록 기반 선별 프롬프트
        // LLM은 이 목록에서만 선택 → 실존 도서 보장
        // isbn13은 LLM이 만든 것이 아닌 API 원본값을 그대로 반환
        return """
                아래는 실제 도서관에서 최근 인기 대출된 책 목록이야.

                [후보 도서 목록]
                %s

                사용자 정보:
                - 최근 읽은 책: %s
                - 선호 장르: %s
                - 관심 키워드: %s

                위 후보 목록에서 이 사용자에게 가장 잘 맞는 책 3~5권을 골라 추천해줘.

                중요 규칙:
                - 반드시 위 후보 목록에 있는 책만 추천해. 목록에 없는 책은 절대 추천하지 마.
                - 책 제목과 저자명은 후보 목록의 표기를 그대로 사용해.
                - 모든 텍스트는 반드시 한국어로만 작성해. 한자, 영어, 일본어, 아랍어 등 어떤 외국 문자도 절대 쓰지 마.
                - 각 책마다 추천 이유가 달라야 해. 책의 분류, 주제, 저자 특성을 활용해서 해당 책만의 구체적인 이유를 2~3문장으로 작성해.
                - 모든 추천 이유를 똑같이 쓰지 마. 각 책의 고유한 특성을 언급해.

                반드시 아래 JSON 배열 형식으로만 응답해. 다른 텍스트는 절대 포함하지 마.
                [{"title": "책 제목", "author": "저자명", "reason": "추천 이유", "isbn13": "isbn13값"}]
                """.formatted(bookList.toString(), recentBooks, genres, keywords);
    }

    // ─────────────────────────────────────────────
    // Groq 응답 파싱
    // choices[0].message.content → JSON 배열 → BookItem 리스트
    // ─────────────────────────────────────────────
    private RecommendResponse parseResponse(String rawResponse) {
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            String text = root.path("choices").get(0)
                    .path("message").path("content").asText();

            // 코드블록 마커 제거 후 파싱
            text = text.replaceAll("```json", "").replaceAll("```", "").strip();

            JsonNode booksJson = objectMapper.readTree(text);
            List<BookItem> books = new ArrayList<>();
            for (JsonNode book : booksJson) {
                String title = book.path("title").asText();
                String author = book.path("author").asText();
                String reason = book.path("reason").asText();
                // [RAG] LLM이 후보 목록에서 선택한 책의 isbn13
                // loanItemSrch에서 가져온 실존 값이므로 신뢰 가능
                String isbn13 = book.path("isbn13").asText();
                String aladinUrl = "https://www.aladin.co.kr/search/wsearchresult.aspx?SearchWord="
                        + URLEncoder.encode(title, StandardCharsets.UTF_8);
                books.add(new BookItem(title, author, reason, aladinUrl, isbn13));
            }
            return new RecommendResponse(books);
        } catch (Exception e) {
            throw new RuntimeException("Groq 응답 파싱 실패", e);
        }
    }
}
