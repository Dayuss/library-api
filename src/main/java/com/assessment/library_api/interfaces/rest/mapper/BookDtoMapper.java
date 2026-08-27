package com.assessment.library_api.interfaces.rest.mapper;

import java.util.List;

import com.assessment.library_api.domain.model.Book;
import com.assessment.library_api.interfaces.rest.dto.response.BookResponse;

public class BookDtoMapper {

    private BookDtoMapper() {
    }

    public static BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor()
        );
    }

    public static List<BookResponse> toResponseList(List<Book> books) {
        return books.stream()
                .map(BookDtoMapper::toResponse)
                .toList();
    }
}
