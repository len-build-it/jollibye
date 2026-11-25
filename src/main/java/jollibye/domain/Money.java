package jollibye.domain;

import java.util.Locale;

public final class Money implements Comparable<Money> {
    public static final Money ZERO = new Money(0L);

    private final long centavos;

    private Money(long centavos) {
        if (centavos < 0) {
            throw new ValidationException("amount", "Amount cannot be negative.");
        }
        this.centavos = centavos;
    }

    public static Money ofCentavos(long centavos) {
        return new Money(centavos);
    }

    public static Money ofPesos(long pesos) {
        if (pesos < 0) {
            throw new ValidationException("amount", "Amount cannot be negative.");
        }
        return new Money(Math.multiplyExact(pesos, 100L));
    }

    public long centavos() {
        return centavos;
    }

    public Money add(Money other) {
        if (other == null) {
            throw new ValidationException("amount", "Amount is required.");
        }
        return new Money(Math.addExact(this.centavos, other.centavos));
    }

    public Money multiply(int factor) {
        if (factor < 0) {
            throw new ValidationException("quantity", "Multiplier cannot be negative.");
        }
        return new Money(Math.multiplyExact(this.centavos, factor));
    }

    public Money discountPercent(int percent) {
        if (percent < 0 || percent > 100) {
            throw new ValidationException("discount", "Discount percent must be between 0 and 100.");
        }
        long discounted = Math.multiplyExact(this.centavos, 100L - percent) / 100L;
        return new Money(discounted);
    }

    public String format() {
        long pesos = centavos / 100L;
        long cents = centavos % 100L;
        return String.format(Locale.US, "\u20B1%,d.%02d", pesos, cents);
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(this.centavos, other.centavos);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Money other && this.centavos == other.centavos;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(centavos);
    }

    @Override
    public String toString() {
        return format();
    }
}
