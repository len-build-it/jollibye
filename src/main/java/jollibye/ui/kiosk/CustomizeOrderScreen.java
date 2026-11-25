package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.domain.Validator;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.List;

/**
 * S05 & S06: Customize Your Order screen combining CustomizationForm and live PricePanel (REQ-062).
 */
public final class CustomizeOrderScreen {
    private CustomizeOrderScreen() {
    }

    public static Parent build(Navigator nav, Section section, Plot plot) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Customize Order - " + plot.id(),
                nav::back, nav::goHome, nav::recordLogoClick));

        PricePanel pricePanel = new PricePanel();
        final CustomizationForm[] formHolder = new CustomizationForm[1];
        Runnable updatePrice = () -> {
            if (formHolder[0] != null) {
                pricePanel.update(section,
                        "Section: " + section.name() + "  |  Plot: " + plot.id(),
                        1,
                        formHolder[0].selectedHeadstone(),
                        formHolder[0].selectedAddOns());
            }
        };
        CustomizationForm form = new CustomizationForm(false, updatePrice);
        formHolder[0] = form;
        updatePrice.run();

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> form.clearFields(updatePrice));
        Button reviewBtn = UiControls.primaryButton("Place Order", () -> {
            if (!form.validateAll(true)) {
                nav.notifier().showErrorBanner("Please fix the highlighted fields before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            Money total = pricePanel.update(section, plot.id(), 1, form.selectedHeadstone(), form.selectedAddOns());
            OrderDraft draft = new OrderDraft(
                    section,
                    List.of(plot),
                    Validator.requireText("buyerName", form.buyerName()),
                    Validator.normalizePhone("contactNumber", form.contactNumber()),
                    List.of(Validator.requireText("occupantName", form.occupantText())),
                    form.selectedHeadstone(),
                    Validator.validateEpitaph(form.epitaph()),
                    form.selectedAddOns(),
                    false,
                    total
            );
            nav.push(() -> OrderConfirmScreen.build(nav, draft));
        });
        reviewBtn.setMaxWidth(Double.MAX_VALUE);

        VBox rightCol = new VBox(20, pricePanel.view(), reviewBtn, clearBtn);
        rightCol.setAlignment(Pos.TOP_CENTER);
        clearBtn.setMaxWidth(Double.MAX_VALUE);

        VBox formCard = UiControls.card(form.view());
        HBox.setHgrow(formCard, Priority.ALWAYS);

        HBox body = new HBox(32, formCard, rightCol);
        body.setPadding(new Insets(32, 64, 48, 64));
        body.setAlignment(Pos.TOP_CENTER);

        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scroll);
        return root;
    }
}
