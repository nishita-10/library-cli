package com.nishita.library;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Catalog catalog = new InMemoryCatalog();
        LoanLedger ledger = new InMemoryLoanLedger();
        MemberRegistry members = new InMemoryMemberRegistry();
        LibraryService service = new LibraryService(catalog, ledger, members);

        try (Scanner scanner = new Scanner(System.in)) {
            Cli cli = new Cli(service, scanner, System.out);
            cli.run();
        }
    }
}
