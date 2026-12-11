package util;

import java.math.BigDecimal;

/** Input checks. Each method throws IllegalArgumentException with a message for the user. */
public class Validator {

    private Validator() {
    }

    public static String required(String value, String field) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return text;
    }

    public static int wholeNumber(String value, String field) {
        String text = required(value, field);
        try {
            int number = Integer.parseInt(text);
            if (number >= 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // handled below
        }
        throw new IllegalArgumentException(field + " must be a whole number, 0 or higher.");
    }

    public static BigDecimal money(String value, String field) {
        String text = required(value, field);
        try {
            BigDecimal number = new BigDecimal(text);
            if (number.signum() > 0 && number.scale() <= 2 && number.compareTo(new BigDecimal("1000000")) < 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // handled below
        }
        throw new IllegalArgumentException(field + " must be a positive amount, for example 12.50.");
    }

    public static String phone(String value) {
        String text = required(value, "Phone");
        if (!text.matches("[0-9+()\\- ]{7,20}")) {
            throw new IllegalArgumentException("Phone must be 7 to 20 digits.");
        }
        return text;
    }

    public static String fullName(String value) {
        String text = required(value, "Full name");
        if (text.length() > 100) {
            throw new IllegalArgumentException("Full name must be 100 characters or fewer.");
        }
        return text;
    }

    public static String username(String value) {
        String text = required(value, "Username");
        if (!text.matches("[A-Za-z0-9._-]{3,30}")) {
            throw new IllegalArgumentException(
                    "Username must be 3 to 30 characters: letters, numbers, dot, dash or underscore.");
        }
        return text;
    }

    /** Passwords are not trimmed, so spaces inside or around them count. */
    public static String password(String value) {
        if (value == null || value.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        return value;
    }
}
