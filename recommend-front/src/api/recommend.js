import axios from 'axios';

const BASE_URL = 'http://localhost:8080';

// keywords 파라미터 추가
export const getRecommendations = async (recentBooks, genres, keywords) => {
    const response = await axios.post(`${BASE_URL}/api/recommend`, {
        recentBooks, 
        genres,
        keywords, // 관심 키워드 (빈 문자열이어도 전송, 백엔드에서 처리)
    });
    return response.data;
};