package jollibye.domain;

import java.util.List;

public final class Catalog {
    public static final int FAMILY_DEAL_MIN_PLOTS = 2;
    public static final int FAMILY_DEAL_MAX_PLOTS = 6;
    public static final int FAMILY_DISCOUNT_MIN_PLOTS = 3;
    public static final int FAMILY_DISCOUNT_PERCENT = 10;

    private Catalog() {
    }

    public static List<Headstone> headstones() {
        return List.of(Headstone.values());
    }

    public static List<AddOn> addOns() {
        return List.of(AddOn.values());
    }

    public static Money calculateBookingTotal(Money sectionBasePrice, Headstone headstone, List<AddOn> addOns, boolean familyDiscount) {
        if (sectionBasePrice == null) {
            throw new ValidationException("basePrice", "Section base price is required.");
        }
        if (headstone == null) {
            throw new ValidationException("headstone", "Headstone is required.");
        }
        Money base = familyDiscount ? sectionBasePrice.discountPercent(FAMILY_DISCOUNT_PERCENT) : sectionBasePrice;
        Money total = base.add(headstone.price());
        if (addOns != null) {
            for (AddOn addOn : addOns) {
                if (addOn != null) {
                    total = total.add(addOn.price());
                }
            }
        }
        return total;
    }
}
