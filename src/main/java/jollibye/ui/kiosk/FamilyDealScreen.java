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
import jollibye.domain.Catalog;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.domain.ValidationException;
import jollibye.domain.Validator;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.ArrayList;
import java.util.List;

/**
 * S07: Four-step Family Meal Deal builder (Pick Plots -> Build Combo -> Family Details -> Review).
 * Step 1 delegates to FamilyPlotPickerPane with OrderRailStrip; Step 2 reuses ComboBuilderPane's
 * three-column S05 layout; Step 3 shows family contact/occupant details; Step 4 opens OrderConfirmScreen.
 */
public final class FamilyDealScreen {
    private FamilyDealScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");

        final int[] currentStep = {1};
        VBox topArea = new VBox();

        PricePanel pricePanel = new PricePanel();
        final ComboBuilderPane[] comboHolder = new ComboBuilderPane[1];
        final FamilyPlotPickerPane[] pickerHolder = new FamilyPlotPickerPane[1];

        Button primaryBtn = UiControls.primaryArrowButton("Next: Build Combo", () -> { });
        primaryBtn.getStyleClass().add("btn-xl");
        primaryBtn.setMaxWidth(Double.MAX_VALUE);

        Button backStepBtn = UiControls.secondaryBackButton("Back to Plots", () -> { });
        backStepBtn.setMaxWidth(Double.MAX_VALUE);

        Runnable updateTray = () -> {
            if (pickerHolder[0] == null || comboHolder[0] == null) {
                return;
            }
            Section sec = pickerHolder[0].selectedSection();
            List<Plot> chosen = pickerHolder[0].selectedRun();
            int count = pickerHolder[0].plotCount();
            if (sec == null) {
                return;
            }
            boolean hasRun = chosen != null && !chosen.isEmpty();
            String summary = hasRun
                    ? chosen.get(0).id() + " to " + shortPos(chosen.get(chosen.size() - 1)) + " · " + chosen.size() + " plots"
                    : "No adjacent run for " + count + " plots in " + sec.name();
            comboHolder[0].setPlotReference(hasRun
                    ? chosen.get(0).id() + " .. " + chosen.get(chosen.size() - 1).id()
                    : sec.id());

            if (currentStep[0] == 1) {
                pricePanel.update(sec, hasRun ? summary : "No plots selected", hasRun ? count : 0,
                        null, null, "Headstone and add-ons come next");
                primaryBtn.setDisable(!hasRun);
            } else {
                pricePanel.update(sec, summary, count,
                        comboHolder[0].selectedHeadstone(), comboHolder[0].selectedAddOns());
                primaryBtn.setDisable(false);
            }
        };

        ComboBuilderPane comboPane = new ComboBuilderPane("FAMT", updateTray);
        comboHolder[0] = comboPane;
        FamilyPlotPickerPane picker = new FamilyPlotPickerPane(nav, updateTray);
        pickerHolder[0] = picker;
        CustomizationForm guestForm = new CustomizationForm(true, comboPane::setOccupantPreview);

        GridPane comboColumns = new GridPane();
        comboColumns.setHgap(18);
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

