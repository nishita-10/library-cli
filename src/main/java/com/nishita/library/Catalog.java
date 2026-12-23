package com.nishita.library;

import java.util.List;
import java.util.Optional;

public interface Catalog {
    void add(Book book);

    Optional<Book> find(String isbn);

    List<Book> search(String text);

    List<Book> all();
}
