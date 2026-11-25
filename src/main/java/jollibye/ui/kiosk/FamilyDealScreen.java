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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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
 * S07: Family Meal Deal builder selecting 2 to 6 adjacent plots from a row LinkedList (REQ-064, D-10, D-11).
 */
public final class FamilyDealScreen {
    private FamilyDealScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Family Meal Deal Builder", nav::back, nav::goHome, nav::recordLogoClick));

        Label subtitle = new Label(Copy.FAMILY_SUBTITLE);
        subtitle.getStyleClass().addAll("body", "muted");
        subtitle.setWrapText(true);

        ComboBox<Section> sectionBox = new ComboBox<>();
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
        HBox countBar = new HBox(10);
        countBar.setAlignment(Pos.CENTER_LEFT);
        final int[] plotCount = {4};
        for (int n = Catalog.FAMILY_DEAL_MIN_PLOTS; n <= Catalog.FAMILY_DEAL_MAX_PLOTS; n++) {
            final int countVal = n;
            ToggleButton tb = new ToggleButton(n + " Plots" + (n >= 3 ? " (10% off)" : ""));
            tb.getStyleClass().add("chip");
            tb.setToggleGroup(countGroup);
            if (n == 4) {
                tb.setSelected(true);
            }
            tb.setUserData(countVal);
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
        final CustomizationForm[] formHolder = new CustomizationForm[1];

        Runnable updatePrice = () -> {
            Section sec = sectionBox.getValue();
            List<Plot> chosen = runBox.getValue();
            if (sec == null || formHolder[0] == null) {
                return;
            }
            String summary = (chosen == null || chosen.isEmpty())
                    ? "No adjacent run available for " + plotCount[0] + " plots in " + sec.name()
                    : chosen.get(0).id() + " .. " + chosen.get(chosen.size() - 1).id() + " (" + chosen.size() + " plots)";
            pricePanel.update(sec, summary, plotCount[0], formHolder[0].selectedHeadstone(), formHolder[0].selectedAddOns());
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

        CustomizationForm form = new CustomizationForm(true, updatePrice);
        formHolder[0] = form;

        sectionBox.setOnAction(e -> refreshRuns.run());
        runBox.setOnAction(e -> updatePrice.run());
        countGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT != null) {
                plotCount[0] = (Integer) newT.getUserData();
                refreshRuns.run();
            }
        });
        refreshRuns.run();

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> form.clearFields(updatePrice));
        clearBtn.setMaxWidth(Double.MAX_VALUE);

        Button reviewBtn = UiControls.primaryButton("Review Family Deal", () -> {
            List<Plot> chosen = runBox.getValue();
            if (chosen == null || chosen.size() < Catalog.FAMILY_DEAL_MIN_PLOTS) {
                UiControls.setFieldError(runBox, runErr, "Please choose an available adjacent plot group.");
                return;
            }
            if (!form.validateAll(false)) {
                nav.notifier().showErrorBanner("Please fix the highlighted fields before continuing.");
                return;
            }
            nav.notifier().clearBanner();
            Section sec = sectionBox.getValue();
            Money total = pricePanel.update(sec, chosen.get(0).id() + " .. " + chosen.get(chosen.size() - 1).id(),
                    chosen.size(), form.selectedHeadstone(), form.selectedAddOns());
            List<String> occupants = parseOccupants(form.occupantText(), chosen.size());
            OrderDraft draft = new OrderDraft(
                    sec, chosen,
                    Validator.requireText("buyerName", form.buyerName()),
                    Validator.normalizePhone("contactNumber", form.contactNumber()),
                    occupants,
                    form.selectedHeadstone(),
                    Validator.validateEpitaph(form.epitaph()),
                    form.selectedAddOns(),
                    chosen.size() >= Catalog.FAMILY_DISCOUNT_MIN_PLOTS,
                    total
            );
            nav.push(() -> OrderConfirmScreen.build(nav, draft));
        });
        reviewBtn.setMaxWidth(Double.MAX_VALUE);

        VBox selectorCard = UiControls.card(
                subtitle,
                UiControls.fieldGroup("Section", sectionBox, new Label(), null),
                new VBox(8, new Label("How many adjacent plots?"), countBar),
                UiControls.fieldGroup("Available Adjacent Plots (Row LinkedList)", runBox, runErr,
                        "Found by walking each row's LinkedList in physical order.")
        );
        VBox formCard = UiControls.card(form.view());
        VBox leftCol = new VBox(24, selectorCard, formCard);
        HBox.setHgrow(leftCol, Priority.ALWAYS);

        VBox rightCol = new VBox(20, pricePanel.view(), reviewBtn, clearBtn);
        rightCol.setAlignment(Pos.TOP_CENTER);

        HBox body = new HBox(32, leftCol, rightCol);
        body.setPadding(new Insets(32, 64, 48, 64));

        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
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
