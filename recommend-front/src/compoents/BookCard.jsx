import { useState, useEffect } from 'react';
import { searchLibrary } from '../api/library';
import { SIDO_LIST, DTL_REGION_MAP, getLibraries, checkAvailability } from '../api/dataLibrary';
import { getAladinBookDetail } from '../api/aladin';
import { useFavoriteLibrary } from '../hooks/useFavoriteLibrary';

// isWishlisted: 현재 찜 여부 / onToggleWishlist: 찜 토글 함수 (부모에서 전달)
export default function BookCard({book, isWishlisted, onToggleWishlist}) {
    // ── 국립중앙도서관 검색 상태 ──
    const [libraryResult, setLibraryResult] = useState(null);
    const [libraryLoading, setLibraryLoading] = useState(false);

    // ── 내 도서관 찾기 상태 ──
    const [showLocalSearch, setShowLocalSearch] = useState(false); // 패널 열림 여부
    const [libraries, setLibraries] = useState([]);                // 도서관 목록
    const [libsLoading, setLibsLoading] = useState(false);         // 도서관 목록 로딩
    const [selectedLib, setSelectedLib] = useState(null);          // 선택된 도서관 { libCode, libName }
    const [availability, setAvailability] = useState(null);        // 소장 여부 결과
    const [availLoading, setAvailLoading] = useState(false);       // 소장 여부 로딩
    const { favoriteLib, saveFavoriteLibrary, clearFavoriteLibrary } = useFavoriteLibrary(); // 즐겨찾기 도서관 훅(localStorage 연동)
    // 즐겨찾기가 있으면 시/도, 구/군 자동 선택
    const [selectedSido, setSelectedSido] = useState(favoriteLib?.sido || '');
    const [selectedDtlRegion, setSelectedDtlRegion] = useState(favoriteLib?.dtlRegion || '');
    // ── 알라딘 도서 상세 정보 상태 ──
    const [aladinDetail, setAladinDetail] = useState(null);

    // isbn13이 있으면 컴포넌트 마운트 시 알라딘 정보 자동 조회
    useEffect(() => {
        if (!book.isbn13) return;
        getAladinBookDetail(book.isbn13).then(setAladinDetail);
    }, [book.isbn13]);

    // 즐겨찾기 도서관이 있으면 마운트 시 도서관 목록 자동 조회 후 선택 복원
    useEffect(() => {
        if (!favoriteLib?.sido || !favoriteLib?.dtlRegion) return;
        setLibsLoading(true);
        getLibraries(favoriteLib.sido, favoriteLib.dtlRegion)
            .then(data => {
                setLibraries(Array.isArray(data) ? data : []);
                // 저장된 도서관 자동 선택
                setSelectedLib({ libCode: favoriteLib.libCode, libName: favoriteLib.libName });
            })
            .catch(() => setLibraries([]))
            .finally(() => setLibsLoading(false));
    }, []); // 마운트 시 1회만 실행

    // 국립중앙도서관 검색
    const handleLibrarySearch = async () => {
        setLibraryLoading(true);
        try {
            const data = await searchLibrary(book.title);
            setLibraryResult(data);
        } catch (error) {
            setLibraryResult({ total: 0, books: [] });
        } finally {
            setLibraryLoading(false);
        }
    };

    // 시/도 선택 → 구/군 목록 표시 (도서관 목록은 초기화)
    const handleSidoChange = (e) => {
        setSelectedSido(e.target.value);
        setSelectedDtlRegion('');
        setLibraries([]);
        setSelectedLib(null);
        setAvailability(null);
    };

    // 구/군 선택 → 도서관 목록 조회
    const handleDtlRegionChange = async (e) => {
        const dtlRegion = e.target.value;
        setSelectedDtlRegion(dtlRegion);
        setSelectedLib(null);
        setAvailability(null);
        setLibraries([]);

        if (!dtlRegion) return;

        setLibsLoading(true);
        try {
            const data = await getLibraries(selectedSido, dtlRegion);
            setLibraries(Array.isArray(data) ? data : []);
        } catch (error) {
            setLibraries([]);
        } finally {
            setLibsLoading(false);
        }
    };

    // 도서관 선택
    const handleLibChange = (e) => {
        const libCode = e.target.value;
        const lib = libraries.find(l => l.libCode === libCode);
        // selected 변수로 먼저 정의 후 사용
        const selected = lib ? { libCode: lib.libCode, libName: lib.libName } : null;
        setSelectedLib(selected);
        setAvailability(null);

        // 도서관 선택 시 시/도, 구/군 포함해서 즐겨찾기 자동 저장
        if (selected) {
            saveFavoriteLibrary({
                sido: selectedSido,
                dtlRegion: selectedDtlRegion,
                libCode: selected.libCode,
                libName: selected.libName
            })
        }
    };

    // 소장 여부 확인
    const handleCheckAvailability = async () => {
        if (!selectedLib) return;
        setAvailLoading(true);
        try {
            // book.isbn13: 추천 시 loanItemSrch에서 받아온 실존 ISBN → 재검색 없이 직접 사용
            const data = await checkAvailability(selectedLib.libCode, book.title, selectedLib.libName, book.isbn13);
            setAvailability(data);
        } catch (error) {
            setAvailability(null);
        } finally {
            setAvailLoading(false);
        }
    };

    // 현재 선택된 시/도의 구/군 목록
    const dtlRegions = selectedSido ? (DTL_REGION_MAP[selectedSido] || []) : [];

    return (
        <div className="book-card">
            {/* 알라딘 표지 이미지 (isbn13 있는 경우만 표시) */}
            {aladinDetail?.cover && (
                <img
                    src={aladinDetail.cover}
                    alt={book.title}
                    style={{
                        width: '80px',
                        borderRadius: '4px',
                        marginBottom: '12px',
                        boxShadow: '0 2px 8px rgba(0,0,0,0.15)'
                    }}
                />
            )}
            <p className="book-card-title">{book.title}</p>
            <p className="book-card-author">저자: {book.author}</p>
            {/* 알라딘 가격 정보 */}
            {/* 알라딘 가격 정보 */}
            {aladinDetail && (
                <p style={{ fontSize: '0.85rem', color: '#6b7280', marginBottom: '12px' }}>
                    {/* 할인가와 정가가 다를 때만 정가에 취소선 표시 */}
                    {aladinDetail.priceSales !== aladinDetail.priceStandard && (
                        <span style={{ textDecoration: 'line-through', marginRight: '6px' }}>
                            {aladinDetail.priceStandard.toLocaleString()}원
                        </span>
                    )}
                    <span style={{ fontWeight: 600, color: '#4f46e5' }}>
                        {aladinDetail.priceSales.toLocaleString()}원
                    </span>
                </p>
            )}
            <p className="book-card-reason">{book.reason}</p>

            <div className="book-card-actions">
                <button
                    className={isWishlisted ? 'btn-primary-soft' : 'btn-outline'}
                    onClick={() => onToggleWishlist(book, aladinDetail?.cover)}
                >
                    {isWishlisted ? '★ 찜 취소' : '☆ 읽고 싶어요'}
                </button>
                <a href={book.aladinUrl} target="_blank" rel="noreferrer" className="btn-outline">
                    알라딘 검색
                </a>
                <button
                    className="btn-primary-soft"
                    onClick={handleLibrarySearch}
                    disabled={libraryLoading}
                >
                    {libraryLoading ? '검색 중...' : '국립중앙도서관'}
                </button>
                <button
                    className="btn-outline"
                    onClick={() => setShowLocalSearch(!showLocalSearch)}
                >
                    {showLocalSearch ? '내 도서관 닫기' : '내 도서관에서 찾기'}
                </button>
            </div>

            {/* 국립중앙도서관 검색 결과 */}
            {libraryResult && (
                <div className="library-results">
                    <p className="library-results-count">소장 도서 {libraryResult.total}건</p>
                    {libraryResult.books.length === 0 ? (
                        <p className="library-empty">소장 도서를 찾을 수 없습니다.</p>
                    ) : (
                        libraryResult.books.map((b, i) => (
                            <div key={i} className="library-item">
                                <p className="library-item-title">{b.title}</p>
                                <p className="library-item-meta">
                                    {b.author} · {b.pubYear} · 청구기호: {b.callNo}
                                </p>
                                <a href={b.detailLink} target="_blank" rel="noreferrer" className="library-item-link">
                                    상세보기 →
                                </a>
                            </div>
                        ))
                    )}
                </div>
            )}

            {/* 내 도서관 찾기 패널 */}
            {showLocalSearch && (
                <div className="local-search-panel">
                    {/* 즐겨찾기 도서관 안내 */}
                    {favoriteLib && (
                        <div style={{ fontSize: '0.82rem', color: '#4f46e5', display: 'flex', justifyContent: 'space-between', alignItem: 'center' }}>
                            <span>⭐ 즐겨찾기: {favoriteLib.libName}</span>
                            <button
                                className="btn-outline"
                                style={{ fontSize: '0.75rem', padding: '4px 8px' }}
                                onClick={clearFavoriteLibrary}
                            >
                                삭제
                            </button>
                        </div>
                    )}
                    {/* 시/도 선택 */}
                    <select
                        className="local-select"
                        value={selectedSido}
                        onChange={handleSidoChange}
                    >
                        <option value="">시/도 선택</option>
                        {SIDO_LIST.map(s => (
                            <option key={s.code} value={s.code}>{s.name}</option>
                        ))}
                    </select>

                    {/* 구/군 선택 (시/도 선택 후 표시) */}
                    {selectedSido && (
                        <select
                            className="local-select"
                            value={selectedDtlRegion}
                            onChange={handleDtlRegionChange}
                        >
                            <option value="">구/군 선택</option>
                            {dtlRegions.map(d => (
                                <option key={d.code} value={d.code}>{d.name}</option>
                            ))}
                        </select>
                    )}

                    {/* 도서관 목록 로딩 중 */}
                    {libsLoading && <p className="local-loading">도서관 목록 불러오는 중...</p>}

                    {/* 도서관 선택 (구/군 선택 후 표시) */}
                    {!libsLoading && libraries.length > 0 && (
                        <select
                            className="local-select"
                            value={selectedLib?.libCode || ''}
                            onChange={handleLibChange}
                        >
                            <option value="">도서관 선택</option>
                            {libraries.map(lib => (
                                <option key={lib.libCode} value={lib.libCode}>
                                    {lib.libName}
                                </option>
                            ))}
                        </select>
                    )}

                    {/* 소장 여부 확인 버튼 */}
                    {selectedLib && (
                        <button
                            className="btn-primary-soft"
                            onClick={handleCheckAvailability}
                            disabled={availLoading}
                        >
                            {availLoading ? '확인 중...' : '소장 여부 확인'}
                        </button>
                    )}

                    {/* 결과 표시 */}
                    {availability && (
                        <div className={`availability-result ${availability.hasBook ? 'has-book' : 'no-book'}`}>
                            <p className="availability-lib">{availability.libName}</p>
                            {availability.hasBook ? (
                                <>
                                    <p className="availability-status">소장 중</p>
                                    <p className="availability-loan">
                                        {availability.loanAvailable ? '✓ 대출 가능' : '✗ 대출 불가 (대출 중)'}
                                    </p>
                                </>
                            ) : (
                                <p className="availability-status">미소장</p>
                            )}
                            {/* data4library.kr은 실시간 동기화가 아니므로 실제와 다를 수 있음 */}
                            <p className="availability-notice">
                                ※ 도서관 정보나루 기준이며 실시간과 다를 수 있습니다.
                            </p>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}
