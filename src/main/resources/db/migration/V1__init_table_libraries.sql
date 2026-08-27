-- Baseline migration, add tables here as entities are created.
CREATE TABLE borrowers (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE books (
    id UUID PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE borrowings (
    id UUID PRIMARY KEY,
    borrower_id UUID NOT NULL,
    book_id UUID NOT NULL,
    borrowed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    returned_at TIMESTAMP NULL,

    CONSTRAINT fk_borrowings_borrower
        FOREIGN KEY (borrower_id)
        REFERENCES borrowers(id),

    CONSTRAINT fk_borrowings_book
        FOREIGN KEY (book_id)
        REFERENCES books(id)
);

-- set index
CREATE INDEX idx_borrowings_borrower_id
    ON borrowings(borrower_id);

CREATE INDEX idx_borrowings_book_id
    ON borrowings(book_id);

CREATE UNIQUE INDEX idx_one_active_borrowing_per_book
    ON borrowings(book_id)
    WHERE returned_at IS NULL;