import { useState } from 'react';
import {searchLibrary} from '../api/libraryApi';
import {REGION_LIST, getLibraries, checkAvailability} from '../api/dataLibrary';

export default function BookCard({ book }) {
    // 국립중앙도서관 검색 상태
    const [libraryResult, setLibraryResult] = useState(null);
    const [libraryLoading, setLibraryLoading] = useState(false);

    // 내 도서관 찾기 상태
    const [showLocalSearch, setShowLocalSearch] = useState(false); // 패널 열림 여부
    const [selectedSido, setSelectedSido] = useState(''); // 선택된 시/도 코드
    const [libraries, setLibraries] = useState([]); // 도서관 목록
    const [libsLoading, setLibsLoading] = useState(false); // 도서관 목록 로딩
    const [selectedLib, setSelectedLib] = useState(null); // 선택된 도서관 {libCode, libName}
    const [availability, setAvailability] = useState(null); // 소장 여부 결과
    const [availLoading, setAvailLoading] = useState(false); // 소장 여부 로딩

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

    // 시/도 선택 ➡️ 도서관 목록 조회
    const handleSidoChange = async (e) => {
        const region = e.target.value; 
        setSelectedSido(region);
        setSelectedLib(null); // 이전 선택 초기화
        setAvailability(null); // 이전 결과 초기화
        setLibraries([]);

        if (!region) return; 

        setLibsLoading(true);
        try {
            const data = await getLibraries(region);
            // API 응답이 배열인지 확인 후 설정 (예외 방어)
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
        setSelectedLib(lib ? { libCode: lib.libCode, libName: lib.libName } : null);
        setAvailability(null); // 이전 결과 초기화
    };

    // 소장 여부 확인
    const handleCheckAvailability = async () => {
        if (!selectedLib) return; 
        setAvailLoading(true);
        try {
            // book.isbn13: 추천 시 loanItemSrch에서 받아온 실존 ISBN
            // 이 값으로 title 재검색 없이 바로 소장 여부 확인
            const data = await checkAvailability(selectedLib.libCode, book.title, selectedLib.libName, book.isbn13);
            setAvailability(data);
        } catch (error) {
            setAvailability(null);
        } finally {
            setAvailLoading(false);
        }
    };

    return (
        <div className="book-card">
            <p className="book-card-title">{book.title}</p>
            <p className="book-card-author">저자: {book.author}</p>
            <p className="book-card-reason">{book.reason}</p>

            <div className="book-card-actions">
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
                                    상세보기 ➡️
                                </a>
                            </div>
                        ))
                    )}
                </div>
            )}

            {/* 내 도서관 찾기 패널 */}
            {showLocalSearch && (
                <div className="local-search-panel">
                    {/* 시/도 선택 */}
                    <select
                        className="local-select"
                        value={selectedSido}
                        onChange={handleSidoChange}
                    >
                        <option value="">시/도 선택</option>
                        {REGION_LIST.map(s => (
                            <option key={s.code} value={s.code}>{s.name}</option>
                        ))}
                    </select>

                    {/* 도서관 선택 (시/도 선택 후 표시) */}
                    {libsLoading && <p className="local-loading">도서관 목록 불러오는 중...</p>}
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
                    {availability &&(
                        <div className={`availability-result ${availability.hasBook ? 'has-book' : 'no-book'}`}>
                            <p className="availability-lib">{availability.libName}</p>
                            {availability.hasBook ? (
                                <>
                                    <p className="availability-status">소장 중</p>
                                    <p className="availability-loan">
                                        {availability.loanAvailable ? '✔️ 대출 가능': '❌ 대출 불가 (대출 중)'}
                                    </p>
                                </>
                            ) : (
                                <p className="availability-status">미소장</p>
                            )}
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}