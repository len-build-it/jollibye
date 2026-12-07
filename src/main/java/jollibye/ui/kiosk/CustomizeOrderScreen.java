package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.domain.Validator;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.List;

/**
 * S05 & S06: Guided Customize Order flow:
 * - Step 3: Build Combo in three non-scrolling columns (headstone/preview/epitaph/ribbons,
 *   5 tappable add-on rows, Order Tray + actions).
 * - Step 4: Guest & Occupant Details beside the persistent Order Tray.
 */
public final class CustomizeOrderScreen {
    private CustomizeOrderScreen() {
    }

    public static Parent build(Navigator nav, Section section, Plot plot) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");

        final int[] currentStep = {3};
        VBox topArea = new VBox();

        PricePanel pricePanel = new PricePanel();
        final ComboBuilderPane[] comboHolder = new ComboBuilderPane[1];

        Runnable updatePrice = () -> {
            if (comboHolder[0] != null) {
                pricePanel.update(section,
                        section.name() + " · " + plot.id(),
                        1,
                        comboHolder[0].selectedHeadstone(),
                        comboHolder[0].selectedAddOns());
            }
        };

        ComboBuilderPane comboPane = new ComboBuilderPane(plot.id(), updatePrice);
        comboHolder[0] = comboPane;
        CustomizationForm guestForm = new CustomizationForm(false, comboPane::setOccupantPreview);
        updatePrice.run();

        Button primaryBtn = UiControls.primaryArrowButton("Next: Guest Details", () -> { });
        primaryBtn.getStyleClass().add("btn-xl");
        primaryBtn.setMaxWidth(Double.MAX_VALUE);

        Button backStepBtn = UiControls.secondaryBackButton("Back to Combo", () -> { });
        backStepBtn.setMaxWidth(Double.MAX_VALUE);

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> {
            comboPane.reset();
            guestForm.clearFields();
            nav.notifier().clearBanner();
        });
        clearBtn.setMaxWidth(Double.MAX_VALUE);

        VBox rightCol = new VBox(14, pricePanel.view(), UiControls.spacer(), primaryBtn, backStepBtn, clearBtn);
        rightCol.setAlignment(Pos.TOP_CENTER);
        rightCol.setMinWidth(290);
        rightCol.setPrefWidth(340);
        rightCol.setMaxWidth(420);

        GridPane comboColumns = new GridPane();
        comboColumns.setHgap(20);
        comboColumns.setMinSize(0, 0);
        HBox.setHgrow(comboColumns, Priority.ALWAYS);

        ColumnConstraints colA = new ColumnConstraints();
        colA.setPercentWidth(58);
        colA.setHgrow(Priority.ALWAYS);
        ColumnConstraints colB = new ColumnConstraints();
        colB.setPercentWidth(42);
        colB.setHgrow(Priority.ALWAYS);
        comboColumns.getColumnConstraints().addAll(colA, colB);

        RowConstraints fullRow = new RowConstraints();
        fullRow.setPercentHeight(100);
        fullRow.setVgrow(Priority.ALWAYS);
        comboColumns.getRowConstraints().add(fullRow);

        comboColumns.add(comboPane.leftColumn(), 0, 0);
        comboColumns.add(comboPane.middleColumn(), 1, 0);

        HBox step3Body = new HBox(20, comboColumns, rightCol);
        step3Body.setPadding(new Insets(18, 32, 20, 32));
        step3Body.setMinSize(0, 0);

        VBox step4Wrap = new VBox(guestForm.view());
        step4Wrap.setAlignment(Pos.TOP_CENTER);
        step4Wrap.setMinWidth(0);
        HBox.setHgrow(step4Wrap, Priority.ALWAYS);

        Runnable[] rebuildTopRef = new Runnable[1];

        Runnable showStep3 = () -> {
            currentStep[0] = 3;
            step3Body.getChildren().setAll(comboColumns, rightCol);
            primaryBtn.setText("Next: Guest Details");
            UiControls.applyForwardArrow(primaryBtn, "#FFFFFF");
            backStepBtn.setVisible(false);
            backStepBtn.setManaged(false);
            if (rebuildTopRef[0] != null) {
                rebuildTopRef[0].run();
            }
        };

        Runnable showStep4 = () -> {
            if (!comboPane.validateEpitaph()) {
                nav.notifier().showErrorBanner("Please fix the epitaph before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            currentStep[0] = 4;
            step3Body.getChildren().setAll(step4Wrap, rightCol);
            primaryBtn.setText("Review & Place Order");
            UiControls.applyForwardArrow(primaryBtn, "#FFFFFF");
            backStepBtn.setVisible(true);
            backStepBtn.setManaged(true);
            if (rebuildTopRef[0] != null) {
                rebuildTopRef[0].run();
            }
        };

        Runnable submitOrder = () -> {
            if (!guestForm.validateAll(true) || !comboPane.validateEpitaph()) {
                nav.notifier().showErrorBanner("Please fix the highlighted fields before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            Money total = pricePanel.update(section, section.name() + " · " + plot.id(), 1,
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

        rebuildTopRef[0] = () -> topArea.getChildren().setAll(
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

        backStepBtn.setOnAction(e -> showStep3.run());
        primaryBtn.setOnAction(e -> {
            if (currentStep[0] == 3) {
                showStep4.run();
            } else {
                submitOrder.run();
            }
        });

        root.heightProperty().addListener((obs, o, newH) -> {
            boolean compact = newH.doubleValue() <= 800;
            comboPane.setCompact(compact);
            pricePanel.setCompact(compact);
            step3Body.setPadding(compact ? new Insets(12, 24, 14, 24) : new Insets(22, 32, 24, 32));
            step3Body.setSpacing(compact ? 16 : 22);
            comboColumns.setHgap(compact ? 14 : 22);
            rightCol.setSpacing(compact ? 10 : 14);
            primaryBtn.setStyle(compact ? "-fx-font-size: 19px; -fx-min-height: 66px; -fx-padding: 0 18px;" : "");
        });
        root.widthProperty().addListener((obs, o, newW) -> {
            double w = newW.doubleValue();
            double rightW = Math.max(280, Math.min(410, w * 0.215));
            rightCol.setMinWidth(rightW);
            rightCol.setPrefWidth(rightW);
            rightCol.setMaxWidth(rightW);
        });

        showStep3.run();
        root.setTop(topArea);
        root.setCenter(step3Body);
        return root;
    }
}
