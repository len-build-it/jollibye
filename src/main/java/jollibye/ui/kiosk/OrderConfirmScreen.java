package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.FamilyBundle;
import jollibye.domain.Plot;
import jollibye.domain.ValidationException;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.stream.Collectors;

/**
 * S08: Order Confirmation review screen before saving the booking (REQ-063).
 */
public final class OrderConfirmScreen {
    private OrderConfirmScreen() {
    }

    public static Parent build(Navigator nav, OrderDraft draft) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Review Your Order", nav::back, nav::goHome, nav::recordLogoClick));

        Label heading = new Label(draft.isFamilyDeal() ? "Confirm Family Meal Deal" : "Confirm Plot Order");
        heading.getStyleClass().add("h2");

        String plotIds = draft.plots().stream().map(Plot::id).collect(Collectors.joining(", "));
        String addOnText = draft.addOns().isEmpty()
                ? "None"
                : draft.addOns().stream().map(AddOn::displayName).collect(Collectors.joining(", "));
        String occupantText = String.join(", ", draft.occupantNames());

        VBox details = new VBox(12,
                row("Section", draft.section().name() + " (" + draft.section().id() + ")"),
                row(draft.isFamilyDeal() ? "Adjacent Plots (" + draft.plots().size() + ")" : "Plot", plotIds),
                row("Buyer Name", draft.buyerName()),
                row("Contact Number", draft.contactNumber()),
                row("Occupant(s)", occupantText),
                row("Headstone", draft.headstone().displayName() + " (" + draft.headstone().price().format() + ")"),
                row("Epitaph", draft.epitaph().isEmpty() ? "(None)" : "\"" + draft.epitaph() + "\""),
                row("Add-Ons", addOnText),
                row("Family Discount", draft.familyDiscount() ? "10% off section base price" : "Not applicable")
        );

        Label totalLabel = new Label("Grand Total");
        totalLabel.getStyleClass().add("h3");
        Label totalVal = new Label(draft.totalPrice().format());
        totalVal.getStyleClass().add("h1");
        totalVal.setStyle("-fx-text-fill: -jb-red;");
        HBox totalRow = new HBox(16, totalLabel, UiControls.spacer(), totalVal);
        totalRow.setAlignment(Pos.CENTER_LEFT);

        Button editBtn = UiControls.secondaryButton("Edit Order", nav::back);
        Button confirmBtn = UiControls.primaryButton("Confirm & Place Order", () -> placeOrder(nav, draft));

        HBox actions = new HBox(20, editBtn, UiControls.spacer(), confirmBtn);
        actions.setAlignment(Pos.CENTER);

        VBox card = UiControls.card(heading, new Separator(), details, new Separator(), totalRow, actions);
        card.setMaxWidth(960);

        VBox center = new VBox(card);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(36));
        root.setCenter(center);
        return root;
    }

    private static void placeOrder(Navigator nav, OrderDraft draft) {
        try {
            if (draft.isFamilyDeal()) {
                Plot first = draft.plots().get(0);
                FamilyBundle bundle = nav.services().booking().placeFamilyDeal(
                        draft.section().id(),
                        first.row(),
                        first.position(),
                        draft.plots().size(),
                        draft.buyerName(),
                        draft.contactNumber(),
                        draft.occupantNames(),
                        draft.headstone(),
                        draft.epitaph(),
                        draft.addOns()
                );
                nav.notifier().showSuccess(Copy.familyDealBanner(bundle.bundleId(), bundle.plotCount()));
                nav.showRoot(() -> ReceiptScreen.forFamilyBundle(nav, bundle));
            } else {
                Booking created = nav.services().booking().placeOrder(
                        draft.plots().get(0).id(),
                        draft.buyerName(),
                        draft.contactNumber(),
                        draft.occupantNames().get(0),
                        draft.headstone(),
                        draft.epitaph(),
                        draft.addOns()
                );
                nav.notifier().showSuccess(Copy.orderPlacedBanner(created.id()));
                nav.showRoot(() -> ReceiptScreen.forBooking(nav, created));
            }
        } catch (ValidationException ex) {
            nav.notifier().showError("Could Not Place Order", ex.getMessage());
        } catch (PersistenceException ex) {
            nav.notifier().showError("Order Saved In Memory Only", ex.getMessage());
        }
    }

    private static HBox row(String key, String value) {
        Label k = new Label(key);
        k.getStyleClass().addAll("body", "muted");
        k.setMinWidth(240);
        Label v = new Label(value);
        v.getStyleClass().add("body");
        v.setStyle("-fx-font-weight: bold;");
        v.setWrapText(true);
        HBox h = new HBox(16, k, v);
        h.setAlignment(Pos.TOP_LEFT);
        return h;
    }
}
