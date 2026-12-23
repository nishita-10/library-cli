package com.nishita.library;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryLoanLedgerTest {

    @Test
    void issueTwoReturnOneLeavesOneOpenAndKeepsFullHistory() {
        LoanLedger ledger = new InMemoryLoanLedger();
        LocalDate today = LocalDate.of(2026, 12, 23);

        ledger.issue("978-0134685991", "M1", today);
        ledger.issue("978-0132350884", "M1", today);

        Optional<Loan> returned = ledger.markReturned("978-0134685991", "M1", today);

        assertTrue(returned.isPresent());
        assertFalse(returned.get().isOpen());
        assertEquals(1, ledger.openLoans().size());
        assertEquals("978-0132350884", ledger.openLoans().get(0).getIsbn());
        assertEquals(2, ledger.loansFor("M1").size());
        assertTrue(ledger.overdue(today).isEmpty());
    }

    @Test
    void dueDateIsFourteenDaysAndOverdueStartsDayAfterDueDate() {
        LoanLedger ledger = new InMemoryLoanLedger();
        LocalDate issueDate = LocalDate.of(2026, 12, 1);

        Loan loan = ledger.issue("978-0134685991", "M1", issueDate);

        LocalDate expectedDueDate = LocalDate.of(2026, 12, 15);
        assertEquals(expectedDueDate, loan.getDueDate());
        assertTrue(ledger.overdue(expectedDueDate).isEmpty());
        assertEquals(1, ledger.overdue(expectedDueDate.plusDays(1)).size());

        ledger.markReturned("978-0134685991", "M1", expectedDueDate.plusDays(2));
        assertTrue(ledger.overdue(expectedDueDate.plusDays(3)).isEmpty());
    }

    @Test
    void openLoanCountTracksActiveCopiesPerIsbn() {
        LoanLedger ledger = new InMemoryLoanLedger();
        LocalDate today = LocalDate.of(2026, 12, 23);

        assertEquals(0, ledger.openLoanCount("978-0134685991"));

        ledger.issue("978-0134685991", "M1", today);
        ledger.issue("978-0134685991", "M2", today);
        assertEquals(2, ledger.openLoanCount("978-0134685991"));

        ledger.markReturned("978-0134685991", "M1", today);
        assertEquals(1, ledger.openLoanCount("978-0134685991"));
    }

    @Test
    void markReturnedForMissingLoanReturnsEmpty() {
        LoanLedger ledger = new InMemoryLoanLedger();
        LocalDate today = LocalDate.of(2026, 12, 23);

        assertTrue(ledger.markReturned("978-0134685991", "M1", today).isEmpty());
    }

    @Test
    void returnedListsAreUnmodifiable() {
        LoanLedger ledger = new InMemoryLoanLedger();
        LocalDate issueDate = LocalDate.of(2026, 12, 1);
        ledger.issue("978-0134685991", "M1", issueDate);

        List<Loan> open = ledger.openLoans();
        List<Loan> history = ledger.loansFor("M1");
        List<Loan> late = ledger.overdue(LocalDate.of(2026, 12, 20));

        assertThrows(UnsupportedOperationException.class, open::clear);
        assertThrows(UnsupportedOperationException.class, history::clear);
        assertThrows(UnsupportedOperationException.class, late::clear);
    }
}