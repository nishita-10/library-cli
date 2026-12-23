package com.nishita.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryCatalogTest {
    private Catalog catalog;

    @BeforeEach
    void setUp() {
        catalog = new InMemoryCatalog();
    }

    @Test
    void emptyCatalogReturnsNoBooks() {
        assertTrue(catalog.all().isEmpty());
    }

    @Test
    void addThenFindReturnsBook() {
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2);
        catalog.add(book);

        assertEquals(Optional.of(book), catalog.find("978-0134685991"));
    }

    @Test
    void findUnknownIsbnReturnsEmpty() {
        assertTrue(catalog.find("000-0000000000").isEmpty());
    }

    @Test
    void findNullIsbnReturnsEmpty() {
        assertTrue(catalog.find(null).isEmpty());
    }

    @Test
    void addDuplicateIsbnThrowsIllegalArgumentException() {
        catalog.add(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2));

        assertThrows(IllegalArgumentException.class, () ->
                catalog.add(new Book("978-0134685991", "Different Title", "Other Author", 1)));
    }

    @Test
    void addNullBookThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> catalog.add(null));
    }

    @Test
    void searchMatchesTitleAndAuthorIgnoringCase() {
        Book effectiveJava = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2);
        Book javaConcurrency = new Book("978-0321349606", "Java Concurrency in Practice", "Brian Goetz", 1);
        Book cleanCode = new Book("978-0132350884", "Clean Code", "Robert Martin", 3);
        catalog.add(effectiveJava);
        catalog.add(javaConcurrency);
        catalog.add(cleanCode);

        assertEquals(List.of(effectiveJava, javaConcurrency), catalog.search("jAvA"));
    }

    @Test
    void searchDoesNotMatchIsbn() {
        catalog.add(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2));

        assertTrue(catalog.search("978-0134685991").isEmpty());
    }

    @Test
    void searchBlankReturnsEmptyList() {
        catalog.add(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2));

        assertTrue(catalog.search("   ").isEmpty());
    }

    @Test
    void allPreservesInsertionOrder() {
        Book first = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2);
        Book second = new Book("978-0132350884", "Clean Code", "Robert Martin", 3);
        catalog.add(first);
        catalog.add(second);

        assertEquals(List.of(first, second), catalog.all());
    }

    @Test
    void allReturnsUnmodifiableList() {
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2);
        catalog.add(book);

        List<Book> books = catalog.all();

        assertThrows(UnsupportedOperationException.class, () -> books.add(book));
    }

    @Test
    void searchReturnsUnmodifiableList() {
        catalog.add(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2));

        List<Book> results = catalog.search("Java");

        assertThrows(UnsupportedOperationException.class, results::clear);
    }
}
