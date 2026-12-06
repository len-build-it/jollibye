package jollibye.ui.kiosk;

import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import jollibye.domain.Catalog;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Step 1 of S07 Family Meal Deal (Pick Plots): section selector, 2-to-6 plot count chips,
 * Row LinkedList adjacent-run selector, and the Kitchen order rail visualization.
 */
public final class FamilyPlotPickerPane {
    private static final String LINKED_LIST_LABEL = "Available Adjacent Plots (Row LinkedList)";
    private static final String LINKED_LIST_HELP = "Found by walking each row's LinkedList in physical order.";

    private final Navigator nav;
    private final VBox card;
    private final Label lead;
    private final ComboBox<Section> sectionBox;
    private final ComboBox<List<Plot>> runBox;
    private final Label runErr = new Label();
    private final OrderRailStrip orderRail = new OrderRailStrip();
    private final Runnable onChange;
    private int plotCount = 4;

    public FamilyPlotPickerPane(Navigator nav, Runnable onChange) {
        this.nav = nav;
        this.onChange = onChange;

        this.lead = UiControls.wrapLabel(
                "Family Meal Deal: 2 to 6 plots side by side, 10% off the base price for 3 or more.", "body", "muted");
        this.sectionBox = buildSectionBox(nav);
        this.runBox = buildRunBox();

        ToggleGroup countGroup = new ToggleGroup();
        HBox countBar = new HBox(10);
        countBar.setAlignment(Pos.CENTER_LEFT);
        for (int n = Catalog.FAMILY_DEAL_MIN_PLOTS; n <= Catalog.FAMILY_DEAL_MAX_PLOTS; n++) {
            ToggleButton tb = new ToggleButton(n + " plots");
            tb.getStyleClass().add("chip");
            tb.setMinWidth(Region.USE_PREF_SIZE);
            tb.setToggleGroup(countGroup);
            tb.setUserData(n);
            if (n == plotCount) {
                tb.setSelected(true);
            }
            countBar.getChildren().add(tb);
        }

        sectionBox.setOnAction(e -> refreshRuns());
        runBox.setOnAction(e -> syncRailAndNotify());
        countGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null && oldT != null) {
                oldT.setSelected(true);
            } else if (newT != null) {
                plotCount = (Integer) newT.getUserData();
                refreshRuns();
            }
        });

        Label countTitle = new Label("How many adjacent plots?");
        countTitle.getStyleClass().add("field-label");
        Label discountNote = new Label("10% off for 3 or more");
        discountNote.getStyleClass().addAll("body", "muted");
        HBox countHead = new HBox(10, countTitle, discountNote);
        countHead.setAlignment(Pos.BASELINE_LEFT);

        this.card = new VBox(14,
                lead,
                UiControls.fieldGroup("Section", sectionBox, new Label(), null),
                new VBox(8, countHead, countBar),
                UiControls.fieldGroup(LINKED_LIST_LABEL, runBox, runErr, LINKED_LIST_HELP),
                orderRail.view()
        );
        card.getStyleClass().add("card");
        card.setStyle("-fx-padding: 20px 26px;");
        card.setMinSize(0, 0);
        HBox.setHgrow(card, Priority.ALWAYS);

        refreshRuns();
    }

    public VBox view() {
        return card;
    }

    public Section selectedSection() {
        return sectionBox.getValue();
    }

    public List<Plot> selectedRun() {
        return runBox.getValue();
    }

    public int plotCount() {
        return plotCount;
    }

    public void showMissingRunError() {
        UiControls.setFieldError(runBox, runErr, "Please choose an available adjacent plot group.");
    }

    public void setCompact(boolean compact) {
        lead.setVisible(!compact);
        lead.setManaged(!compact);
        card.setSpacing(compact ? 8 : 16);
        card.setStyle(compact ? "-fx-padding: 12px 18px;" : "-fx-padding: 22px 28px;");
        sectionBox.setPrefHeight(compact ? 48 : 60);
        runBox.setPrefHeight(compact ? 48 : 60);
        orderRail.setCompact(compact);
    }

    private void refreshRuns() {
        Section sec = sectionBox.getValue();
        runBox.getItems().clear();
        if (sec != null) {
            List<List<Plot>> runs = nav.services().booking().findAdjacentAvailableRuns(sec.id(), plotCount);
            runBox.getItems().addAll(runs);
            if (!runs.isEmpty()) {
                runBox.setValue(runs.get(0));
                UiControls.setFieldError(runBox, runErr, null);
            } else {
                runBox.setValue(null);
                UiControls.setFieldError(runBox, runErr,
                        "No " + plotCount + " adjacent available plots left in " + sec.name() + ".");
            }
        }
        syncRailAndNotify();
    }

    private void syncRailAndNotify() {
        Section sec = sectionBox.getValue();
        List<Plot> chosen = runBox.getValue();
        if (sec != null) {
            Map<Integer, LinkedList<Plot>> rows = nav.services().state().rowsForSection(sec.id());
            if (chosen != null && !chosen.isEmpty()) {
                int rowNum = chosen.get(0).row();
                orderRail.render(rowNum, rows.get(rowNum), chosen);
            } else {
                List<Integer> rowNums = nav.services().state().sortedRowNumbers(sec.id());
                int firstRow = rowNums.isEmpty() ? 1 : rowNums.get(0);
                orderRail.render(firstRow, rows.get(firstRow), List.of());
            }
        }
        if (onChange != null) {
            onChange.run();
        }
    }

    private static ComboBox<Section> buildSectionBox(Navigator nav) {
        ComboBox<Section> box = new ComboBox<>();
        box.setMaxWidth(Double.MAX_VALUE);
        box.getItems().addAll(nav.services().state().sections());
        box.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Section s) {
                return s == null ? "" : s.name() + " (" + s.id() + ") - " + s.basePrice().format() + " per plot";
            }

            @Override
            public Section fromString(String s) {
                return null;
            }
        });
        Section famt = nav.services().state().findSection("FAMT");
        box.setValue(famt != null ? famt : (box.getItems().isEmpty() ? null : box.getItems().get(0)));
        return box;
    }

    private static ComboBox<List<Plot>> buildRunBox() {
        ComboBox<List<Plot>> box = new ComboBox<>();
        box.setMaxWidth(Double.MAX_VALUE);
        box.setConverter(new javafx.util.StringConverter<>() {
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
        return box;
    }
}
