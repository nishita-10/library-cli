package com.nishita.library;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryCatalogTest {

    @Test
    void addThenFindReturnsBook() {
        Catalog catalog = new InMemoryCatalog();
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2);

        catalog.add(book);

        assertEquals(Optional.of(book), catalog.find("978-0134685991"));
    }

    @Test
    void findUnknownIsbnReturnsEmpty() {
        Catalog catalog = new InMemoryCatalog();

        assertTrue(catalog.find("000-0000000000").isEmpty());
    }

    @Test
    void searchMatchesTitleOrAuthorIgnoringCase() {
        Catalog catalog = new InMemoryCatalog();
        Book effectiveJava = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2);
        Book javaConcurrency = new Book("978-0321349606", "Java Concurrency in Practice", "Brian Goetz", 1);
        Book cleanCode = new Book("978-0132350884", "Clean Code", "Robert Martin", 3);

        catalog.add(effectiveJava);
        catalog.add(javaConcurrency);
        catalog.add(cleanCode);

        List<Book> results = catalog.search("jAvA");

        assertEquals(List.of(effectiveJava, javaConcurrency), results);
    }

    @Test
    void addDuplicateIsbnThrowsException() {
        Catalog catalog = new InMemoryCatalog();
        catalog.add(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2));

        assertThrows(IllegalArgumentException.class, () ->
                catalog.add(new Book("978-0134685991", "Different Title", "Other Author", 1)));
    }

    @Test
    void addNullBookThrowsIllegalArgumentException() {
        Catalog catalog = new InMemoryCatalog();

        assertThrows(IllegalArgumentException.class, () -> catalog.add(null));
    }

    @Test
    void findNullReturnsEmpty() {
        Catalog catalog = new InMemoryCatalog();

        assertTrue(catalog.find(null).isEmpty());
    }

    @Test
    void searchNullOrBlankReturnsEmptyList() {
        Catalog catalog = new InMemoryCatalog();
        catalog.add(new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2));

        assertEquals(List.of(), catalog.search(null));
        assertEquals(List.of(), catalog.search("   "));
    }

    @Test
    void allReturnsBooksInInsertionOrderAndIsUnmodifiable() {
        Catalog catalog = new InMemoryCatalog();
        Book first = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2);
        Book second = new Book("978-0132350884", "Clean Code", "Robert Martin", 3);
        catalog.add(first);
        catalog.add(second);

        List<Book> books = catalog.all();

        assertEquals(List.of(first, second), books);
        assertThrows(UnsupportedOperationException.class, () -> books.add(first));
    }

    @Test
    void searchResultIsUnmodifiable() {
        Catalog catalog = new InMemoryCatalog();
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 2);
        catalog.add(book);

        List<Book> results = catalog.search("Java");

        assertThrows(UnsupportedOperationException.class, () -> results.clear());
    }
}