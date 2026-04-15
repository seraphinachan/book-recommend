import {useState, useEffect} from 'react';

const STORAGE_KEY = 'recommend_wishlist';

// ─────────────────────────────────────────────
// 찜하기 커스텀 훅
// localStorage에 찜 목록을 저장/불러오기
// ─────────────────────────────────────────────
export function useWishlist() {

    // 초기값: localStorage에서 읽어오기 (페이지 새로고침해도 유지)
    const [wishlist, setWishlist] = useState(() => {
        try {
            return JSON.parse(localStorage.getItem(STORAGE_KEY)) || [];
        } catch {
            return [];
        }
    });

    // wishlist 변경될 때마다 localStorage에 자동 저장
    useEffect(() => {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(wishlist));
    }, [wishlist]);

    // 찜 추가 (isbn13 또는 title 기준 중복 방지)
    const addToWishlist = (book) => {
        setWishlist(prev => {
            const isDuplicate = book.isbn13
                ? prev.some(b => b.isbn13 === book.isbn13)
                : prev.some(b => b.title === book.title);
            if (isDuplicate) return prev;
            return [...prev, {...book, addedAt: new Date().toISOString()}];
        });
    };

    // 찜 취소
    const removeFromWishlist = (book) => {
        setWishlist(prev => 
            prev.filter(b => 
                book.isbn13 ? b.isbn13 !== book.isbn13 : b.title !== book.title
            )
        );
    };

    // 찜 여부 확인
    const isInWishlist = (book) => {
        return wishlist.some(b => 
            book.isbn13 ? b.isbn13 === book.isbn13 : b.title === book.title
        );
    };

    return {wishlist, addToWishlist, removeFromWishlist, isInWishlist};

}