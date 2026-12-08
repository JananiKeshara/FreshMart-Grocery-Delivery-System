package freshmart.util;

/**
 * Helper methods for rounding and displaying LKR amounts.
 */
public final class _2703095_MoneyUtil {

    private _2703095_MoneyUtil() {
    }

    // Rounds to 2 decimal places
    public static double round(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    // Formats as 12,345.50
    public static String format(double amount) {
        return String.format("%,.2f", amount);
    }
}
