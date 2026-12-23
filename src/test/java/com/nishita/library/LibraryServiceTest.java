package com.nishita.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryServiceTest {
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-23T00:00:00Z"), ZoneOffset.UTC);

    private LoanLedger ledger;
    private LibraryService service;

    @BeforeEach
    void setUp() {
        Catalog catalog = new InMemoryCatalog();
        ledger = new InMemoryLoanLedger();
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
    void issueReducesFreeCopiesByOne() {
        service.issue("ISBN-1", "M1");

        assertEquals(0, service.freeCopies("ISBN-1"));
    }

    @Test
    void issueSetsDueDateFourteenDaysFromClock() {
        Loan loan = service.issue("ISBN-1", "M1");

        assertEquals(LocalDate.of(2027, 1, 6), loan.getDueDate());
    }

    @Test
    void returnBookRestoresFreeCopies() {
        service.issue("ISBN-1", "M1");

        service.returnBook("ISBN-1", "M1");

        assertEquals(1, service.freeCopies("ISBN-1"));
    }

    @Test
    void returnBookLeavesMemberWithZeroOpenLoans() {
        service.issue("ISBN-1", "M1");

        service.returnBook("ISBN-1", "M1");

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
    void issueThrowsBookNotAvailableWhenLastCopyIsOut() {
        service.issue("ISBN-1", "M1");

        assertThrows(BookNotAvailableException.class, () -> service.issue("ISBN-1", "M2"));
    }

    @Test
    void issueThrowsLoanLimitExceededOnFourthBook() {
        service.issue("ISBN-1", "M1");
        service.issue("ISBN-2", "M1");
        service.issue("ISBN-3", "M1");

        assertThrows(LoanLimitExceededException.class, () -> service.issue("ISBN-4", "M1"));
    }

    @Test
    void memberCanBorrowAgainAfterReturningABook() {
        service.issue("ISBN-1", "M1");
        service.issue("ISBN-2", "M1");
        service.issue("ISBN-3", "M1");
        service.returnBook("ISBN-1", "M1");

        service.issue("ISBN-4", "M1");

        assertEquals(3, service.openLoansFor("M1").size());
    }

    @Test
    void returnThrowsLoanNotFoundWhenNoOpenLoanExists() {
        assertThrows(LoanNotFoundException.class, () -> service.returnBook("ISBN-1", "M1"));
    }

    @Test
    void returnThrowsLoanNotFoundWhenReturningSameLoanTwice() {
        service.issue("ISBN-1", "M1");
        service.returnBook("ISBN-1", "M1");

        assertThrows(LoanNotFoundException.class, () -> service.returnBook("ISBN-1", "M1"));
    }

    @Test
    void issueChecksMemberBeforeBookWhenBothAreMissing() {
        assertThrows(MemberNotFoundException.class, () -> service.issue("ISBN-UNKNOWN", "M999"));
    }

    @Test
    void issueChecksAvailabilityBeforeLoanLimitWhenBothFail() {
        service.issue("ISBN-2", "M1");
        service.issue("ISBN-3", "M1");
        service.issue("ISBN-4", "M1");
        service.issue("ISBN-1", "M2");

        assertThrows(BookNotAvailableException.class, () -> service.issue("ISBN-1", "M1"));
    }

    @Test
    void openLoansForUnknownMemberThrowsMemberNotFound() {
        assertThrows(MemberNotFoundException.class, () -> service.openLoansFor("M999"));
    }

    @Test
    void freeCopiesForUnknownBookThrowsBookNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.freeCopies("ISBN-UNKNOWN"));
    }

    @Test
    void overdueLoansReturnsOnlyOpenLoansPastDueDate() {
        assertTrue(service.overdueLoans().isEmpty());

        ledger.issue("ISBN-1", "M1", LocalDate.of(2026, 12, 1));
        service.issue("ISBN-2", "M2");

        List<Loan> overdue = service.overdueLoans();
        assertEquals(1, overdue.size());
        assertEquals("ISBN-1", overdue.get(0).getIsbn());
        assertEquals("M1", overdue.get(0).getMemberId());
        assertEquals(LocalDate.of(2026, 12, 15), overdue.get(0).getDueDate());

        service.returnBook("ISBN-1", "M1");
        assertTrue(service.overdueLoans().isEmpty());
    }
}
