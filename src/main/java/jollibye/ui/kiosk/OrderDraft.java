package jollibye.ui.kiosk;

import jollibye.domain.AddOn;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.Section;

import java.util.List;

/**
 * Validated order data passed from S05/S07 to S08 Order Confirmation before calling BookingService.
 */
public record OrderDraft(
        Section section,
        List<Plot> plots,
        String buyerName,
        String contactNumber,
        List<String> occupantNames,
        Headstone headstone,
        String epitaph,
        List<AddOn> addOns,
        boolean familyDiscount,
        Money totalPrice
) {
    public boolean isFamilyDeal() {
        return plots.size() > 1;
    }
}
