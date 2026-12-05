package jollibye.domain;

public final class Validator {
    public static final char FIELD_SEPARATOR = '|';
    public static final char UNIT_SEPARATOR = '\u001F';
    public static final int MAX_EPITAPH_LENGTH = 120;

    private Validator() {
    }

    public static String requireText(String field, String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field, label(field) + " is required.");
        }
        checkSafeText(field, value);
        return value.trim();
    }

    public static String optionalText(String field, String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        checkSafeText(field, value);
        return value.trim();
    }

    public static void checkSafeText(String field, String value) {
        if (value == null) {
            return;
        }
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == FIELD_SEPARATOR) {
                throw new ValidationException(field, label(field) + " cannot contain '|'.");
            }
            if (ch == '\r' || ch == '\n') {
                throw new ValidationException(field, label(field) + " cannot contain line breaks.");
            }
            if (ch == UNIT_SEPARATOR) {
                throw new ValidationException(field, label(field) + " contains a reserved separator character.");
            }
            if (Character.isISOControl(ch)) {
                throw new ValidationException(field, label(field) + " contains a forbidden control character.");
            }
        }
    }

    public static String validateEpitaph(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        checkSafeText("epitaph", value);
        String trimmed = value.trim();
        if (trimmed.length() > MAX_EPITAPH_LENGTH) {
            throw new ValidationException("epitaph", "Epitaph must be at most " + MAX_EPITAPH_LENGTH + " characters.");
        }
        return trimmed;
    }

    public static String normalizePhone(String field, String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(field, label(field) + " is required.");
        }
        checkSafeText(field, raw);
        String compact = raw.replace(" ", "");
        if (compact.length() != 11 || !compact.startsWith("09")) {
            throw new ValidationException(field, label(field) + " must be 11 digits starting with 09.");
        }
        for (int i = 0; i < compact.length(); i++) {
            if (!Character.isDigit(compact.charAt(i))) {
                throw new ValidationException(field, label(field) + " must contain digits and optional spaces only.");
            }
        }
        return compact;
    }

    public static long requireNonNegative(String field, long value) {
        if (value < 0) {
            throw new ValidationException(field, label(field) + " cannot be negative.");
        }
        return value;
    }

    public static int requirePositive(String field, int value) {
        if (value <= 0) {
            throw new ValidationException(field, label(field) + " must be greater than zero.");
        }
        return value;
    }

    private static String label(String field) {
        if (field == null || field.isBlank()) {
            return "Field";
        }
        // "buyerName" -> "Buyer name", "plotId" -> "Plot ID", so messages never show code names.
        StringBuilder words = new StringBuilder();
        for (int i = 0; i < field.length(); i++) {
            char c = field.charAt(i);
            if (i > 0 && Character.isUpperCase(c)) {
                words.append(' ');
            }
            words.append(i == 0 ? Character.toUpperCase(c) : Character.toLowerCase(c));
        }
        return words.toString().replace(" id", " ID");
    }
}