        VBox step3Wrap = new VBox(guestForm.view());
        step3Wrap.setAlignment(Pos.TOP_CENTER);
        step3Wrap.setMinWidth(0);
        HBox.setHgrow(step3Wrap, Priority.ALWAYS);

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> {
            comboPane.reset();
            guestForm.clearFields();
            nav.notifier().clearBanner();
        });
        clearBtn.setMaxWidth(Double.MAX_VALUE);

        VBox rightCol = new VBox(14, pricePanel.view(), UiControls.spacer(), primaryBtn, backStepBtn, clearBtn);
        rightCol.setAlignment(Pos.TOP_CENTER);
        rightCol.setMinWidth(290);
        rightCol.setPrefWidth(350);
        rightCol.setMaxWidth(420);

        HBox body = new HBox(20, picker.view(), rightCol);
        body.setPadding(new Insets(18, 32, 20, 32));
        body.setMinSize(0, 0);

        Runnable[] showStep1Ref = new Runnable[1];
        Runnable[] showStep2Ref = new Runnable[1];

        Runnable rebuildTop = () -> topArea.getChildren().setAll(
                UiControls.kioskTopBar("Family Meal Deal Builder", () -> {
                    if (currentStep[0] == 3) { showStep2Ref[0].run(); }
                    else if (currentStep[0] == 2) { showStep1Ref[0].run(); }
                    else { nav.back(); }
                }, nav::goHome, nav::recordLogoClick),
                UiControls.stepperBar(currentStep[0], "Pick Plots", "Build Combo", "Family Details", "Review")
        );

        Runnable showStep1 = () -> {
            currentStep[0] = 1;
            body.getChildren().setAll(picker.view(), rightCol);
            primaryBtn.setText("Next: Build Combo");
            UiControls.applyForwardArrow(primaryBtn, "#FFFFFF");
            backStepBtn.setVisible(false);
            backStepBtn.setManaged(false);
            updateTray.run();
            rebuildTop.run();
        };
        showStep1Ref[0] = showStep1;

        Runnable showStep2 = () -> {
            List<Plot> chosen = picker.selectedRun();
            if (chosen == null || chosen.size() < Catalog.FAMILY_DEAL_MIN_PLOTS) {
                picker.showMissingRunError();
                nav.notifier().showErrorBanner("Please pick a section with enough adjacent available plots.");
                return;
            }
            nav.notifier().clearBanner();
            currentStep[0] = 2;
            body.getChildren().setAll(comboColumns, rightCol);
            primaryBtn.setText("Next: Family Details");
            UiControls.applyForwardArrow(primaryBtn, "#FFFFFF");
            backStepBtn.setText("Back to Plots");
            backStepBtn.setVisible(true);
            backStepBtn.setManaged(true);
            updateTray.run();
            rebuildTop.run();
        };
        showStep2Ref[0] = showStep2;

        Runnable showStep3 = () -> {
            if (!comboPane.validateEpitaph()) {
                nav.notifier().showErrorBanner("Please fix the epitaph before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            currentStep[0] = 3;
            body.getChildren().setAll(step3Wrap, rightCol);
            primaryBtn.setText("Review Family Deal");
            UiControls.applyForwardArrow(primaryBtn, "#FFFFFF");
            backStepBtn.setText("Back to Combo");
            backStepBtn.setVisible(true);
            backStepBtn.setManaged(true);
            updateTray.run();
            rebuildTop.run();
        };

        backStepBtn.setOnAction(e -> { if (currentStep[0] == 3) { showStep2.run(); } else { showStep1.run(); } });
        primaryBtn.setOnAction(e -> {
            if (currentStep[0] == 1) { showStep2.run(); }
            else if (currentStep[0] == 2) { showStep3.run(); }
            else { submitFamilyDeal(nav, picker.selectedSection(), picker.selectedRun(), comboPane, guestForm, pricePanel, showStep1); }
        });

        root.heightProperty().addListener((obs, o, newH) -> {
            boolean compact = newH.doubleValue() <= 800;
            picker.setCompact(compact);
            comboPane.setCompact(compact);
            pricePanel.setCompact(compact);
            body.setPadding(compact ? new Insets(12, 24, 14, 24) : new Insets(22, 32, 24, 32));
            body.setSpacing(compact ? 16 : 22);
            comboColumns.setHgap(compact ? 14 : 22);
            rightCol.setSpacing(compact ? 10 : 14);
            primaryBtn.setStyle(compact ? "-fx-font-size: 19px; -fx-min-height: 66px; -fx-padding: 0 18px;" : "");
        });
        root.widthProperty().addListener((obs, o, newW) -> {
            double w = newW.doubleValue();
            double rightW = Math.max(280, Math.min(410, w * 0.22));
            rightCol.setMinWidth(rightW);
            rightCol.setPrefWidth(rightW);
            rightCol.setMaxWidth(rightW);
        });

        showStep1.run();
        root.setTop(topArea);
        root.setCenter(body);
        return root;
    }

    private static void submitFamilyDeal(
            Navigator nav, Section sec, List<Plot> chosen, ComboBuilderPane comboPane,
            CustomizationForm guestForm, PricePanel pricePanel, Runnable fallbackToStep1
    ) {
        if (chosen == null || chosen.size() < Catalog.FAMILY_DEAL_MIN_PLOTS) {
            fallbackToStep1.run();
            return;
        }
        if (!guestForm.validateAll(false) || !comboPane.validateEpitaph()) {
            nav.notifier().showErrorBanner("Please fix the highlighted fields before continuing.");
            return;
        }
        List<String> occupants;
        try {
            occupants = parseOccupants(guestForm.occupantText(), chosen.size());
        } catch (ValidationException ex) {
            guestForm.setOccupantError(ex.getMessage());
            nav.notifier().showErrorBanner("Please fix the highlighted fields before continuing.");
            return;
        }
        nav.notifier().clearBanner();
        Money total = pricePanel.update(sec,
                chosen.get(0).id() + " to " + shortPos(chosen.get(chosen.size() - 1)) + " · " + chosen.size() + " plots",
                chosen.size(), comboPane.selectedHeadstone(), comboPane.selectedAddOns());
        OrderDraft draft = new OrderDraft(
                sec, chosen,
                Validator.requireText("buyerName", guestForm.buyerName()),
                Validator.normalizePhone("contactNumber", guestForm.contactNumber()),
                occupants,
                comboPane.selectedHeadstone(),
                Validator.validateEpitaph(comboPane.epitaph()),
                comboPane.selectedAddOns(),
                chosen.size() >= Catalog.FAMILY_DISCOUNT_MIN_PLOTS,
                total
        );
        nav.push(() -> OrderConfirmScreen.build(nav, draft));
    }

    private static String shortPos(Plot plot) {
        return String.format("R%d-%02d", plot.row(), plot.position());
    }

    private static List<String> parseOccupants(String raw, int count) {
        List<String> entered = new ArrayList<>();
        if (raw != null && !raw.isBlank()) {
            for (String part : raw.split(",", -1)) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) { entered.add(trimmed); }
            }
        }
        if (entered.size() > count) {
            throw new ValidationException("occupantName",
                    "You entered " + entered.size() + " names for " + count + " plots.");
        }
        List<String> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(i < entered.size() ? entered.get(i) : "To be determined");
        }
        return result;
    }
}
