package com.nishita.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookMemberRegistryTest {
    private MemberRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new InMemoryMemberRegistry();
    }

    @Test
    void bookRejectsNullOrBlankStrings() {
        assertThrows(IllegalArgumentException.class, () -> new Book(null, "Title", "Author", 1));
        assertThrows(IllegalArgumentException.class, () -> new Book("   ", "Title", "Author", 1));
        assertThrows(IllegalArgumentException.class, () -> new Book("ISBN-1", null, "Author", 1));
        assertThrows(IllegalArgumentException.class, () -> new Book("ISBN-1", "", "Author", 1));
        assertThrows(IllegalArgumentException.class, () -> new Book("ISBN-1", "Title", null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Book("ISBN-1", "Title", "\t ", 1));
    }

    @Test
    void bookRejectsNonPositiveTotalCopies() {
        assertThrows(IllegalArgumentException.class, () -> new Book("ISBN-1", "Title", "Author", 0));
        assertThrows(IllegalArgumentException.class, () -> new Book("ISBN-1", "Title", "Author", -3));
    }

    @Test
    void bookEqualsAndHashCodeUseOnlyIsbn() {
        Book first = new Book("ISBN-1", "Effective Java", "Joshua Bloch", 1);
        Book sameIsbn = new Book("ISBN-1", "Different Title", "Other Author", 5);
        Book differentIsbn = new Book("ISBN-2", "Effective Java", "Joshua Bloch", 1);

        assertEquals(first, sameIsbn);
        assertEquals(first.hashCode(), sameIsbn.hashCode());
        assertNotEquals(first, differentIsbn);
        assertNotEquals(null, first);
        assertNotEquals("ISBN-1", first);
    }

    @Test
    void memberRejectsNullOrBlankStrings() {
        assertThrows(IllegalArgumentException.class, () -> new Member(null, "Nishita"));
        assertThrows(IllegalArgumentException.class, () -> new Member("  ", "Nishita"));
        assertThrows(IllegalArgumentException.class, () -> new Member("M1", null));
        assertThrows(IllegalArgumentException.class, () -> new Member("M1", "\n\t"));
    }

    @Test
    void memberEqualsAndHashCodeUseOnlyId() {
        Member first = new Member("M1", "Nishita");
        Member sameId = new Member("M1", "Different Name");
        Member differentId = new Member("M2", "Nishita");

        assertEquals(first, sameId);
        assertEquals(first.hashCode(), sameId.hashCode());
        assertNotEquals(first, differentId);
        assertNotEquals(null, first);
        assertNotEquals("M1", first);
    }

    @Test
    void registryAddThenFindReturnsMember() {
        Member member = new Member("M1", "Nishita");
        registry.add(member);

        assertEquals(Optional.of(member), registry.find("M1"));
    }

    @Test
    void registryFindUnknownOrNullReturnsEmpty() {
        assertTrue(registry.find("M999").isEmpty());
        assertTrue(registry.find(null).isEmpty());
    }

    @Test
    void registryRejectsNullMember() {
        assertThrows(IllegalArgumentException.class, () -> registry.add(null));
    }

    @Test
    void registryRejectsDuplicateMemberId() {
        registry.add(new Member("M1", "Nishita"));

        assertThrows(IllegalArgumentException.class, () -> registry.add(new Member("M1", "Aarav")));
    }
}
