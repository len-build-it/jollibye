package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * S04: Plot Map drawing each row from its LinkedList<Plot> in physical order (REQ-061),
 * paired with a visual Section & Selected Plot preview panel on the right.
 */
public final class PlotMapScreen {
    private PlotMapScreen() {
    }

    public static Parent build(Navigator nav, Section section) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");

        VBox topArea = new VBox(
                UiControls.kioskTopBar(section.name() + " (" + section.id() + ")",
                        nav::back, nav::goHome, nav::recordLogoClick),
                UiControls.stepperBar(2, "Choose Neighborhood", "Pick Plot", "Build Combo", "Guest Details", "Review")
        );
        root.setTop(topArea);

        final Plot[] selected = {null};
        Map<String, Button> plotButtons = new HashMap<>();

        Label selectedBadge = UiControls.badge("No plot selected yet", "badge-sample");
        Label selectedDetail = UiControls.wrapLabel("Tap any blue Available plot on the row map to select your resting spot.", "small", "muted");

        Button continueBtn = UiControls.primaryButton("Build Your Combo ->", () -> {
            if (selected[0] != null) {
                nav.push(() -> CustomizeOrderScreen.build(nav, section, selected[0]));
            }
        });
        continueBtn.setMaxWidth(Double.MAX_VALUE);
        continueBtn.setDisable(true);

        Label legendLabel = new Label("Legend:");
        legendLabel.getStyleClass().add("field-label");
        FlowPane legend = new FlowPane(10, 8,
                legendLabel,
                UiControls.badge("Available", "badge-available"),
                UiControls.badge("Reserved", "badge-reserved"),
                UiControls.badge("Occupied", "badge-occupied"),
                UiControls.badge("Selected", "badge-sold-out")
        );
        legend.setAlignment(Pos.CENTER_LEFT);

        VBox rowsBox = new VBox(12);
        for (int rowNum : nav.services().state().sortedRowNumbers(section.id())) {
            LinkedList<Plot> rowPlots = nav.services().state().rowsForSection(section.id()).get(rowNum);
            if (rowPlots == null) {
                continue;
            }
            Label rowLabel = new Label("Row " + rowNum);
            rowLabel.getStyleClass().add("field-label");
            rowLabel.setMinWidth(68);

            FlowPane rowCells = new FlowPane(8, 8);
            rowCells.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(rowCells, Priority.ALWAYS);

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
                        selectedBadge.setText("Selected: " + plot.id());
                        selectedBadge.getStyleClass().setAll("badge", "badge-sold-out");
                        selectedDetail.setText("Row " + plot.row() + ", Position " + plot.position()
                                + " in " + section.name() + ". Ready to pick a headstone & add-ons!");
                        continueBtn.setDisable(false);
                    });
                } else {
                    cell.setDisable(true);
                }
                rowCells.getChildren().add(cell);
            }
            HBox rowStrip = new HBox(12, rowLabel, rowCells);
            rowStrip.setAlignment(Pos.CENTER_LEFT);
            rowsBox.getChildren().add(rowStrip);
        }

        VBox mapCard = UiControls.card(legend, new Separator(), rowsBox);
        HBox.setHgrow(mapCard, Priority.ALWAYS);

        VBox sideCard = buildSectionPreviewPanel(section, selectedBadge, selectedDetail, continueBtn);

        HBox body = new HBox(24, mapCard, sideCard);
        body.setPadding(new Insets(20, 36, 28, 36));
        body.setAlignment(Pos.TOP_LEFT);

        ScrollPane scroll = UiControls.cleanScroll(body);
        root.setCenter(scroll);
        return root;
    }

    private static VBox buildSectionPreviewPanel(
            Section section, Label selectedBadge, Label selectedDetail, Button continueBtn
    ) {
        ProductCatalogUi.SectionMeta meta = ProductCatalogUi.section(section.id());
        Node visual = ProductCatalogUi.sectionVisual(section.id(), 286, 134, 12);

        Label secTitle = UiControls.wrapLabel(section.name(), "h3");
        Label price = new Label("Base lot: " + section.basePrice().format());
        price.getStyleClass().addAll("body-l", "price-red");
        Label tagline = UiControls.wrapLabel(meta.tagline(), "caption");

        VBox highlights = new VBox(4);
        for (String h : meta.highlights()) {
            Label item = UiControls.wrapLabel("•  " + h, "caption");
            item.setStyle("-fx-text-fill: -jb-ink;");
            highlights.getChildren().add(item);
        }

        VBox card = UiControls.card(
                visual, secTitle, price, tagline, highlights,
                new Separator(), selectedBadge, selectedDetail, continueBtn
        );
        card.setSpacing(10);
        card.setStyle("-fx-padding: 16px;");
        card.setPrefWidth(322);
        card.setMinWidth(300);
        card.setMaxWidth(340);
        return card;
    }

    private static void applyStatusStyle(Button cell, PlotStatus status) {
        switch (status) {
            case AVAILABLE -> cell.getStyleClass().add("plot-available");
            case RESERVED -> cell.getStyleClass().add("plot-reserved");
            case OCCUPIED -> cell.getStyleClass().add("plot-occupied");
        }
    }
}
