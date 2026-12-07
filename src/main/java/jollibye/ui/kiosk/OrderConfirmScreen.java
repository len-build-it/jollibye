package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.Catalog;
import jollibye.domain.FamilyBundle;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.ValidationException;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.stream.Collectors;

/**
 * S08: Order Confirmation review screen showing visual product thumbnails and full non-truncated details (REQ-063).
 */
public final class OrderConfirmScreen {
    private OrderConfirmScreen() {
    }

    public static Parent build(Navigator nav, OrderDraft draft) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");

        VBox topArea = new VBox(
                UiControls.kioskTopBar("Review Your Order", nav::back, nav::goHome, nav::recordLogoClick),
                draft.isFamilyDeal()
                        ? UiControls.stepperBar(4, "Pick Plots", "Build Combo", "Family Details", "Review")
                        : UiControls.stepperBar(5, "Choose Neighborhood", "Pick Plot", "Build Combo", "Guest Details", "Review")
        );
        root.setTop(topArea);

        Label heading = new Label(draft.isFamilyDeal() ? "Confirm Family Meal Deal" : "Confirm Plot Order");
        heading.getStyleClass().add("h2");

        int count = draft.plots().size();
        String mult = count > 1 ? " x" + count : "";

        // Visual summary strip showing Section + Headstone thumbnails
        FlowPane visualStrip = new FlowPane(12, 10);
        visualStrip.getChildren().add(miniThumb(
                ProductCatalogUi.sectionVisual(draft.section().id(), 72, 52, 8),
                draft.section().name(),
                draft.section().basePrice().format() + " / plot"));
        visualStrip.getChildren().add(miniThumb(
                ProductCatalogUi.headstoneVisual(draft.headstone(), 72, 52, 8),
                draft.headstone().displayName(),
                draft.headstone().price().format() + mult));
        for (AddOn addOn : draft.addOns()) {
            visualStrip.getChildren().add(miniThumb(
                    ProductCatalogUi.addOnVisual(addOn, 72, 52, 8),
                    addOn.displayName(),
                    "+" + addOn.price().format() + mult));
        }

        String plotIds = draft.plots().stream().map(Plot::id).collect(Collectors.joining(", "));
        String addOnText = draft.addOns().isEmpty()
                ? "None"
                : draft.addOns().stream().map(a -> a.displayName() + " (" + a.description() + ")").collect(Collectors.joining(", "));
        String occupantText = String.join(", ", draft.occupantNames());

        VBox details = new VBox(10,
                row("Section", draft.section().name() + " (" + draft.section().id() + ")"),
                row(draft.isFamilyDeal() ? "Adjacent Plots (" + count + ")" : "Plot", plotIds),
                row("Buyer Name", draft.buyerName()),
                row("Contact Number", draft.contactNumber()),
                row("Occupant(s)", occupantText),
                row("Headstone", draft.headstone().displayName() + " (" + draft.headstone().price().format() + mult + ")"),
                row("Epitaph", draft.epitaph().isEmpty() ? "None" : "\"" + draft.epitaph() + "\""),
                row("Add-Ons", addOnText),
                row("Family Discount", draft.familyDiscount() ? "10% off section base price" : "Not applicable")
        );
        VBox breakdown = buildBreakdown(draft, count, mult);

        Label totalLabel = new Label("Grand Total");
        totalLabel.getStyleClass().addAll("small", "muted");
        Label totalVal = new Label(draft.totalPrice().format());
        totalVal.getStyleClass().add("price-red");
        totalVal.setStyle("-fx-font-size: 28px; -fx-font-weight: 800; -fx-text-fill: -jb-red;");
        totalVal.setMinWidth(Region.USE_PREF_SIZE);
        VBox totalBox = new VBox(2, totalLabel, totalVal);
        totalBox.setAlignment(Pos.CENTER_RIGHT);

        Button editBtn = UiControls.secondaryBackButton("Edit Order", nav::back);
        editBtn.setMinWidth(Region.USE_PREF_SIZE);
        Button confirmBtn = UiControls.primaryButton("Confirm & Place Order", () -> placeOrder(nav, draft));
        confirmBtn.setMinWidth(Region.USE_PREF_SIZE);

        HBox footerInner = new HBox(20, editBtn, UiControls.spacer(), totalBox, confirmBtn);
        footerInner.setAlignment(Pos.CENTER_LEFT);
        footerInner.setMaxWidth(920);
        HBox.setHgrow(footerInner, Priority.ALWAYS);

