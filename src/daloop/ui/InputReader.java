package daloop.ui;

import daloop.exception.InvalidInputException;
import daloop.util.Validator;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Reads keyboard input and keeps asking until the value is valid. */
public class InputReader {
    private final Scanner scanner = new Scanner(System.in);

    public String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (Validator.isNotBlank(text)) {
                return text;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value < min || value > max) {
                    throw new InvalidInputException("Enter a number from " + min + " to " + max + ".");
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter digits only.");
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public String readName(String prompt) {
        while (true) {
            String text = readString(prompt);
            if (Validator.isValidName(text)) {
                return text;
            }
            System.out.println("Invalid name. Use letters only (2 to 50 characters).");
        }
    }

    public String readEmail(String prompt) {
        while (true) {
            String text = readString(prompt);
            if (Validator.isValidEmail(text)) {
                return text;
            }
            System.out.println("Invalid email. Example: juan@gmail.com");
        }
    }

    public String readContact(String prompt) {
        while (true) {
            String text = readString(prompt);
            if (Validator.isValidContact(text)) {
                return text;
            }
            System.out.println("Invalid number. Use the format 09XXXXXXXXX (11 digits).");
        }
    }

    /** Reads a date in yyyy-MM-dd format that is today or later. */
    public LocalDate readFutureDate(String prompt) {
        while (true) {
            try {
                LocalDate date = LocalDate.parse(readString(prompt));
                if (date.isBefore(LocalDate.now())) {
                    throw new InvalidInputException("The date cannot be in the past.");
                }
                return date;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use the format yyyy-MM-dd (example: 2026-12-05).");
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String text = readString(prompt).toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    public void close() {
        scanner.close();
    }
}
