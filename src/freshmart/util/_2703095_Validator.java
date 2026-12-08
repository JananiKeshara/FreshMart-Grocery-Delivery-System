package freshmart.util;

import freshmart.exception._2703095_ValidationException;
import java.util.regex.Pattern;

public final class _2703095_Validator {

    // Old NIC: 9 digits + V/X. New NIC: 12 digits.
    private static final Pattern NIC_PATTERN =
            Pattern.compile("^(\\d{9}[VvXx]|\\d{12})$");
    // Local format 0771234567 or international +94771234567
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(0\\d{9}|\\+94\\d{9})$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,59}$");
    private static final Pattern PRODUCT_ID_PATTERN =
            Pattern.compile("^[A-Za-z0-9-]{2,10}$");

    private _2703095_Validator() {
        // Utility class - no objects needed
    }

    public static String requireNonBlank(String value, String fieldName)
            throws _2703095_ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new _2703095_ValidationException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static String requireValidNic(String nic) throws _2703095_ValidationException {
        String value = requireNonBlank(nic, "NIC");
        if (!NIC_PATTERN.matcher(value).matches()) {
            throw new _2703095_ValidationException(
                    "Invalid NIC. Use 9 digits followed by V/X, or 12 digits.");
        }
        return value.toUpperCase();
    }

    public static String requireValidName(String name) throws _2703095_ValidationException {
        String value = requireNonBlank(name, "Full name");
        if (!NAME_PATTERN.matcher(value).matches()) {
            throw new _2703095_ValidationException(
                    "Invalid full name. Use letters only (2 to 60 characters).");
        }
        return value;
    }

    public static String requireValidPhone(String phone) throws _2703095_ValidationException {
        String value = requireNonBlank(phone, "Contact number");
        if (!PHONE_PATTERN.matcher(value).matches()) {
            throw new _2703095_ValidationException(
                    "Invalid contact number. Use 0771234567 or +94771234567.");
        }
        return value;
    }

    public static String requireValidEmail(String email) throws _2703095_ValidationException {
        String value = requireNonBlank(email, "Email address");
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new _2703095_ValidationException("Invalid email address.");
        }
        return value;
    }

    public static String requireValidAddress(String address) throws _2703095_ValidationException {
        String value = requireNonBlank(address, "Delivery address");
        if (value.length() < 5) {
            throw new _2703095_ValidationException(
                    "Delivery address is too short (minimum 5 characters).");
        }
        return value;
    }

    public static String requireValidProductId(String id) throws _2703095_ValidationException {
        String value = requireNonBlank(id, "Product ID");
        if (!PRODUCT_ID_PATTERN.matcher(value).matches()) {
            throw new _2703095_ValidationException(
                    "Invalid Product ID. Use 2 to 10 letters, digits or hyphens.");
        }
        return value.toUpperCase();
    }

    public static double requirePositive(double value, String fieldName)
            throws _2703095_ValidationException {
        if (value <= 0) {
            throw new _2703095_ValidationException(fieldName + " must be greater than zero.");
        }
        return value;
    }

    public static int requireNonNegative(int value, String fieldName)
            throws _2703095_ValidationException {
        if (value < 0) {
            throw new _2703095_ValidationException(fieldName + " cannot be negative.");
        }
        return value;
    }

    public static <T> T requireNonNull(T value, String fieldName)
            throws _2703095_ValidationException {
        if (value == null) {
            throw new _2703095_ValidationException(fieldName + " must be selected.");
        }
        return value;
    }
}