        HBox footerBar = new HBox(footerInner);
        footerBar.setAlignment(Pos.CENTER);
        footerBar.setPadding(new Insets(12, 32, 12, 32));
        footerBar.setStyle("-fx-background-color: -jb-surface; "
                + "-fx-border-color: -jb-line transparent transparent transparent; -fx-border-width: 2 0 0 0;");

        VBox card = UiControls.card(heading, visualStrip, new Separator(), details, new Separator(), breakdown);
        card.setMaxWidth(920);

        VBox center = new VBox(card);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(18, 36, 24, 36));
        root.setCenter(UiControls.cleanScroll(center));
        root.setBottom(footerBar);
        root.heightProperty().addListener((obs, o, newH) -> {
            boolean compact = newH.doubleValue() <= 800;
            footerBar.setPadding(compact ? new Insets(8, 24, 8, 24) : new Insets(12, 32, 12, 32));
            center.setPadding(compact ? new Insets(14, 28, 18, 28) : new Insets(22, 36, 28, 36));
        });
        return root;
    }

    private static HBox miniThumb(Node visual, String title, String sub) {
        Label t = new Label(title);
        t.getStyleClass().add("small");
        t.setStyle("-fx-font-weight: bold;");
        Label s = new Label(sub);
        s.getStyleClass().add("caption");
        VBox text = new VBox(2, t, s);
        text.setAlignment(Pos.CENTER_LEFT);
        HBox chip = new HBox(10, visual, text);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setStyle("-fx-background-color: -jb-cream; -fx-background-radius: 12px; -fx-padding: 6 12 6 6; "
                + "-fx-border-color: -jb-line; -fx-border-radius: 12px;");
        return chip;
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
                nav.showRoot(() -> ReceiptScreen.forFamilyBundle(nav, bundle));
                nav.notifier().showSuccess(Copy.familyDealBanner(bundle.bundleId(), bundle.plotCount()));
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
                nav.showRoot(() -> ReceiptScreen.forBooking(nav, created));
                nav.notifier().showSuccess(Copy.orderPlacedBanner(created.id()));
            }
        } catch (ValidationException ex) {
            nav.notifier().showError("Could Not Place Order", ex.getMessage());
        } catch (PersistenceException ex) {
            nav.notifier().showError("Order Saved In Memory Only", ex.getMessage());
        }
    }

    private static VBox buildBreakdown(OrderDraft draft, int count, String mult) {
        Label title = new Label("Price Breakdown");
        title.getStyleClass().add("h3");
        VBox box = new VBox(8, title);
        Money baseTotal = draft.section().basePrice().multiply(count);
        box.getChildren().add(priceRow(draft.section().name() + " x" + count, baseTotal.format(), false));
        if (draft.familyDiscount()) {
            Money discounted = draft.section().basePrice().discountPercent(Catalog.FAMILY_DISCOUNT_PERCENT).multiply(count);
            Money savings = Money.ofCentavos(baseTotal.centavos() - discounted.centavos());
            box.getChildren().add(priceRow("Family Deal (10% off base)", "-" + savings.format(), true));
        }
        box.getChildren().add(priceRow(
                "Headstone: " + draft.headstone().displayName() + mult,
                draft.headstone().price().multiply(count).format(), false));
        for (AddOn addOn : draft.addOns()) {
            box.getChildren().add(priceRow(
                    "+ " + addOn.displayName() + mult,
                    addOn.price().multiply(count).format(), false));
        }
        return box;
    }

    private static HBox priceRow(String label, String amount, boolean savings) {
        Label k = UiControls.wrapLabel(label, "body");
        k.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(k, Priority.ALWAYS);
        Label v = new Label(amount);
        v.setMinWidth(Region.USE_PREF_SIZE);
        v.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: " + (savings ? "-jb-success;" : "-jb-ink;"));
        HBox row = new HBox(16, k, v);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static HBox row(String key, String value) {
        Label k = new Label(key);
        k.getStyleClass().addAll("small", "muted");
        k.setMinWidth(180);
        k.setPrefWidth(180);
        Label v = UiControls.wrapLabel(value, "body");
        v.setStyle("-fx-font-weight: bold;");
        HBox.setHgrow(v, Priority.ALWAYS);
        HBox h = new HBox(16, k, v);
        h.setAlignment(Pos.TOP_LEFT);
        return h;
    }
}
