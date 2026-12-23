package com.nishita.library;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliTest {
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-23T00:00:00Z"), ZoneOffset.UTC);

    @Test
    void validCommandFlowExercisesAllCommands() {
        String output = runCli("""
                help
                register M1|Nishita
                add ISBN-1|Effective Java|Joshua Bloch|1
                add ISBN-2|Clean Code|Robert Martin|2
                list
                search java
                issue ISBN-1 M1
                loans M1
                return ISBN-1 M1
                loans M1
                exit
                """);

        assertTrue(output.contains("Commands:"));
        assertTrue(output.contains("  overdue"));
        assertTrue(output.contains("Registered member M1 (Nishita)."));
        assertTrue(output.contains("Added \"Effective Java\" (1 copy)."));
        assertTrue(output.contains("Added \"Clean Code\" (2 copies)."));
        assertTrue(output.contains("ISBN-1 | Effective Java by Joshua Bloch (1 of 1 free)"));
        assertTrue(output.contains("ISBN-2 | Clean Code by Robert Martin (2 of 2 free)"));
        assertTrue(output.contains("Issued ISBN-1 to M1 (due 2027-01-06)."));
        assertTrue(output.contains("ISBN-1 | due 2027-01-06"));
        assertTrue(output.contains("Returned ISBN-1 from M1."));
        assertTrue(output.contains("No open loans for M1."));
    }

    @Test
    void registerRejectsWhitespaceInsideMemberId() {
        String output = runCli("""
                register M 1|Alice
                register M\u00A01|Alice
                exit
                """);

        assertEquals(2, countOccurrences(output, "Member ID cannot contain whitespace."));
        assertFalse(output.contains("Registered member"));
    }

    @Test
    void addRejectsWhitespaceInsideIsbn() {
        String output = runCli("""
                add 978 0134685991|Title|Author|2
                add 978\u00A00134685991|Title|Author|2
                exit
                """);

        assertEquals(2, countOccurrences(output, "ISBN cannot contain whitespace."));
        assertFalse(output.contains("Added "));
    }

    @Test
    void unicodeWhitespaceSplitsCommandsAndArguments() {
        String output = runCli("""
                register M1|Nishita
                add ISBN-1|Effective Java|Joshua Bloch|1
                issue\u00A0ISBN-1\u00A0M1
                loans\u00A0M1
                return\u00A0ISBN-1\u00A0M1
                exit
                """);

        assertTrue(output.contains("Issued ISBN-1 to M1 (due 2027-01-06)."));
        assertTrue(output.contains("ISBN-1 | due 2027-01-06"));
        assertTrue(output.contains("Returned ISBN-1 from M1."));
    }

    @Test
    void extraArgumentsOnHelpListAndExitPrintUsageAndDoNotExit() {
        String output = runCli("""
                help extra
                list extra
                exit now
                register M1|Nishita
                exit
                """);

        assertTrue(output.contains("Usage: help"));
        assertTrue(output.contains("Usage: list"));
        assertTrue(output.contains("Usage: exit"));
        assertTrue(output.contains("Registered member M1 (Nishita)."));
    }

    @Test
    void runExitsCleanlyOnEof() {
        String output = runCli("");

        assertEquals("> ", output);
    }

    @Test
    void displaysOverdueStatusForOpenLoanPastDueDate() {
        Catalog catalog = new InMemoryCatalog();
        LoanLedger ledger = new InMemoryLoanLedger();
        MemberRegistry members = new InMemoryMemberRegistry();
        members.add(new Member("M1", "Nishita"));
        catalog.add(new Book("ISBN-1", "Effective Java", "Joshua Bloch", 1));
        ledger.issue("ISBN-1", "M1", LocalDate.of(2026, 12, 1));
        LibraryService service = new LibraryService(catalog, ledger, members, FIXED_CLOCK);

        String output = runCli(service, "loans M1\nexit\n");

        assertTrue(output.contains("ISBN-1 | due 2026-12-15 OVERDUE"));
    }

    @Test
    void overduePrintsMessageWhenNoLoansAreOverdue() {
        String output = runCli("overdue\nexit\n");

        assertTrue(output.contains("No overdue loans."));
    }

    @Test
    void overduePrintsOverdueLoanDetails() {
        Catalog catalog = new InMemoryCatalog();
        LoanLedger ledger = new InMemoryLoanLedger();
        MemberRegistry members = new InMemoryMemberRegistry();
        members.add(new Member("M1", "Nishita"));
        catalog.add(new Book("ISBN-1", "Effective Java", "Joshua Bloch", 1));
        ledger.issue("ISBN-1", "M1", LocalDate.of(2026, 12, 1));
        LibraryService service = new LibraryService(catalog, ledger, members, FIXED_CLOCK);

        String output = runCli(service, "overdue\nexit\n");

        assertTrue(output.contains("ISBN-1 | M1 | due 2026-12-15"));
    }

    @Test
    void overdueRejectsExtraArguments() {
        String output = runCli("overdue extra\nexit\n");

        assertTrue(output.contains("Usage: overdue"));
    }

    @Test
    void displaysAllFiveCustomExceptionMessages() {
        String output = runCli("""
                register M1|Nishita
                register M2|Aarav
                add ISBN-1|Book One|Author|1
                add ISBN-2|Book Two|Author|1
                add ISBN-3|Book Three|Author|1
                add ISBN-4|Book Four|Author|1
                issue ISBN-1 M999
                issue ISBN-UNKNOWN M1
                issue ISBN-1 M1
                issue ISBN-1 M2
                issue ISBN-2 M1
                issue ISBN-3 M1
                issue ISBN-4 M1
                return ISBN-1 M2
                exit
                """);

        assertTrue(output.contains("Member not found."));
        assertTrue(output.contains("Book not found."));
        assertTrue(output.contains("No copies of that book are free."));
        assertTrue(output.contains("Member has already reached the maximum of 3 open loans."));
        assertTrue(output.contains("No open loan found for that member and book."));
    }

    private String runCli(String input) {
        LibraryService service = new LibraryService(
                new InMemoryCatalog(),
                new InMemoryLoanLedger(),
                new InMemoryMemberRegistry(),
                FIXED_CLOCK);
        return runCli(service, input);
    }

    private String runCli(LibraryService service, String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(input);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            Cli cli = new Cli(service, scanner, out);
            cli.run();
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static int countOccurrences(String text, String target) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(target, index)) != -1) {
            count++;
            index += target.length();
        }
        return count;
    }
}
