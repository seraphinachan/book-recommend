import axios from 'axios';

// 시/도 코드 목록 (data4library.kr 지역 코드 기준)
export const REGION_LIST = [
    { code: '11', name: '서울' },
    { code: '21', name: '부산' },
    { code: '22', name: '대구' },
    { code: '23', name: '인천' },
    { code: '24', name: '광주' },
    { code: '25', name: '대전' },
    { code: '26', name: '울산' },
    { code: '29', name: '세종' },
    { code: '31', name: '경기' },
    { code: '32', name: '강원' },
    { code: '33', name: '충북' },
    { code: '34', name: '충남' },
    { code: '35', name: '전북' },
    { code: '36', name: '전남' },
    { code: '37', name: '경북' },
    { code: '38', name: '경남' },
    { code: '39', name: '제주' },
];

// 시/도 코드로 도서관 목록 조회
export const getLibraries = async (region) => {
    const response = await axios.get('/api/libraries', {
        params: {region}
    });
    return response.data; // 도서관 목록 반환
};

// 특정 도서관에서 책 소장 여부 확인
export const checkAvailability = async (libCode, title, libName) => {
    const params = { libCode, title, libName };
    if (isbn13) params.isbn13 = isbn13;
    const response = await axios.get(`${BASE_URL}/api/library/available`, { params });
    return response.data;
};

// 책 제목 자동완성 검색 (타이핑 중 호출)
// 반환: [{title, author}, ...]
export const searchBooks = async (query) => {
    const response = await axios.get(`${BASE_URL}/api/books/search`, {
        params: {title: query}
    });
    return response.data;
};