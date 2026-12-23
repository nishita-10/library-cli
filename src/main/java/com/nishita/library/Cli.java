package com.nishita.library;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Cli {
    private final LibraryService service;
    private final Scanner in;
    private final PrintStream out;

    public Cli(LibraryService service, Scanner in, PrintStream out) {
        if (service == null) {
            throw new IllegalArgumentException("service must not be null");
        }
        if (in == null) {
            throw new IllegalArgumentException("in must not be null");
        }
        if (out == null) {
            throw new IllegalArgumentException("out must not be null");
        }
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            if (!in.hasNextLine()) {
                break;
            }
            String line = in.nextLine().strip();
            if (line.isEmpty()) {
                continue;
            }
            if (!executeLine(line)) {
                break;
            }
        }
    }

    private boolean executeLine(String line) {
        String[] parts = line.split("\\s+", 2);
        String command = parts[0].toLowerCase(Locale.ROOT);
        String args = parts.length > 1 ? parts[1].strip() : "";

        try {
            switch (command) {
                case "help" -> printHelp();
                case "register" -> handleRegister(args);
                case "add" -> handleAdd(args);
                case "list" -> handleList();
                case "search" -> handleSearch(args);
                case "issue" -> handleIssue(args);
                case "return" -> handleReturn(args);
                case "loans" -> handleLoans(args);
                case "exit" -> {
                    return false;
                }
                default -> out.println("Unknown command. Type 'help' for available commands.");
            }
        } catch (MemberNotFoundException e) {
            out.println("Member not found.");
        } catch (BookNotFoundException e) {
            out.println("Book not found.");
        } catch (BookNotAvailableException e) {
            out.println("No copies of that book are free.");
        } catch (LoanLimitExceededException e) {
            out.println("Member has already reached the maximum of "
                    + LibraryService.MAX_OPEN_LOANS_PER_MEMBER + " open loans.");
        } catch (LoanNotFoundException e) {
            out.println("No open loan found for that member and book.");
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage() != null ? e.getMessage() : "Invalid input.");
        }
        return true;
    }

    private void handleRegister(String args) {
        String[] fields = parseBarFields(args, 2, "Usage: register id|name");
        if (fields == null) {
            return;
        }
        service.registerMember(new Member(fields[0], fields[1]));
        out.println("Registered member " + fields[0] + " (" + fields[1] + ").");
    }

    private void handleAdd(String args) {
        String[] fields = parseBarFields(args, 4, "Usage: add isbn|title|author|copies");
        if (fields == null) {
            return;
        }
        int copies;
        try {
            copies = Integer.parseInt(fields[3]);
        } catch (NumberFormatException e) {
            out.println("Copies must be a whole number.");
            return;
        }
        Book book = new Book(fields[0], fields[1], fields[2], copies);
        service.addBook(book);
        out.println("Added \"" + book.getTitle() + "\" (" + book.getTotalCopies() + " copies).");
    }

    private void handleList() {
        List<Book> books = service.listBooks();
        if (books.isEmpty()) {
            out.println("No books in catalog.");
            return;
        }
        for (Book book : books) {
            int free = service.freeCopies(book.getIsbn());
            out.println(book.getIsbn() + " | " + book.getTitle() + " by " + book.getAuthor()
                    + " (" + free + " of " + book.getTotalCopies() + " free)");
        }
    }

    private void handleSearch(String args) {
        if (args.isEmpty()) {
            out.println("Usage: search text");
            return;
        }
        List<Book> matches = service.searchBooks(args);
        if (matches.isEmpty()) {
            out.println("No matching books found.");
            return;
        }
        for (Book book : matches) {
            int free = service.freeCopies(book.getIsbn());
            out.println(book.getIsbn() + " | " + book.getTitle() + " by " + book.getAuthor()
                    + " (" + free + " of " + book.getTotalCopies() + " free)");
        }
    }

    private void handleIssue(String args) {
        String[] tokens = args.split("\\s+");
        if (args.isEmpty() || tokens.length != 2) {
            out.println("Usage: issue isbn memberId");
            return;
        }
        Loan loan = service.issue(tokens[0], tokens[1]);
        out.println("Issued " + loan.getIsbn() + " to " + loan.getMemberId()
                + " (due " + loan.getDueDate() + ").");
    }

    private void handleReturn(String args) {
        String[] tokens = args.split("\\s+");
        if (args.isEmpty() || tokens.length != 2) {
            out.println("Usage: return isbn memberId");
            return;
        }
        Loan loan = service.returnBook(tokens[0], tokens[1]);
        out.println("Returned " + loan.getIsbn() + " from " + loan.getMemberId() + ".");
    }

    private void handleLoans(String args) {
        String[] tokens = args.split("\\s+");
        if (args.isEmpty() || tokens.length != 1) {
            out.println("Usage: loans memberId");
            return;
        }
        List<Loan> openLoans = service.openLoansFor(tokens[0]);
        if (openLoans.isEmpty()) {
            out.println("No open loans for " + tokens[0] + ".");
            return;
        }
        LocalDate today = service.today();
        for (Loan loan : openLoans) {
            String status = loan.isOverdue(today) ? " OVERDUE" : "";
            out.println(loan.getIsbn() + " | due " + loan.getDueDate() + status);
        }
    }

    private String[] parseBarFields(String args, int expectedCount, String usage) {
        if (args.isEmpty()) {
            out.println(usage);
            return null;
        }
        String[] raw = args.split("\\|", -1);
        if (raw.length != expectedCount) {
            out.println(usage);
            return null;
        }
        String[] trimmed = new String[expectedCount];
        for (int i = 0; i < expectedCount; i++) {
            trimmed[i] = raw[i].strip();
            if (trimmed[i].isEmpty()) {
                out.println(usage);
                return null;
            }
        }
        return trimmed;
    }

    private void printHelp() {
        out.println("Commands:");
        out.println("  register id|name");
        out.println("  add isbn|title|author|copies");
        out.println("  list");
        out.println("  search text");
        out.println("  issue isbn memberId");
        out.println("  return isbn memberId");
        out.println("  loans memberId");
        out.println("  help");
        out.println("  exit");
    }
}