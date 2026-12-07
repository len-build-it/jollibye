package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.FamilyBundle;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.stream.Collectors;

/**
 * S09: On-screen order receipt showing order number, "Order up!", and counter payment instruction (REQ-063).
 */
public final class ReceiptScreen {
    private ReceiptScreen() {
    }

    public static Parent forBooking(Navigator nav, Booking booking) {
        String addOns = booking.addOns().isEmpty()
                ? "None"
                : booking.addOns().stream().map(AddOn::displayName).collect(Collectors.joining(", "));
        String detail = "Plot " + booking.plotId()
                + "  |  Buyer: " + booking.buyerName()
                + "  |  Occupant: " + booking.occupantName()
                + "\nHeadstone: " + booking.headstone().displayName()
                + "  |  Add-Ons: " + addOns;
        return build(nav, booking.id(), detail, booking.total().format(), null);
    }

    public static Parent forFamilyBundle(Navigator nav, FamilyBundle bundle) {
        Booking lead = bundle.bookings().get(0);
        String plots = bundle.bookings().stream().map(Booking::plotId).collect(Collectors.joining(", "));
        String occupants = bundle.bookings().stream().map(Booking::occupantName).collect(Collectors.joining(", "));
        String addOns = lead.addOns().isEmpty()
                ? "None"
                : lead.addOns().stream().map(AddOn::displayName).collect(Collectors.joining(", "));
        String detail = "Family Meal Deal (" + bundle.plotCount() + " plots): " + plots
                + "\nBuyer: " + lead.buyerName()
                + "  |  Occupants: " + occupants
                + "\nHeadstone: " + lead.headstone().displayName()
                + "  |  Add-Ons: " + addOns;
        String recursionNote = "Calculated recursively over the " + bundle.plotCount() + "-node bundle tree.";
        return build(nav, bundle.bundleId(), detail, bundle.totalPrice().format(), recursionNote);
    }

    private static Parent build(Navigator nav, String orderNumber, String detailLine, String totalFormatted, String extraNote) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Order Receipt", null, nav::goHome, nav::recordLogoClick));

        ImageView mascot = Images.view(Images.BYEBEE_CELEBRATE, 136);

        Label orderUp = new Label(Copy.RECEIPT_HEADER);
        orderUp.getStyleClass().add("h1");

        Label orderCode = new Label(orderNumber);
        orderCode.getStyleClass().add("order-number");

        Label payNote = UiControls.wrapLabel(Copy.RECEIPT_PAYMENT_NOTE, "h3");
        payNote.setAlignment(Pos.CENTER);

        Label details = UiControls.wrapLabel(detailLine, "body", "muted");
        details.setAlignment(Pos.CENTER);

        Label total = UiControls.wrapLabel("Amount due at counter: " + totalFormatted, "h2", "price-red");
        total.setAlignment(Pos.CENTER);

        VBox card = UiControls.card(mascot, orderUp, orderCode, payNote, new Separator(), details, total);
        card.setSpacing(12);
        if (extraNote != null) {
            Label note = UiControls.badge(extraNote, "badge-sample");
            card.getChildren().add(note);
        }

        Button anotherBtn = UiControls.accentButton("Browse More Plots", nav::goPlotMenu);
        Button homeBtn = UiControls.primaryButton("Done - Back to Home", nav::goHome);
        FlowPane buttons = new FlowPane(16, 12, anotherBtn, homeBtn);
        buttons.setAlignment(Pos.CENTER);
        card.getChildren().add(buttons);

        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(820);

        VBox center = new VBox(card);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(24, 36, 32, 36));
        root.setCenter(UiControls.cleanScroll(center));
        return root;
    }
}
