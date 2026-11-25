package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.domain.Validator;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.List;

/**
 * S05 & S06: Guided Jollibee POS Customize Order flow:
 * - Step 3: Build Combo (illustrated headstone cards, live pure-Java headstone preview, upsell add-ons)
 * - Step 4: Guest & Occupant Details (short focused checkout form)
 * Paired with a persistent right-hand Order Tray.
 */
public final class CustomizeOrderScreen {
    private CustomizeOrderScreen() {
    }

    public static Parent build(Navigator nav, Section section, Plot plot) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");

        final int[] currentStep = {3};
        VBox topArea = new VBox();
        Runnable refreshHeader = () -> topArea.getChildren().setAll(
                UiControls.kioskTopBar("Customize Order - " + plot.id(),
                        () -> {
                            if (currentStep[0] == 4) {
                                currentStep[0] = 3;
                            } else {
                                nav.back();
                            }
                        },
                        nav::goHome,
                        nav::recordLogoClick),
                UiControls.stepperBar(currentStep[0], "Choose Neighborhood", "Pick Plot", "Build Combo", "Guest Details", "Review")
        );

        PricePanel pricePanel = new PricePanel();
        final ComboBuilderPane[] comboHolder = new ComboBuilderPane[1];

        Runnable updatePrice = () -> {
            if (comboHolder[0] != null) {
                pricePanel.update(section,
                        section.name() + "  |  Plot " + plot.id(),
                        1,
                        comboHolder[0].selectedHeadstone(),
                        comboHolder[0].selectedAddOns());
            }
        };

        ComboBuilderPane comboPane = new ComboBuilderPane(plot.id(), updatePrice);
        comboHolder[0] = comboPane;
        CustomizationForm guestForm = new CustomizationForm(false, comboPane::setOccupantPreview);
        updatePrice.run();

        StackPane leftHost = new StackPane(comboPane.view());
        HBox.setHgrow(leftHost, Priority.ALWAYS);

        Button primaryBtn = UiControls.primaryButton("Next: Guest Details ->", () -> { });
        primaryBtn.setMaxWidth(Double.MAX_VALUE);

        Button secondaryStepBtn = UiControls.secondaryButton("<- Back to Combo", () -> { });
        secondaryStepBtn.setMaxWidth(Double.MAX_VALUE);

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> {
            comboPane.reset();
            guestForm.clearFields();
            nav.notifier().clearBanner();
        });
        clearBtn.setMaxWidth(Double.MAX_VALUE);

        ScrollPane[] scrollRef = new ScrollPane[1];

        Runnable showStep3 = () -> {
            currentStep[0] = 3;
            leftHost.getChildren().setAll(comboPane.view());
            primaryBtn.setText("Next: Guest Details ->");
            secondaryStepBtn.setVisible(false);
            secondaryStepBtn.setManaged(false);
            refreshHeader.run();
            if (scrollRef[0] != null) {
                scrollRef[0].setVvalue(0);
            }
        };

        Runnable showStep4 = () -> {
            if (!comboPane.validateEpitaph()) {
                nav.notifier().showErrorBanner("Please fix the epitaph before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            currentStep[0] = 4;
            leftHost.getChildren().setAll(guestForm.view());
            primaryBtn.setText("Review & Place Order ->");
            secondaryStepBtn.setVisible(true);
            secondaryStepBtn.setManaged(true);
            refreshHeader.run();
            if (scrollRef[0] != null) {
                scrollRef[0].setVvalue(0);
            }
        };

        Runnable submitOrder = () -> {
            if (!guestForm.validateAll(true) || !comboPane.validateEpitaph()) {
                nav.notifier().showErrorBanner("Please fix the highlighted fields before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            Money total = pricePanel.update(section, plot.id(), 1,
                    comboPane.selectedHeadstone(), comboPane.selectedAddOns());
            OrderDraft draft = new OrderDraft(
                    section,
                    List.of(plot),
                    Validator.requireText("buyerName", guestForm.buyerName()),
                    Validator.normalizePhone("contactNumber", guestForm.contactNumber()),
                    List.of(Validator.requireText("occupantName", guestForm.occupantText())),
                    comboPane.selectedHeadstone(),
                    Validator.validateEpitaph(comboPane.epitaph()),
                    comboPane.selectedAddOns(),
                    false,
                    total
            );
            nav.push(() -> OrderConfirmScreen.build(nav, draft));
        };

        // Wire top bar Back button cleanly when switching between steps
        Runnable rebuildTop = () -> topArea.getChildren().setAll(
                UiControls.kioskTopBar("Customize Order - " + plot.id(),
                        () -> {
                            if (currentStep[0] == 4) {
                                showStep3.run();
                            } else {
                                nav.back();
                            }
                        },
                        nav::goHome,
                        nav::recordLogoClick),
                UiControls.stepperBar(currentStep[0], "Choose Neighborhood", "Pick Plot", "Build Combo", "Guest Details", "Review")
        );

        secondaryStepBtn.setOnAction(e -> {
            showStep3.run();
            rebuildTop.run();
        });
        primaryBtn.setOnAction(e -> {
            if (currentStep[0] == 3) {
                showStep4.run();
                rebuildTop.run();
            } else {
                submitOrder.run();
            }
        });

        VBox rightCol = new VBox(14, pricePanel.view(), primaryBtn, secondaryStepBtn, clearBtn);
        rightCol.setAlignment(Pos.TOP_CENTER);

        HBox body = new HBox(24, leftHost, rightCol);
        body.setPadding(new Insets(20, 36, 32, 36));
        body.setAlignment(Pos.TOP_LEFT);

        ScrollPane scroll = UiControls.cleanScroll(body);
        scrollRef[0] = scroll;

        showStep3.run();
        rebuildTop.run();
        root.setTop(topArea);
        root.setCenter(scroll);
        return root;
    }
}
