package com.assessment.library_api.domain.port.in;

import com.assessment.library_api.domain.model.Book;

import java.util.List;

public interface BookUseCase {

    Book register(String isbn,String title,String author);

    List<Book> getAll();
}