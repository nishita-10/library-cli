package com.nishita.library;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String command = line.split("\\s+", 2)[0].toLowerCase();

                switch (command) {
                    case "help" -> printHelp();
                    case "exit" -> {
                        return;
                    }
                    default -> System.out.println("unknown command");
                }
            }
        }
    }

    private static void printHelp() {
        System.out.println("Commands:");
        System.out.println("  help - list available commands");
        System.out.println("  exit - quit the program");
    }
}