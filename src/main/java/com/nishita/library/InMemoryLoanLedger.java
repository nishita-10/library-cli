package com.nishita.library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryLoanLedger implements LoanLedger {
    private final Map<String, List<Loan>> openLoansByIsbn = new HashMap<>();
    private final List<Loan> closedLoans = new ArrayList<>();

    @Override
    public Loan issue(String isbn, String memberId, LocalDate issueDate) {
        Loan loan = Loan.issue(isbn, memberId, issueDate);
        openLoansByIsbn.computeIfAbsent(loan.getIsbn(), k -> new ArrayList<>()).add(loan);
        return loan;
    }

    @Override
    public Optional<Loan> markReturned(String isbn, String memberId, LocalDate returnDate) {
        if (returnDate == null) {
            throw new IllegalArgumentException("returnDate must not be null");
        }
        if (isbn == null || memberId == null) {
            return Optional.empty();
        }
        List<Loan> openForIsbn = openLoansByIsbn.get(isbn);
        if (openForIsbn == null) {
            return Optional.empty();
        }
        int openIndex = -1;
        for (int i = 0; i < openForIsbn.size(); i++) {
            if (openForIsbn.get(i).getMemberId().equals(memberId)) {
                openIndex = i;
                break;
            }
        }
        if (openIndex == -1) {
            return Optional.empty();
        }
        Loan openLoan = openForIsbn.get(openIndex);
        Loan closedLoan = openLoan.markReturned(returnDate);
        openForIsbn.remove(openIndex);
        if (openForIsbn.isEmpty()) {
            openLoansByIsbn.remove(isbn);
        }
        closedLoans.add(closedLoan);
        return Optional.of(closedLoan);
    }

    @Override
    public int openLoanCount(String isbn) {
        if (isbn == null) {
            return 0;
        }
        List<Loan> openForIsbn = openLoansByIsbn.get(isbn);
        return openForIsbn == null ? 0 : openForIsbn.size();
    }

    @Override
    public List<Loan> loansFor(String memberId) {
        if (memberId == null) {
            return List.of();
        }
        List<Loan> result = new ArrayList<>();
        for (List<Loan> openForIsbn : openLoansByIsbn.values()) {
            for (Loan loan : openForIsbn) {
                if (loan.getMemberId().equals(memberId)) {
                    result.add(loan);
                }
            }
        }
        for (Loan loan : closedLoans) {
            if (loan.getMemberId().equals(memberId)) {
                result.add(loan);
            }
        }
        return List.copyOf(result);
    }

    @Override
    public List<Loan> overdue(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("today must not be null");
        }
        List<Loan> result = new ArrayList<>();
        for (List<Loan> openForIsbn : openLoansByIsbn.values()) {
            for (Loan loan : openForIsbn) {
                if (loan.isOverdue(today)) {
                    result.add(loan);
                }
            }
        }
        return List.copyOf(result);
    }
}
