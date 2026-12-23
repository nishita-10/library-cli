package com.nishita.library;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryCatalog implements Catalog {
    private final Map<String, Book> booksByIsbn = new HashMap<>();
    private final List<Book> orderedBooks = new ArrayList<>();

    @Override
    public void add(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("book must not be null");
        }
        if (booksByIsbn.containsKey(book.getIsbn())) {
            throw new IllegalArgumentException("Duplicate ISBN: " + book.getIsbn());
        }
        booksByIsbn.put(book.getIsbn(), book);
        orderedBooks.add(book);
    }

    @Override
    public Optional<Book> find(String isbn) {
        if (isbn == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(booksByIsbn.get(isbn));
    }

    @Override
    public List<Book> search(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String needle = text.strip().toLowerCase(Locale.ROOT);
        List<Book> matches = new ArrayList<>();
        for (Book book : orderedBooks) {
            String title = book.getTitle().toLowerCase(Locale.ROOT);
            String author = book.getAuthor().toLowerCase(Locale.ROOT);
            if (title.contains(needle) || author.contains(needle)) {
                matches.add(book);
            }
        }
        return List.copyOf(matches);
    }

    @Override
    public List<Book> all() {
        return List.copyOf(orderedBooks);
    }
}
