package com.nishita.library;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanLedger {
    Loan issue(String isbn, String memberId, LocalDate issueDate);

    Optional<Loan> markReturned(String isbn, String memberId, LocalDate returnDate);

    int openLoanCount(String isbn);

    List<Loan> loansFor(String memberId);

    List<Loan> overdue(LocalDate today);
}
