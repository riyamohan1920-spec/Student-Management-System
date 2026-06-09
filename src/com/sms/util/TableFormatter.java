package com.sms.util;

/**
 * Helper to print nicely formatted tables in the console.
 */
public class TableFormatter {

    private TableFormatter() {}

    public static void printDivider(int width) {
        System.out.println("─".repeat(width));
    }

    public static void printHeader(String title, int width) {
        printDivider(width);
        int padding = (width - title.length()) / 2;
        System.out.println(" ".repeat(Math.max(0, padding)) + title);
        printDivider(width);
    }

    public static void printRow(String format, Object... args) {
        System.out.printf(format + "%n", args);
    }

    public static String center(String text, int width) {
        if (text.length() >= width) return text;
        int left  = (width - text.length()) / 2;
        int right = width - text.length() - left;
        return " ".repeat(left) + text + " ".repeat(right);
    }
}
