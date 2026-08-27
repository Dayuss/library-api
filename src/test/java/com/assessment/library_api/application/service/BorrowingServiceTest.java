package com.assessment.library_api.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.assessment.library_api.domain.exception.ResourceConflictException;
import com.assessment.library_api.domain.exception.ResourceNotFoundException;
import com.assessment.library_api.domain.model.Book;
import com.assessment.library_api.domain.model.Borrower;
import com.assessment.library_api.domain.model.Borrowing;
import com.assessment.library_api.domain.port.out.BookRepositoryPort;
import com.assessment.library_api.domain.port.out.BorrowerRepositoryPort;
import com.assessment.library_api.domain.port.out.BorrowingRepositoryPort;

@ExtendWith(MockitoExtension.class)
class BorrowingServiceTest {

    @Mock
    private BorrowingRepositoryPort borrowingRepository;

    @Mock
    private BorrowerRepositoryPort borrowerRepository;

    @Mock
    private BookRepositoryPort bookRepository;

    private BorrowingService borrowingService;

    @BeforeEach
    void setUp() {
        borrowingService = new BorrowingService(borrowingRepository, borrowerRepository, bookRepository);
    }

    @Test
    void borrow_shouldSaveAndReturnBorrowing_whenBorrowerAndBookExistAndBookIsAvailable() {
        UUID borrowerId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        when(borrowerRepository.findById(borrowerId))
                .thenReturn(Optional.of(new Borrower(borrowerId, "John Doe", "john@example.com")));
        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(new Book(bookId, "978-3-16-148410-0", "Clean Code", "Robert C. Martin")));
        when(borrowingRepository.findActiveByBookId(bookId)).thenReturn(Optional.empty());
        when(borrowingRepository.save(any(Borrowing.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Borrowing result = borrowingService.borrow(borrowerId, bookId);

        assertThat(result.getBorrowerId()).isEqualTo(borrowerId);
        assertThat(result.getBookId()).isEqualTo(bookId);
        assertThat(result.isActive()).isTrue();
        verify(borrowingRepository).save(any(Borrowing.class));
    }

    @Test
    void borrow_shouldThrowResourceNotFound_whenBorrowerDoesNotExist() {
        UUID borrowerId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> borrowingService.borrow(borrowerId, bookId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(borrowingRepository, never()).save(any(Borrowing.class));
    }

    @Test
    void borrow_shouldThrowResourceNotFound_whenBookDoesNotExist() {
        UUID borrowerId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        when(borrowerRepository.findById(borrowerId))
                .thenReturn(Optional.of(new Borrower(borrowerId, "John Doe", "john@example.com")));
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> borrowingService.borrow(borrowerId, bookId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(borrowingRepository, never()).save(any(Borrowing.class));
    }

    @Test
    void borrow_shouldThrowResourceConflict_whenBookAlreadyBorrowed() {
        UUID borrowerId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        when(borrowerRepository.findById(borrowerId))
                .thenReturn(Optional.of(new Borrower(borrowerId, "John Doe", "john@example.com")));
        when(bookRepository.findById(bookId))
                .thenReturn(Optional.of(new Book(bookId, "978-3-16-148410-0", "Clean Code", "Robert C. Martin")));
        when(borrowingRepository.findActiveByBookId(bookId))
                .thenReturn(Optional.of(new Borrowing(UUID.randomUUID(), UUID.randomUUID(), bookId, Instant.now(), null)));

        assertThatThrownBy(() -> borrowingService.borrow(borrowerId, bookId))
                .isInstanceOf(ResourceConflictException.class);

        verify(borrowingRepository, never()).save(any(Borrowing.class));
    }

    @Test
    void returnBook_shouldSetReturnedAtAndSave_whenBorrowingExists() {
        UUID borrowerId = UUID.randomUUID();
        UUID borrowingId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        Borrowing borrowing = new Borrowing(borrowingId, borrowerId, bookId, Instant.now(), null);

        when(borrowingRepository.findByIdAndBorrowerId(borrowingId, borrowerId))
                .thenReturn(Optional.of(borrowing));
        when(borrowingRepository.save(any(Borrowing.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Borrowing result = borrowingService.returnBook(borrowerId, borrowingId);

        assertThat(result.isActive()).isFalse();
        assertThat(result.getReturnedAt()).isNotNull();
        verify(borrowingRepository).save(borrowing);
    }

    @Test
    void returnBook_shouldThrowResourceNotFound_whenBorrowingDoesNotExist() {
        UUID borrowerId = UUID.randomUUID();
        UUID borrowingId = UUID.randomUUID();

        when(borrowingRepository.findByIdAndBorrowerId(borrowingId, borrowerId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> borrowingService.returnBook(borrowerId, borrowingId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(borrowingRepository, never()).save(any(Borrowing.class));
    }

    @Test
    void returnBook_shouldThrowResourceConflict_whenBookAlreadyReturned() {
        UUID borrowerId = UUID.randomUUID();
        UUID borrowingId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        Borrowing borrowing = new Borrowing(borrowingId, borrowerId, bookId, Instant.now(), Instant.now());

        when(borrowingRepository.findByIdAndBorrowerId(borrowingId, borrowerId))
                .thenReturn(Optional.of(borrowing));

        assertThatThrownBy(() -> borrowingService.returnBook(borrowerId, borrowingId))
                .isInstanceOf(ResourceConflictException.class);

        verify(borrowingRepository, never()).save(any(Borrowing.class));
    }
}
