package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.Catalog;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.domain.Validator;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.ArrayList;
import java.util.List;

/**
 * S07: Guided 2-step Family Meal Deal builder selecting 2 to 6 adjacent plots from a row LinkedList
 * with wrapping plot-count chips, visual combo builder, live headstone preview, and Order Tray (REQ-064, D-10, D-11).
 */
public final class FamilyDealScreen {
    private FamilyDealScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");

        final int[] currentStep = {1};
        VBox topArea = new VBox();

        Label subtitle = UiControls.wrapLabel(Copy.FAMILY_SUBTITLE, "body", "muted");

        ComboBox<Section> sectionBox = new ComboBox<>();
        sectionBox.setMaxWidth(Double.MAX_VALUE);
        sectionBox.getItems().addAll(nav.services().state().sections());
        sectionBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Section s) {
                return s == null ? "" : s.name() + " (" + s.id() + ") - " + s.basePrice().format();
            }

            @Override
            public Section fromString(String s) {
                return null;
            }
        });
        Section defaultSection = nav.services().state().findSection("FAMT");
        if (defaultSection == null && !sectionBox.getItems().isEmpty()) {
            defaultSection = sectionBox.getItems().get(0);
        }
        sectionBox.setValue(defaultSection);

        ToggleGroup countGroup = new ToggleGroup();
        FlowPane countBar = new FlowPane(10, 10);
        countBar.setAlignment(Pos.CENTER_LEFT);
        final int[] plotCount = {4};
        for (int n = Catalog.FAMILY_DEAL_MIN_PLOTS; n <= Catalog.FAMILY_DEAL_MAX_PLOTS; n++) {
            ToggleButton tb = new ToggleButton(n + " Plots" + (n >= 3 ? " (10% off)" : ""));
            tb.getStyleClass().add("chip");
            tb.setToggleGroup(countGroup);
            tb.setUserData(n);
            if (n == 4) {
                tb.setSelected(true);
            }
            countBar.getChildren().add(tb);
        }

        ComboBox<List<Plot>> runBox = new ComboBox<>();
        runBox.setMaxWidth(Double.MAX_VALUE);
        runBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(List<Plot> plots) {
                if (plots == null || plots.isEmpty()) {
                    return "";
                }
                Plot first = plots.get(0);
                Plot last = plots.get(plots.size() - 1);
                return "Row " + first.row() + ": " + first.id() + " to " + last.id() + " (" + plots.size() + " adjacent plots)";
            }

            @Override
            public List<Plot> fromString(String s) {
                return null;
            }
        });
        Label runErr = new Label();

        PricePanel pricePanel = new PricePanel();
        final ComboBuilderPane[] comboHolder = new ComboBuilderPane[1];

        Runnable updatePrice = () -> {
            Section sec = sectionBox.getValue();
            List<Plot> chosen = runBox.getValue();
            if (sec == null || comboHolder[0] == null) {
                return;
            }
            String summary = (chosen == null || chosen.isEmpty())
                    ? "No adjacent run for " + plotCount[0] + " plots in " + sec.name()
                    : chosen.get(0).id() + " .. " + chosen.get(chosen.size() - 1).id() + " (" + chosen.size() + " plots)";
            comboHolder[0].setPlotReference(chosen == null || chosen.isEmpty() ? sec.id() : chosen.get(0).id() + " .. " + chosen.get(chosen.size() - 1).id());
            pricePanel.update(sec, summary, plotCount[0],
                    comboHolder[0].selectedHeadstone(), comboHolder[0].selectedAddOns());
        };

        Runnable refreshRuns = () -> {
            Section sec = sectionBox.getValue();
            runBox.getItems().clear();
            if (sec != null) {
                List<List<Plot>> runs = nav.services().booking().findAdjacentAvailableRuns(sec.id(), plotCount[0]);
                runBox.getItems().addAll(runs);
                if (!runs.isEmpty()) {
                    runBox.setValue(runs.get(0));
                    UiControls.setFieldError(runBox, runErr, null);
                } else {
                    runBox.setValue(null);
                    UiControls.setFieldError(runBox, runErr,
                            "No " + plotCount[0] + " adjacent available plots left in " + sec.name() + ". Try another section or count.");
                }
            }
            updatePrice.run();
        };

        ComboBuilderPane comboPane = new ComboBuilderPane("FAMT", updatePrice);
        comboHolder[0] = comboPane;
        CustomizationForm guestForm = new CustomizationForm(true, comboPane::setOccupantPreview);

        sectionBox.setOnAction(e -> refreshRuns.run());
        runBox.setOnAction(e -> updatePrice.run());
        countGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null && oldT != null) {
                oldT.setSelected(true);
            } else if (newT != null) {
                plotCount[0] = (Integer) newT.getUserData();
                refreshRuns.run();
            }
        });
        refreshRuns.run();

        Label countTitle = new Label("How many adjacent plots?");
        countTitle.getStyleClass().add("field-label");
        VBox selectorCard = UiControls.card(
                subtitle,
                UiControls.fieldGroup("Section", sectionBox, new Label(), null),
                new VBox(6, countTitle, countBar),
                UiControls.fieldGroup("Available Adjacent Plots (Row LinkedList)", runBox, runErr,
                        "Found by walking each row's LinkedList in physical order.")
        );

        VBox step1Content = new VBox(18, selectorCard, comboPane.view());
        StackPane leftHost = new StackPane(step1Content);
        HBox.setHgrow(leftHost, Priority.ALWAYS);

        Button primaryBtn = UiControls.primaryButton("Next: Family Details ->", () -> { });
        primaryBtn.setMaxWidth(Double.MAX_VALUE);

        Button backStepBtn = UiControls.secondaryButton("<- Back to Bundle", () -> { });
        backStepBtn.setMaxWidth(Double.MAX_VALUE);

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> {
            comboPane.reset();
            guestForm.clearFields();
            nav.notifier().clearBanner();
        });
        clearBtn.setMaxWidth(Double.MAX_VALUE);

        ScrollPane[] scrollRef = new ScrollPane[1];

        Runnable rebuildTop = () -> topArea.getChildren().setAll(
                UiControls.kioskTopBar("Family Meal Deal Builder",
                        () -> {
                            if (currentStep[0] == 2) {
                                currentStep[0] = 1;
                                leftHost.getChildren().setAll(step1Content);
                                primaryBtn.setText("Next: Family Details ->");
                                backStepBtn.setVisible(false);
                                backStepBtn.setManaged(false);
                                if (scrollRef[0] != null) {
                                    scrollRef[0].setVvalue(0);
                                }
                                topArea.getChildren().set(1, UiControls.stepperBar(1, "Pick Plots & Combo", "Family Details", "Review"));
                            } else {
                                nav.back();
                            }
                        },
                        nav::goHome,
                        nav::recordLogoClick),
                UiControls.stepperBar(currentStep[0], "Pick Plots & Combo", "Family Details", "Review")
        );

        Runnable showStep1 = () -> {
            currentStep[0] = 1;
            leftHost.getChildren().setAll(step1Content);
            primaryBtn.setText("Next: Family Details ->");
            backStepBtn.setVisible(false);
            backStepBtn.setManaged(false);
            rebuildTop.run();
            if (scrollRef[0] != null) {
                scrollRef[0].setVvalue(0);
            }
        };

        Runnable showStep2 = () -> {
            List<Plot> chosen = runBox.getValue();
            if (chosen == null || chosen.size() < Catalog.FAMILY_DEAL_MIN_PLOTS) {
                UiControls.setFieldError(runBox, runErr, "Please choose an available adjacent plot group.");
                nav.notifier().showErrorBanner("Please pick a section with enough adjacent available plots.");
                return;
            }
            if (!comboPane.validateEpitaph()) {
                nav.notifier().showErrorBanner("Please fix the epitaph before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            currentStep[0] = 2;
            leftHost.getChildren().setAll(guestForm.view());
            primaryBtn.setText("Review Family Deal ->");
            backStepBtn.setVisible(true);
            backStepBtn.setManaged(true);
            rebuildTop.run();
            if (scrollRef[0] != null) {
                scrollRef[0].setVvalue(0);
            }
        };

        backStepBtn.setOnAction(e -> showStep1.run());
        primaryBtn.setOnAction(e -> {
            if (currentStep[0] == 1) {
                showStep2.run();
                return;
            }
            List<Plot> chosen = runBox.getValue();
            if (chosen == null || chosen.size() < Catalog.FAMILY_DEAL_MIN_PLOTS) {
                showStep1.run();
                return;
            }
            if (!guestForm.validateAll(false) || !comboPane.validateEpitaph()) {
                nav.notifier().showErrorBanner("Please fix the highlighted fields before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            Section sec = sectionBox.getValue();
            Money total = pricePanel.update(sec, chosen.get(0).id() + " .. " + chosen.get(chosen.size() - 1).id(),
                    chosen.size(), comboPane.selectedHeadstone(), comboPane.selectedAddOns());
            List<String> occupants = parseOccupants(guestForm.occupantText(), chosen.size());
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
        });

        VBox rightCol = new VBox(14, pricePanel.view(), primaryBtn, backStepBtn, clearBtn);
        rightCol.setAlignment(Pos.TOP_CENTER);

        HBox body = new HBox(24, leftHost, rightCol);
        body.setPadding(new Insets(20, 36, 32, 36));
        body.setAlignment(Pos.TOP_LEFT);

        ScrollPane scroll = UiControls.cleanScroll(body);
        scrollRef[0] = scroll;

        showStep1.run();
        root.setTop(topArea);
        root.setCenter(scroll);
        return root;
    }

    private static List<String> parseOccupants(String raw, int count) {
        List<String> result = new ArrayList<>(count);
        String[] parts = raw == null || raw.isBlank() ? new String[0] : raw.split(",");
        for (int i = 0; i < count; i++) {
            String name = i < parts.length ? parts[i].trim() : "";
            result.add(name.isEmpty() ? "To be determined" : name);
        }
        return result;
    }
}
