package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * S04: Plot Map drawing each row from its LinkedList<Plot> in physical order (REQ-061).
 */
public final class PlotMapScreen {
    private PlotMapScreen() {
    }

    public static Parent build(Navigator nav, Section section) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar(section.name() + " (" + section.id() + ")",
                nav::back, nav::goHome, nav::recordLogoClick));

        final Plot[] selected = {null};
        Map<String, Button> plotButtons = new HashMap<>();

        Label selectedInfo = new Label("Tap any Available plot below to pick your resting spot.");
        selectedInfo.getStyleClass().add("h3");

        Button continueBtn = UiControls.primaryButton("Customize Plot", () -> {
            if (selected[0] != null) {
                nav.push(() -> CustomizeOrderScreen.build(nav, section, selected[0]));
            }
        });
        continueBtn.setDisable(true);

        HBox legend = new HBox(16,
                new Label("Legend:"),
                UiControls.badge("Available", "badge-available"),
                UiControls.badge("Reserved", "badge-reserved"),
                UiControls.badge("Occupied", "badge-occupied"),
                UiControls.spacer(),
                new Label("Base price: " + section.basePrice().format())
        );
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setPadding(new Insets(16, 64, 12, 64));

        VBox rowsBox = new VBox(18);
        rowsBox.setPadding(new Insets(16, 64, 32, 64));

        for (int rowNum : nav.services().state().sortedRowNumbers(section.id())) {
            LinkedList<Plot> rowPlots = nav.services().state().rowsForSection(section.id()).get(rowNum);
            if (rowPlots == null) {
                continue;
            }
            Label rowLabel = new Label("Row " + rowNum);
            rowLabel.getStyleClass().add("h3");
            rowLabel.setMinWidth(100);

            HBox rowStrip = new HBox(12);
            rowStrip.setAlignment(Pos.CENTER_LEFT);
            rowStrip.getChildren().add(rowLabel);

            for (Plot plot : rowPlots) {
                Button cell = new Button(String.format("R%d-%02d", plot.row(), plot.position()));
                cell.getStyleClass().add("plot");
                applyStatusStyle(cell, plot.status());
                plotButtons.put(plot.id(), cell);

                if (plot.status() == PlotStatus.AVAILABLE) {
                    cell.setOnAction(e -> {
                        if (selected[0] != null) {
                            Button prev = plotButtons.get(selected[0].id());
                            if (prev != null) {
                                prev.getStyleClass().remove("plot-selected");
                                prev.getStyleClass().add("plot-available");
                            }
                        }
                        selected[0] = plot;
                        cell.getStyleClass().remove("plot-available");
                        cell.getStyleClass().add("plot-selected");
                        selectedInfo.setText("Selected: " + plot.id() + "  |  Base price: " + section.basePrice().format());
                        continueBtn.setDisable(false);
                    });
                } else {
                    cell.setDisable(true);
                }
                rowStrip.getChildren().add(cell);
            }
            rowsBox.getChildren().add(rowStrip);
        }

        VBox centerContent = new VBox(8, legend, rowsBox);
        ScrollPane scroll = new ScrollPane(centerContent);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scroll);

        HBox bottomBar = new HBox(24, selectedInfo, UiControls.spacer(), continueBtn);
        bottomBar.setAlignment(Pos.CENTER_LEFT);
        bottomBar.getStyleClass().add("kiosk-bar");
        root.setBottom(bottomBar);

        return root;
    }

    private static void applyStatusStyle(Button cell, PlotStatus status) {
        switch (status) {
            case AVAILABLE -> cell.getStyleClass().add("plot-available");
            case RESERVED -> cell.getStyleClass().add("plot-reserved");
            case OCCUPIED -> cell.getStyleClass().add("plot-occupied");
        }
    }
}
