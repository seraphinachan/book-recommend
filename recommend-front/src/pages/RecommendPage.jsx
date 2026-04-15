import { useState } from 'react';
import BookInput from '../compoents/BookInput';
import GenreSelect from '../compoents/GenreSelect';
import BookCard from '../compoents/BookCard';
import { getRecommendations } from '../api/recommend';
import { useWishlist } from '../hooks/useWishlist';

export default function RecommendPage() {
    const [books, setBooks] = useState(['', '', '']);
    const [genres, setGenres] = useState([]);
    const [keywords, setKeywords] = useState(''); // 관심 키워드 (자유 입력)
    const [results, setResults] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    // 찜하기 훅 (localStorage 연동)
    const {wishlist, addToWishlist, removeFromWishlist, isInWishlist} = useWishlist();

    // 찜 토글: 이미 찜한 책이면 취소, 아니면 추가
    // cover는 BookCard에서 알라딘 API로 가져온 표지 이미지 URL
    const handleToggleWishlist = (book, cover) => {
        if (isInWishlist(book)) {
            removeFromWishlist(book);
        } else {
            addToWishlist({ ...book, cover });
        }
    };

    const handleSubmit = async () => {
        const filtered = books.filter((b) => b.trim());
        if (filtered.length < 2) {
            setError('책을 2권 이상 입력해주세요');
            return;
        }
        if (genres.length === 0) {
            setError('장르를 1개 이상 선택해주세요.');
            return;
        }
        setError('');
        setLoading(true);
        try {
            const data = await getRecommendations(filtered, genres, keywords);
            setResults(data.books);
        } catch (e) {
            setError('추천 요청 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
            console.error(e);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="page">
            <div className="page-header">
                 <h1>📚 AI 도서 추천</h1>
                 <p>최근 읽은 책과 선호하는 장르를 입력하면 AI가 도서를 추천해줍니다.</p>
            </div>

            <div className="input-card">
                <BookInput books={books} onChange={setBooks} />
            </div>

            <div className="input-card">
                <GenreSelect selected={genres} onChange={setGenres} />
            </div>

            {/* 관심 키워드 입력 */}
            <div className="input-card">
                <p className="section-label">관심 키워드 (선택)</p>
                <input 
                    className="book-input"
                    value={keywords}
                    onChange={(e) => setKeywords(e.target.value)}
                    placeholder="예: 성장, 힐링, 미래기술, 가족"
                />
                <p className="keyword-hint">쉼표로 구분해서 입력하세요</p>
            </div>

            {error && <p style={{ color: 'red' }}>{error}</p>}

            <button
                onClick={handleSubmit}
                disabled={loading}
                style={{ marginTop: '16px' }}
            >
                {loading ? '추천 받는 중...' : '도서 추천 받기'}            
            </button>

            {results.length > 0 && (
                <div className="result-section">
                    <p className="results-title">추천 결과 {results.length}권</p>
                    {results.map((book, i) => (
                        <BookCard 
                            key={i} 
                            book={book}
                            isWishlisted={isInWishlist(book)}
                            onToggleWishlist={handleToggleWishlist}
                        />
                    ))}
                </div>
            )} 
            {/* 찜한 책 목록 (localStorage에서 불러옴) */}
                {wishlist.length > 0 && (
                    <div className="result-section">
                        <p className="result-title">★ 읽고 싶은 책 {wishlist.length}권</p>
                        {wishlist.map((book, i) => (
                            <div key={i} className="book-card" style={{ display: 'flex', gap: '16px', alignItems: 'flex-start' }}>
                                {/* 표지 이미지 */}
                                {book.cover && (
                                    <img
                                        src={book.cover}
                                        alt={book.title}
                                        style={{ width: '60px', borderRadius: '4px', flexShrink: 0 }}
                                    />
                                )}
                                <div style={{ flex: 1 }}>
                                    <p className="book-card-title">{book.title}</p>
                                    <p className="book-card-author">저자: {book.author}</p>
                                    <div className="book-card-actions" style={{ marginTop: '10px' }}>
                                        <a href={book.aladinUrl} target="_blank" rel="noreferrer" className="btn-outline">
                                            알라딘 검색
                                        </a>
                                        <button
                                            className="btn-outline"
                                            onClick={() => removeFromWishlist(book)}
                                        >
                                            찜 취소
                                        </button>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
        </div>
    );
}