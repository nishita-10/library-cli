package com.nishita.library;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LibraryService {
    public static final int MAX_OPEN_LOANS_PER_MEMBER = 3;

    private final Catalog catalog;
    private final LoanLedger ledger;
    private final MemberRegistry members;
    private final Clock clock;

    public LibraryService(Catalog catalog, LoanLedger ledger, MemberRegistry members) {
        this(catalog, ledger, members, Clock.systemDefaultZone());
    }

    public LibraryService(Catalog catalog, LoanLedger ledger, MemberRegistry members, Clock clock) {
        if (catalog == null) {
            throw new IllegalArgumentException("catalog must not be null");
        }
        if (ledger == null) {
            throw new IllegalArgumentException("ledger must not be null");
        }
        if (members == null) {
            throw new IllegalArgumentException("members must not be null");
        }
        if (clock == null) {
            throw new IllegalArgumentException("clock must not be null");
        }
        this.catalog = catalog;
        this.ledger = ledger;
        this.members = members;
        this.clock = clock;
    }

    public void addBook(Book book) {
        catalog.add(book);
    }

    public void registerMember(Member member) {
        members.add(member);
    }

    public List<Book> listBooks() {
        return catalog.all();
    }

    public List<Book> searchBooks(String text) {
        return catalog.search(text);
    }

    public Optional<Book> findBook(String isbn) {
        return catalog.find(isbn);
    }

    public int freeCopies(String isbn) {
        Book book = catalog.find(isbn).orElseThrow(BookNotFoundException::new);
        return book.getTotalCopies() - ledger.openLoanCount(isbn);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public Loan issue(String isbn, String memberId) {
        if (members.find(memberId).isEmpty()) {
            throw new MemberNotFoundException();
        }
        Book book = catalog.find(isbn).orElseThrow(BookNotFoundException::new);
        int free = book.getTotalCopies() - ledger.openLoanCount(isbn);
        if (free <= 0) {
            throw new BookNotAvailableException();
        }
        if (openLoansForMemberCount(memberId) >= MAX_OPEN_LOANS_PER_MEMBER) {
            throw new LoanLimitExceededException();
        }
        return ledger.issue(isbn, memberId, today());
    }

    public Loan returnBook(String isbn, String memberId) {
        return ledger.markReturned(isbn, memberId, today())
                .orElseThrow(LoanNotFoundException::new);
    }

    public List<Loan> openLoansFor(String memberId) {
        if (members.find(memberId).isEmpty()) {
            throw new MemberNotFoundException();
        }
        List<Loan> result = new ArrayList<>();
        for (Loan loan : ledger.loansFor(memberId)) {
            if (loan.isOpen()) {
                result.add(loan);
            }
        }
        return List.copyOf(result);
    }

    private int openLoansForMemberCount(String memberId) {
        int count = 0;
        for (Loan loan : ledger.loansFor(memberId)) {
            if (loan.isOpen()) {
                count++;
            }
        }
        return count;
    }
}