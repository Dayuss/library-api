package com.assessment.library_api.application.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.assessment.library_api.domain.exception.ResourceConflictException;
import com.assessment.library_api.domain.model.Borrower;
import com.assessment.library_api.domain.port.in.BorrowerUseCase;
import com.assessment.library_api.domain.port.out.BorrowerRepositoryPort;

@Service
public class BorrowerService implements BorrowerUseCase {

        private final BorrowerRepositoryPort borrowerRepository;

        public BorrowerService(BorrowerRepositoryPort borrowerRepository) {
            this.borrowerRepository = borrowerRepository;
        }

        @Override
        public Borrower register(String name, String email) {
            
            if (borrowerRepository.existsByEmail(email)) {
                throw ResourceConflictException.email(email);
            }

            Borrower borrower = new Borrower(
                UUID.randomUUID(),
                name,
                email
            );

            return borrowerRepository.save(borrower);
        }
}
