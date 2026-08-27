package com.assessment.library_api.domain.port.in;

import com.assessment.library_api.domain.model.Borrower;

public interface BorrowerUseCase {

    Borrower register(String name,String email);

}