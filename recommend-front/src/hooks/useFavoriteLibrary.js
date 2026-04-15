import {useState, useEffect} from 'react';

const STORAGE_KEY = 'recommend_favorite_library';

// ─────────────────────────────────────────────
// 즐겨찾기 도서관 커스텀 훅
// localStorage에 마지막으로 선택한 도서관을 저장
// 다음 방문 시 자동으로 불러와서 선택 상태 유지
// ─────────────────────────────────────────────
export function useFavoriteLibrary() {
    
    // 초기값: localStorage에서 저장된 도서관 불러오기
    const [favoriteLib, setFavoriteLib] = useState(() => {
        try {
            return JSON.parse(localStorage.getItem(STORAGE_KEY)) || null;
        } catch {
            return null;
        }
    });

    // favoriteLib 변경 시 localStorage에 자동 저장
    useEffect(() => {
        if (favoriteLib) {
            localStorage.setItem(STORAGE_KEY, JSON.stringify(favoriteLib));
        } else {
            localStorage.removeItem(STORAGE_KEY);
        }
    }, [favoriteLib]);

    // 도서관 저장: { sido, dtlRegion, libCode, libName }
    const saveFavoriteLibrary = (data) => setFavoriteLib(data);

    // 즐겨찾기 삭제
    const clearFavoriteLibrary = () => setFavoriteLib(null);
    return { favoriteLib, saveFavoriteLibrary, clearFavoriteLibrary };
}