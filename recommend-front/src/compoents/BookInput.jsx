import {useState, useRef} from 'react';
import {searchBooks} from '../api/dataLibrary';

export default function BookInput({ books, onChange }) {
    // 각 입력창의 자동완성 결과 목록 (입력창 수만큼 배열)
    const [suggestions, setSuggestions] = useState([[], [], []]);
    // 디바운스 타이머 참조 (각 입력창별로 관리)
    const debounceRef = useRef([]);

    // 입력값 변경 + 디바운스 후 자동완성 검색
    const update = (index, value) => {
        const updated = [...books];
        updated[index] = value;
        onChange(updated);

        // 기존 타이머 취소
        clearTimeout(debounceRef.current[index]);

        // 1글자 미만이면 자동완성 목록 닫기
        if (value.trim().length < 1) {
            clearSuggestions(index);
            return;
        }

        // 0.5초 후 API 호출
        debounceRef.current[index] = setTimeout(async () => {
            try {
                let results = await searchBooks(value);
                // 결과가 없으면 마지막 글자를 제거하고 재시도
                // (한국어 조사 등 중간 입력 상태 대응)
                if (results.length === 0 && value.trim().length > 1) {
                    results = await searchBooks(value.trim().slice(0, -1));
                }
                setSuggestions(prev => {
                    const newSugg = [...prev];
                    newSugg[index] = results;
                    return newSugg;
                });
            } catch {
                clearSuggestions(index);
            }
        }, 500);
    };

    // 특정 입력창의 자동완성 목록 초기화
    const clearSuggestions = (index) => {
        setSuggestions(prev => {
            const newSugg = [...prev];
            newSugg[index] = [];
            return newSugg;
        });
    };

    // 자동완성 항목 선택 ➡️ 입력창에 제목 확정
    const selectSuggestion = (index, title) => {
        const updated = [...books];
        updated[index] = title;
        onChange(updated);
        clearSuggestions(index);
    };

    return (
        <div>
            <p className="section-label">최근 읽은 책 (2~3권)</p>
            {books.map((book, i) => (
                <div key={i} className="book-input-wrap">
                    <input 
                        value={book}
                        onChange={(e) => update(i, e.target.value)}
                        // 포커스 아웃 시 약간 딜레이 후 닫기 (클릭 이벤트보다 늦게)
                        onBlur={() => setTimeout(() => clearSuggestions(i), 200)}
                        placeholder={`책 제목 ${i + 1}`}
                        className="book-input"
                    />
                    {/* 자동완성 드롭다운 */}
                    {suggestions[i].length > 0 && (
                        <ul className="suggestion-list">
                            {suggestions[i].map((s, j) => (
                                <li
                                    key={j}
                                    className="suggestion-item"
                                    // onMouseDown: onBlur보다 먼저 실행되어 선택이 취소되지 않음
                                    onMouseDown={() => selectSuggestion(i, s.title)}
                                >
                                    <span className="suggestion-title">{s.title}</span>
                                    <span className="suggestion-author">{s.author}</span>
                                </li>
                            ))}
                        </ul>
                    )}
                </div>
            ))}
        </div>
    );
}