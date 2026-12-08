package freshmart.ui;

import freshmart.exception._2703095_InputEndedException;
import freshmart.exception._2703095_ValidationException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Reads keyboard input. Every method keeps asking until the answer is valid,
 * so the rest of the program never has to deal with bad input.
 */
public class _2703095_InputReader {

    /** A validation rule that may reject the text with a ValidationException. */
    public interface Validation {
        String apply(String value) throws _2703095_ValidationException;
    }

    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        try {
            String line = reader.readLine();
            if (line == null) {
                throw new _2703095_InputEndedException();
            }
            return line.trim();
        } catch (IOException e) {
            throw new _2703095_InputEndedException();
        }
    }

    // Keeps asking until the validation accepts the text
    public String readValidated(String prompt, Validation validation) {
        while (true) {
            String value = readLine(prompt);
            try {
                return validation.apply(value);
            } catch (_2703095_ValidationException e) {
                _2703095_ConsoleFormatter.error(e.getMessage());
            }
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
                _2703095_ConsoleFormatter.error("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                _2703095_ConsoleFormatter.error("Please enter a whole number.");
            }
        }
    }

    public double readPositiveDouble(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                double value = Double.parseDouble(text);
                if (value > 0) {
                    return value;
                }
                _2703095_ConsoleFormatter.error("The amount must be greater than zero.");
            } catch (NumberFormatException e) {
                _2703095_ConsoleFormatter.error("Please enter a number, for example 250 or 250.50.");
            }
        }
    }

    // Blank input means "keep the current value" and returns null
    public Double readOptionalPositiveDouble(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty()) {
                return null;
            }
            try {
                double value = Double.parseDouble(text);
                if (value > 0) {
                    return value;
                }
                _2703095_ConsoleFormatter.error("The amount must be greater than zero.");
            } catch (NumberFormatException e) {
                _2703095_ConsoleFormatter.error("Please enter a number, or press Enter to keep the current value.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                _2703095_ConsoleFormatter.error("Invalid date. Use the format yyyy-MM-dd, for example 2026-12-05.");
            }
        }
    }

    public boolean confirm(String prompt) {
        while (true) {
            String text = readLine(prompt + " (y/n): ").toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            _2703095_ConsoleFormatter.error("Please answer y or n.");
        }
    }

    // Shows a numbered list and returns the chosen item (or null when "keep current" is chosen)
    public <T> T choose(String title, T[] options, boolean allowKeep) {
        System.out.println(title);
        if (allowKeep) {
            System.out.println("  0. Keep current value");
        }
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        int choice = readInt("Enter choice: ", allowKeep ? 0 : 1, options.length);
        return choice == 0 ? null : options[choice - 1];
    }

    public <T> T choose(String title, T[] options) {
        return choose(title, options, false);
    }
}
