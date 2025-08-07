package ir.ac.kntu.util;

import ir.ac.kntu.enums.TextColor;

public class Printer {
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BOLD = "\u001B[1m";

    public static void printMenu(String title, String[] options, String message) {
        System.out.println();
        System.out.println(BOLD + CYAN + "==== " + title + " ====" + RESET);

        for (int i = 0; i < options.length; i++) {
            typeLine(YELLOW + (i + 1) + ". " + RESET + options[i]);
        }

        System.out.print(GREEN + message + ": " + RESET);
    }

    public static void printMenuWithDescription(String title, String description, String[] options, String message) {
        System.out.println();
        System.out.println(BOLD + CYAN + "==== " + title + " ====" + RESET);

        printLine(description);

        for (int i = 0; i < options.length; i++) {
            typeLine(YELLOW + (i + 1) + ". " + RESET + options[i]);
        }

        System.out.print(GREEN + message + ": " + RESET);
    }

    public static void print(String message) {
        System.out.print(message);
    }

    public static void printLine(String message) {
        System.out.println(message);
    }

    public static void printTitle(String title) {
        System.out.println(BOLD + CYAN + "==== " + title + " ====" + RESET);
    }

    public static void printError(String message) {
        typeLine(RED + "Error: " + message + RESET);
    }

    public static void typeText(String text) {
        for (char c : text.toCharArray()) {
            System.out.print(c);
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void typeLine(String text) {
        typeText(text);
        System.out.println();
    }

    public static void printColored(String text, TextColor color) {
        System.out.println(color.getCode() + text + TextColor.RESET.getCode());
    }
}
