package com.recommendReadingBooks.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.List;

@Getter
@AllArgsConstructor
public class LibraryResponse {
    private int total;
    private List<LibraryBook> books;
}
