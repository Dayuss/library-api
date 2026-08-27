package com.assessment.library_api.application.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.assessment.library_api.domain.exception.BusinessRuleViolationException;
import com.assessment.library_api.domain.model.Book;
import com.assessment.library_api.domain.port.in.BookUseCase;
import com.assessment.library_api.domain.port.out.BookRepositoryPort;


@Service
public class BookService implements BookUseCase{

    private final BookRepositoryPort bookRepository;

    public BookService(BookRepositoryPort bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public Book register(String isbn, String title, String author) {

        // check existing ISBN, and check title & author
        bookRepository.findByIsbn(isbn)
                .ifPresent(existingBook -> {
                    boolean sameTitle =
                            existingBook.getTitle().equals(title);

                    boolean sameAuthor =
                            existingBook.getAuthor().equals(author);

                    // when ISBN found, the author and the title must be same
                    if (!sameTitle || !sameAuthor) {
                        throw BusinessRuleViolationException.existingIsbn(isbn);
                    }
                });
        
        // Create new book
        Book book = new Book(
            UUID.randomUUID(),
            isbn,
            title,
            author
        );

        return bookRepository.save(book);
    }

    @Override
    public List<Book> getAll() {
        return bookRepository.findAll();
    }
}
