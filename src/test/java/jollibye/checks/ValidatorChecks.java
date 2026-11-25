package jollibye.checks;

import jollibye.domain.ValidationException;
import jollibye.domain.Validator;

public final class ValidatorChecks implements Check {
    @Override
    public String name() {
        return "ValidatorChecks";
    }

    @Override
    public void run() {
        Assert.assertEquals("Ana Dela Cruz", Validator.requireText("buyerName", "  Ana Dela Cruz  "), "Trimmed valid text");

        ValidationException blankEx = Assert.assertThrows(ValidationException.class,
                () -> Validator.requireText("buyerName", "   "), "Blank text throws");
        Assert.assertEquals("buyerName", blankEx.field(), "Blank error names field");

        ValidationException pipeEx = Assert.assertThrows(ValidationException.class,
                () -> Validator.requireText("buyerName", "Ana|Dela"), "Pipe throws");
        Assert.assertEquals("buyerName", pipeEx.field(), "Pipe error names field");

        ValidationException nlEx = Assert.assertThrows(ValidationException.class,
                () -> Validator.requireText("occupantName", "Line1\nLine2"), "Newline throws");
        Assert.assertEquals("occupantName", nlEx.field(), "Newline error names field");

        ValidationException usEx = Assert.assertThrows(ValidationException.class,
                () -> Validator.requireText("buyerName", "Ana" + Validator.UNIT_SEPARATOR + "B"), "Unit separator throws");
        Assert.assertEquals("buyerName", usEx.field(), "US error names field");

        ValidationException ctrlEx = Assert.assertThrows(ValidationException.class,
                () -> Validator.requireText("buyerName", "Ana\tB"), "Control char throws");
        Assert.assertEquals("buyerName", ctrlEx.field(), "Control char error names field");

        Assert.assertEquals("", Validator.validateEpitaph(null), "Null epitaph allowed");
        Assert.assertEquals("", Validator.validateEpitaph(""), "Empty epitaph allowed");
        String max120 = "a".repeat(120);
        Assert.assertEquals(max120, Validator.validateEpitaph(max120), "120-char epitaph allowed");
        ValidationException epEx = Assert.assertThrows(ValidationException.class,
                () -> Validator.validateEpitaph("a".repeat(121)), "121-char epitaph rejected");
        Assert.assertEquals("epitaph", epEx.field(), "Epitaph error names field");

        Assert.assertEquals("09171234567", Validator.normalizePhone("contactNumber", "0917 123 4567"), "Phone spaces stripped");
        Assert.assertEquals("09171234567", Validator.normalizePhone("contactNumber", "09171234567"), "Phone no spaces");

        Assert.assertThrows(ValidationException.class, () -> Validator.normalizePhone("contactNumber", "08171234567"), "Must start with 09");
        Assert.assertThrows(ValidationException.class, () -> Validator.normalizePhone("contactNumber", "0917123456"), "Must be 11 digits (short)");
        Assert.assertThrows(ValidationException.class, () -> Validator.normalizePhone("contactNumber", "091712345678"), "Must be 11 digits (long)");
        Assert.assertThrows(ValidationException.class, () -> Validator.normalizePhone("contactNumber", "0917-123-4567"), "Hyphens rejected");

        ValidationException negEx = Assert.assertThrows(ValidationException.class,
                () -> Validator.requireNonNegative("price", -5L), "Negative number rejected");
        Assert.assertEquals("price", negEx.field(), "Negative error names field");
    }
}
