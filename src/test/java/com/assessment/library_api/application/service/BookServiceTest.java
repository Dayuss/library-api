package com.assessment.library_api.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.assessment.library_api.domain.exception.BusinessRuleViolationException;
import com.assessment.library_api.domain.model.Book;
import com.assessment.library_api.domain.port.out.BookRepositoryPort;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepositoryPort bookRepository;

    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookService(bookRepository);
    }

    @Test
    void register_shouldSaveAndReturnBook_whenIsbnNotExists() {
        String isbn = "978-3-16-148410-0";
        String title = "Clean Code";
        String author = "Robert C. Martin";

        when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.register(isbn, title, author);

        assertThat(result.getIsbn()).isEqualTo(isbn);
        assertThat(result.getTitle()).isEqualTo(title);
        assertThat(result.getAuthor()).isEqualTo(author);
        assertThat(result.getId()).isNotNull();
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void register_shouldSaveAndReturnBook_whenIsbnExistsWithSameTitleAndAuthor() {
        String isbn = "978-3-16-148410-0";
        String title = "Clean Code";
        String author = "Robert C. Martin";

        Book existingBook = new Book(UUID.randomUUID(), isbn, title, author);

        when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookService.register(isbn, title, author);

        assertThat(result.getIsbn()).isEqualTo(isbn);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void register_shouldThrowBusinessRuleViolation_whenIsbnExistsWithDifferentTitle() {
        String isbn = "978-3-16-148410-0";

        Book existingBook = new Book(UUID.randomUUID(), isbn, "Clean Code", "Robert C. Martin");

        when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.of(existingBook));

        assertThatThrownBy(() -> bookService.register(isbn, "Different Title", "Robert C. Martin"))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining(isbn);

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void register_shouldThrowBusinessRuleViolation_whenIsbnExistsWithDifferentAuthor() {
        String isbn = "978-3-16-148410-0";

        Book existingBook = new Book(UUID.randomUUID(), isbn, "Clean Code", "Robert C. Martin");

        when(bookRepository.findByIsbn(isbn)).thenReturn(Optional.of(existingBook));

        assertThatThrownBy(() -> bookService.register(isbn, "Clean Code", "Different Author"))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining(isbn);

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void getAll_shouldReturnAllBooks() {
        Book book = new Book(UUID.randomUUID(), "978-3-16-148410-0", "Clean Code", "Robert C. Martin");

        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<Book> result = bookService.getAll();

        assertThat(result).hasSize(1).containsExactly(book);
    }
}
