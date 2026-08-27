package com.assessment.library_api.domain.model;

import java.util.UUID;

public class Borrower {

    private final UUID id;
    private final String name;
    private final String email;

    public Borrower(
            UUID id,
            String name,
            String email
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}