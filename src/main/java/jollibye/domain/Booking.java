package jollibye.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record Booking(
        String id,
        String plotId,
        String buyerName,
        String contactNumber,
        String occupantName,
        Headstone headstone,
        String epitaph,
        List<AddOn> addOns,
        Money total,
        BookingStatus status,
        LocalDateTime createdAt,
        String bundleId
) {
    public Booking {
        id = Validator.requireText("bookingId", id);
        plotId = Validator.requireText("plotId", plotId);
        buyerName = Validator.requireText("buyerName", buyerName);
        contactNumber = Validator.normalizePhone("contactNumber", contactNumber);
        occupantName = Validator.requireText("occupantName", occupantName);
        if (headstone == null) {
            throw new ValidationException("headstone", "Headstone is required.");
        }
        epitaph = Validator.validateEpitaph(epitaph);
        addOns = addOns == null ? List.of() : List.copyOf(addOns);
        Objects.requireNonNull(total, "total must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        bundleId = Validator.optionalText("bundleId", bundleId);
    }

    public Booking transitionTo(BookingStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new ValidationException("status", "Cannot change booking status from " + status + " to " + next + ".");
        }
        return new Booking(id, plotId, buyerName, contactNumber, occupantName,
                headstone, epitaph, addOns, total, next, createdAt, bundleId);
    }

    public Booking withDetails(
            String newBuyerName,
            String newContactNumber,
            String newOccupantName,
            Headstone newHeadstone,
            String newEpitaph,
            List<AddOn> newAddOns,
            Money newTotal,
            BookingStatus newStatus
    ) {
        if (newStatus != status && !status.canTransitionTo(newStatus)) {
            throw new ValidationException("status", "Cannot change booking status from " + status + " to " + newStatus + ".");
        }
        return new Booking(id, plotId, newBuyerName, newContactNumber, newOccupantName,
                newHeadstone, newEpitaph, newAddOns, newTotal, newStatus, createdAt, bundleId);
    }
}
