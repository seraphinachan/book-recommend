## 프로젝트 개요
- 목적: 독서 취향 기반 AI 도서 추천 + 도서관 대출 가능 여부 확인 서비스

## 기술 스택
- Backend: Java 17, Spring Boot
- Build: Gradle
- DB: MySQL, Spring Data JPA
- Frontend: React
- AI: Anthropic Claude API (claude-sonnet-4-6)
- 외부 API: 국립중앙도서관 API

## 핵심 기능
### 1. 도서 추천 (AI)
- 사용자가 최근 읽은 책 2~3권 직접 입력
- 좋아하는 장르 멀티셀렉트 (소설, 에세이, 자기계발, 심리학, 역사, 과학, 경제/경영)
- 입력값을 Claude API에 전달해 추천 도서 3~5권 반환
- 로그인/회원가입 없음, 세션 저장 없음, 개인정보 수집 없음
- 추천 결과에 알라딘 검색 링크 포함

### 2. 도서관 대출 가능 여부 확인
- 책 제목 검색 ➡️ 국립중앙도서관 API 호출
- 대출 가능/불가 여부 표시
- 도서관 위치 및 청구기호 표시