package com.nishita.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryServiceTest {
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-23T00:00:00Z"), ZoneOffset.UTC);

    private LibraryService service;

    @BeforeEach
    void setUp() {
        Catalog catalog = new InMemoryCatalog();
        LoanLedger ledger = new InMemoryLoanLedger();
        MemberRegistry members = new InMemoryMemberRegistry();
        service = new LibraryService(catalog, ledger, members, FIXED_CLOCK);

        service.registerMember(new Member("M1", "Nishita"));
        service.registerMember(new Member("M2", "Aarav"));
        service.addBook(new Book("ISBN-1", "Effective Java", "Joshua Bloch", 1));
        service.addBook(new Book("ISBN-2", "Clean Code", "Robert Martin", 2));
        service.addBook(new Book("ISBN-3", "Designing Data-Intensive Applications", "Martin Kleppmann", 2));
        service.addBook(new Book("ISBN-4", "Introduction to Algorithms", "CLRS", 2));
    }

    @Test
    void issueAndReturnHappyPathLeavesZeroOpenLoans() {
        Loan issued = service.issue("ISBN-1", "M1");

        assertTrue(issued.isOpen());
        assertEquals(0, service.freeCopies("ISBN-1"));
        assertEquals(1, service.openLoansFor("M1").size());

        Loan returned = service.returnBook("ISBN-1", "M1");

        assertFalse(returned.isOpen());
        assertEquals(1, service.freeCopies("ISBN-1"));
        assertTrue(service.openLoansFor("M1").isEmpty());
    }

    @Test
    void issueThrowsMemberNotFoundWhenMemberDoesNotExist() {
        assertThrows(MemberNotFoundException.class, () -> service.issue("ISBN-1", "M999"));
    }

    @Test
    void issueThrowsBookNotFoundWhenBookDoesNotExist() {
        assertThrows(BookNotFoundException.class, () -> service.issue("ISBN-UNKNOWN", "M1"));
    }

    @Test
    void issueThrowsBookNotAvailableWhenAllCopiesAreOut() {
        service.issue("ISBN-1", "M1");

        assertThrows(BookNotAvailableException.class, () -> service.issue("ISBN-1", "M2"));
    }

    @Test
    void issueThrowsLoanLimitExceededWhenMemberAlreadyHoldsThreeBooks() {
        service.issue("ISBN-1", "M1");
        service.issue("ISBN-2", "M1");
        service.issue("ISBN-3", "M1");

        assertThrows(LoanLimitExceededException.class, () -> service.issue("ISBN-4", "M1"));
    }

    @Test
    void returnThrowsLoanNotFoundWhenNoOpenLoanExists() {
        assertThrows(LoanNotFoundException.class, () -> service.returnBook("ISBN-1", "M1"));
    }
}