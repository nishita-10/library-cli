package com.nishita.library;

public final class Book {
    private final String isbn;
    private final String title;
    private final String author;
    private final int totalCopies;

    public Book(String isbn, String title, String author, int totalCopies) {
        this.isbn = requireNonBlank(isbn, "isbn");
        this.title = requireNonBlank(title, "title");
        this.author = requireNonBlank(author, "author");
        if (totalCopies <= 0) {
            throw new IllegalArgumentException("totalCopies must be greater than 0");
        }
        this.totalCopies = totalCopies;
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value;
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

    public int getTotalCopies() {
        return totalCopies;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book other)) {
            return false;
        }
        return isbn.equals(other.isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }

    @Override
    public String toString() {
        return "Book{isbn='" + isbn + "', title='" + title + "', author='" + author
                + "', totalCopies=" + totalCopies + "}";
    }
}
