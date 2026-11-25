package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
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
        String detail = "Plot " + booking.plotId() + "  |  Buyer: " + booking.buyerName()
                + "  |  Headstone: " + booking.headstone().displayName();
        return build(nav, booking.id(), detail, booking.total().format(), null);
    }

    public static Parent forFamilyBundle(Navigator nav, FamilyBundle bundle) {
        String plots = bundle.bookings().stream().map(Booking::plotId).collect(Collectors.joining(", "));
        String detail = "Family Meal Deal (" + bundle.plotCount() + " plots): " + plots;
        String recursionNote = "Calculated recursively over the " + bundle.plotCount() + "-node bundle tree.";
        return build(nav, bundle.bundleId(), detail, bundle.totalPrice().format(), recursionNote);
    }

    private static Parent build(Navigator nav, String orderNumber, String detailLine, String totalFormatted, String extraNote) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Order Receipt", null, nav::goHome, nav::recordLogoClick));

        ImageView mascot = Images.view(Images.BYEBEE_CELEBRATE, 200);

        Label orderUp = new Label(Copy.RECEIPT_HEADER);
        orderUp.getStyleClass().add("h1");

        Label orderCode = new Label(orderNumber);
        orderCode.getStyleClass().add("order-number");

        Label payNote = new Label(Copy.RECEIPT_PAYMENT_NOTE);
        payNote.getStyleClass().add("h3");
        payNote.setWrapText(true);
        payNote.setAlignment(Pos.CENTER);

        Label details = new Label(detailLine);
        details.getStyleClass().addAll("body", "muted");
        details.setWrapText(true);

        Label total = new Label("Amount due at counter: " + totalFormatted);
        total.getStyleClass().add("h2");
        total.setStyle("-fx-text-fill: -jb-red;");

        VBox card = UiControls.card(mascot, orderUp, orderCode, payNote, new Separator(), details, total);
        if (extraNote != null) {
            Label note = UiControls.badge(extraNote, "badge-sample");
            card.getChildren().add(note);
        }

        Button homeBtn = UiControls.primaryButton("Done - Back to Home", nav::goHome);
        Button anotherBtn = UiControls.accentButton("Browse More Plots", nav::goPlotMenu);
        HBox buttons = new HBox(20, anotherBtn, homeBtn);
        buttons.setAlignment(Pos.CENTER);
        card.getChildren().add(buttons);

        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(920);

        VBox center = new VBox(card);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(32));
        root.setCenter(center);
        return root;
    }
}
