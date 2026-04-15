import axios from 'axios';

const BASE_URL = 'http://localhost:8080';

// ─────────────────────────────────────────────
// isbn13으로 알라딘 도서 상세 정보 조회
// 백엔드를 통해 호출 → TTB API 키 노출 방지
// ─────────────────────────────────────────────
export const getAladinBookDetail = async (isbn13) => {
    if (!isbn13) return null;
    try {
        const response = await axios.get(`${BASE_URL}/api/aladin/book`, {
            params: {isbn13}
        });
        return response.data; // {cover, priceSales, priceStandard, description, link}
    } catch (error) {
        // 204 No Content 또는 오류 시 null 반환 ➡️ 표지 없이 표시
        return null; 
    }
};