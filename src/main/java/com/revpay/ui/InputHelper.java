package com.revpay.ui;

import java.util.Scanner;

public class InputHelper {

    private static Scanner scanner = new Scanner(System.in);

    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static String readRequiredString(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("This field is required. Please enter a value.");
            }
        } while (input.isEmpty());
        return input;
    }

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number between " + min + " and " + max);
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a valid number.");
            }
        }
    }

    public static double readPositiveAmount(String prompt) {
        while (true) {
            double amount = readDouble(prompt);
            if (amount > 0) {
                return amount;
            }
            System.out.println("Amount must be greater than zero.");
        }
    }

    public static boolean readConfirmation(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter 'y' for yes or 'n' for no.");
        }
    }

    public static String readPassword(String prompt) {
        return readRequiredString(prompt);
    }

    public static String readPin(String prompt) {
        while (true) {
            System.out.print(prompt);
            String pin = scanner.nextLine().trim();

            if (pin.length() >= 4 && pin.length() <= 6 && pin.matches("\\d+")) {
                return pin;
            }
            System.out.println("PIN must be 4-6 digits.");
        }
    }

    public static int showMenu(String title, String[] options) {
        System.out.println("\n" + title);

        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }

        System.out.println("-".repeat(50));

        return readInt("Enter your choice: ", 1, options.length);
    }

    public static void printLine() {
        System.out.println("-".repeat(50));
    }

    public static void printHeader(String title) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("  " + title);
        System.out.println("=".repeat(50));
    }

    public static void printSuccess(String message) {
        System.out.println("\n[SUCCESS] " + message);
    }

    public static void printError(String message) {
        System.out.println("\n[ERROR] " + message);
    }

    public static void printWarning(String message) {
        System.out.println("\n[WARNING] " + message);
    }

    public static void printInfo(String message) {
        System.out.println("\n[INFO] " + message);
    }

    public static void waitForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    public static void clearScreen() {
        System.out.println("\n".repeat(5));
    }

    public static String formatCurrency(double amount) {
        return String.format("$%,.2f", amount);
    }
}
