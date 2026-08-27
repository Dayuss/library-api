package com.assessment.library_api.infrastructure.persistence.postgres.mapper;

import org.springframework.stereotype.Component;

import com.assessment.library_api.domain.model.Borrower;
import com.assessment.library_api.infrastructure.persistence.postgres.entity.BorrowerEntity;

@Component
public class BorrowerMapper {

    public BorrowerEntity toEntity(Borrower borrower) {
        return new BorrowerEntity(
                borrower.getId(),
                borrower.getName(),
                borrower.getEmail()
        );
    }

    public Borrower toDomain(BorrowerEntity entity) {
        return new Borrower(
                entity.getId(),
                entity.getName(),
                entity.getEmail()
        );
    }
}