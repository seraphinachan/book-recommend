const GENRES = ['소설/시/희곡', '에세이', '인문학', '사회과학', '자기계발', '경제/경영', '역사', '과학', '예술/대중문화', '종교/역학', '컴퓨터/IT', '건강/취미', '여행', '요리/살림', '만화', '청소년', '어린이'];

export default function GenreSelect({ selected, onChange }) {
    const toggle = (genre) => {
        if (selected.includes(genre)) {
            onChange(selected.filter(g => g !== genre));
        } else {
            onChange([...selected, genre]);
        }
    };

    return (
        <div>
            <p className="section-label">선호 장르 (복수 선택 가능)</p>
            <div className="genre-wrap">
                {GENRES.map((genre) => (
                    <button
                        key={genre}
                        onClick={() => toggle(genre)}
                        className={`genre-btn ${selected.includes(genre) ? 'selected' : ''}`}
                    >
                        {genre}
                    </button>
                ))}
            </div>
        </div>
    );
}