package com.nishita.library;

import java.time.LocalDate;

public final class Loan {
    public static final int LOAN_PERIOD_DAYS = 14;

    private final String isbn;
    private final String memberId;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final LocalDate returnedDate;

    private Loan(String isbn, String memberId, LocalDate issueDate, LocalDate dueDate, LocalDate returnedDate) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("isbn must not be blank");
        }
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("memberId must not be blank");
        }
        if (issueDate == null) {
            throw new IllegalArgumentException("issueDate must not be null");
        }
        if (dueDate == null || dueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("dueDate must not be before issueDate");
        }
        if (returnedDate != null && returnedDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("returnedDate must not be before issueDate");
        }
        this.isbn = isbn;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnedDate = returnedDate;
    }

    public static Loan issue(String isbn, String memberId, LocalDate issueDate) {
        if (issueDate == null) {
            throw new IllegalArgumentException("issueDate must not be null");
        }
        return new Loan(isbn, memberId, issueDate, issueDate.plusDays(LOAN_PERIOD_DAYS), null);
    }

    public Loan markReturned(LocalDate returnDate) {
        if (!isOpen()) {
            throw new IllegalStateException("Loan is already returned");
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("returnDate must not be null");
        }
        if (returnDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("returnDate must not be before issueDate");
        }
        return new Loan(isbn, memberId, issueDate, dueDate, returnDate);
    }

    public String getIsbn() {
        return isbn;
    }

    public String getMemberId() {
        return memberId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnedDate() {
        return returnedDate;
    }

    public boolean isOpen() {
        return returnedDate == null;
    }

    public boolean isOverdue(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("today must not be null");
        }
        return isOpen() && dueDate.isBefore(today);
    }

    @Override
    public String toString() {
        return "Loan{isbn='" + isbn + "', memberId='" + memberId
                + "', issueDate=" + issueDate
                + ", dueDate=" + dueDate
                + ", returnedDate=" + returnedDate + "}";
    }
}
