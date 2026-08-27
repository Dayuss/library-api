package com.assessment.library_api.infrastructure.persistence.postgres.mapper;

import org.springframework.stereotype.Component;

import com.assessment.library_api.domain.model.Borrowing;
import com.assessment.library_api.infrastructure.persistence.postgres.entity.BorrowingEntity;

@Component
public class BorrowingMapper {

    public BorrowingEntity toEntity(Borrowing borrowing) {
        return new BorrowingEntity(
                borrowing.getId(),
                borrowing.getBorrowerId(),
                borrowing.getBookId(),
                borrowing.getBorrowedAt(),
                borrowing.getReturnedAt()
        );
    }

    public Borrowing toDomain(BorrowingEntity entity) {
        return new Borrowing(
                entity.getId(),
                entity.getBorrowerId(),
                entity.getBookId(),
                entity.getBorrowedAt(),
                entity.getReturnedAt()
        );
    }
}