package com.assessment.library_api.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.assessment.library_api.domain.exception.ResourceConflictException;
import com.assessment.library_api.domain.model.Borrower;
import com.assessment.library_api.domain.port.out.BorrowerRepositoryPort;

@ExtendWith(MockitoExtension.class)
class BorrowerServiceTest {

    @Mock
    private BorrowerRepositoryPort borrowerRepository;

    private BorrowerService borrowerService;

    @BeforeEach
    void setUp() {
        borrowerService = new BorrowerService(borrowerRepository);
    }

    @Test
    void register_shouldSaveAndReturnBorrower_whenEmailNotRegistered() {
        String name = "John Doe";
        String email = "john@example.com";

        when(borrowerRepository.existsByEmail(email)).thenReturn(false);
        when(borrowerRepository.save(any(Borrower.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Borrower result = borrowerService.register(name, email);

        assertThat(result.getName()).isEqualTo(name);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getId()).isNotNull();
        verify(borrowerRepository).save(any(Borrower.class));
    }

    @Test
    void register_shouldThrowResourceConflict_whenEmailAlreadyRegistered() {
        String name = "John Doe";
        String email = "john@example.com";

        when(borrowerRepository.existsByEmail(email)).thenReturn(true);

        assertThatThrownBy(() -> borrowerService.register(name, email))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessageContaining(email);

        verify(borrowerRepository, never()).save(any(Borrower.class));
    }
}
