# Library Management System (CLI)

[![Maven CI](https://github.com/nishita-10/library-cli/actions/workflows/ci.yml/badge.svg)](https://github.com/nishita-10/library-cli/actions/workflows/ci.yml)

A Java 17 command-line library manager structured around low-level OOP boundaries: a single service layer owns all lending rules behind storage interfaces, backed by in-memory `HashMap`/`ArrayList` implementations, five custom unchecked exceptions, and a 53-test JUnit 5 suite.

## Build and Run

Requires Java 17+ and Maven 3.9+.

```bash
# Compile
mvn compile

# Run the JUnit 5 test suite
mvn test

# Start the interactive CLI
java -cp target/classes com.nishita.library.Main
```

## Commands

Fields that may contain spaces (titles, authors, member names) are separated by `|`. Member IDs and ISBNs cannot contain whitespace.

| Command | Example | Description |
| :--- | :--- | :--- |
| `register id\|name` | `register M1\|Nishita` | Register a new library member |
| `add isbn\|title\|author\|copies` | `add 978-0134685991\|Effective Java\|Joshua Bloch\|2` | Add a book to the catalog |
| `list` | `list` | List all books with free copy counts |
| `search text` | `search java` | Case-insensitive search on title or author |
| `issue isbn memberId` | `issue 978-0134685991 M1` | Issue a copy (14-day loan period) |
| `return isbn memberId` | `return 978-0134685991 M1` | Return an open loan |
| `loans memberId` | `loans M1` | List a member's open loans with due dates and `OVERDUE` status |
| `overdue` | `overdue` | List all currently overdue loans |
| `help` | `help` | Print available commands |
| `exit` | `exit` | Quit cleanly (exit code `0`) |

### Sample Session

```text
> register M1|Nishita
Registered member M1 (Nishita).
> add 978-0134685991|Effective Java|Joshua Bloch|1
Added "Effective Java" (1 copy).
> issue 978-0134685991 M1
Issued 978-0134685991 to M1 (due 2027-01-06).
> issue 978-0134685991 M1
No copies of that book are free.
> return 978-0134685991 M1
Returned 978-0134685991 from M1.
> list
978-0134685991 | Effective Java by Joshua Bloch (1 of 1 free)
> exit
```

## Design

**The seams:** For a program of this size, a single class would work. The three storage interfaces (`Catalog`, `LoanLedger`, and `MemberRegistry`) exist as a deliberate boundary between business rules and storage. `LibraryService` never names a `HashMap` or `ArrayList`; swapping in a database-backed implementation later requires new repository classes and changing three wiring lines in `Main`.

**One owner of the rules:** `LibraryService` is the only class allowed to decide whether an issue or return is legal, using an injected `java.time.Clock` so due-date behavior is deterministic in tests. `Cli` only parses input, invokes the service, and maps each domain exception to a single user-facing line with no stack trace.

**Data structures and derived state:** `InMemoryCatalog` pairs a `HashMap<String, Book>` (`O(1)` lookup by ISBN) with an `ArrayList<Book>` (insertion-order listing and search), returning unmodifiable snapshots via `List.copyOf`. `InMemoryLoanLedger` keeps active loans in a `HashMap<String, List<Loan>>` keyed by ISBN and moves returned loans into a separate `ArrayList<Loan>` (`closedLoans`), avoiding linear identity scans when closing loans. Free copies (`totalCopies - openLoanCount`) and overdue status (`isOpen() && dueDate.isBefore(today)`) are computed on demand instead of stored as mutable flags or counters that can drift.

## Rules Enforced

All domain failures inherit from one abstract unchecked base class (`LibraryException extends RuntimeException`):

1. **Member must exist** -> `MemberNotFoundException`
2. **Book must exist** -> `BookNotFoundException`
3. **At least one copy must be free** (`totalCopies - openLoanCount > 0`) -> `BookNotAvailableException`
4. **Member must hold fewer than 3 open loans** -> `LoanLimitExceededException`
5. **Return must match an open loan for that member and ISBN** -> `LoanNotFoundException`

## Tests

`mvn test` executes **53 isolated JUnit 5 tests** (fresh objects per test via `@BeforeEach`, zero shared state) across five suites:

* `BookMemberRegistryTest` (9 tests) — immutable value validation, `isbn`/`id`-only `equals` and `hashCode`, and duplicate member rejection
* `InMemoryCatalogTest` (12 tests) — empty state, duplicate ISBN rejection, case-insensitive title/author search, non-ISBN search, insertion order, and unmodifiable returns
* `InMemoryLoanLedgerTest` (5 tests) — issuing, returning, open vs. closed history tracking, 14-day due dates, overdue boundaries, and active copy counts
* `LibraryServiceTest` (16 tests) — all five failure rules, fixed-clock due dates, overdue queries, last-copy exhaustion, 4th-book refusal, re-borrowing after return, double-return rejection, and rule precedence
* `CliTest` (11 tests) — end-to-end command parsing, `overdue` reporting, whitespace-in-ID/ISBN rejection, extra-argument handling, EOF termination, and all five custom exception messages

## Limits

* **In-memory only:** All data resets on exit; there is no database or file persistence.
* **Single-threaded:** Check-then-act sequences in `LibraryService` are not synchronized; concurrent checkouts in a real system would require database transactions or locking.
* **Count-based copies:** Books track `totalCopies` as an integer rather than individual barcoded `BookCopy` entities with shelf locations or physical condition.
* **No reservations, fines, or web API:** Scope is intentionally limited to core lending workflows via the CLI.