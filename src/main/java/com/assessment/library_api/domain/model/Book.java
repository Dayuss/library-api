package com.assessment.library_api.domain.model;

import java.util.UUID;

public class Book {

    private final UUID id;
    private final String isbn;
    private final String title;
    private final String author;

    public Book(
            UUID id,
            String isbn,
            String title,
            String author
    ) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
    }

    public UUID getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }
}