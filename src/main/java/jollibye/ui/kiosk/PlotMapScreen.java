package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * S04: Plot Map drawing each row from its LinkedList<Plot> in physical order (REQ-061).
 * The 10x6 grid stretches to fill its card; reserved cells use a dashed honey border;
 * the selected cell gets a red fill with white and red rings; the side panel switches
 * cleanly between "No plot selected yet" and "Plot <ID> selected".
 */
public final class PlotMapScreen {
    private PlotMapScreen() {
    }

    public static Parent build(Navigator nav, Section section) {
        return build(nav, section, null);
    }

    /** Optional initialPlotId supports previewing the selected state directly in responsive checks. */
    public static Parent build(Navigator nav, Section section, String initialPlotId) {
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

        Label statusTitle = UiControls.wrapLabel("No plot selected yet");
        statusTitle.setStyle("-fx-font-size: 19px; -fx-font-weight: 800;");
        Label statusDetail = UiControls.wrapLabel("Tap any blue Available plot on the map.");
        statusDetail.setStyle("-fx-font-size: 15px;");
        VBox statusBox = new VBox(3, statusTitle, statusDetail);
        statusBox.getStyleClass().addAll("status-box", "status-box-none");

        Button continueBtn = UiControls.primaryButton("Pick a plot first", () -> {
            if (selected[0] != null) {
                nav.push(() -> CustomizeOrderScreen.build(nav, section, selected[0]));
            }
        });
        continueBtn.getStyleClass().add("btn-xl");
        continueBtn.setMaxWidth(Double.MAX_VALUE);
        continueBtn.setDisable(true);

        Runnable selectPlotAction = () -> {
            Plot chosen = selected[0];
            if (chosen == null) {
                return;
            }
            statusBox.getStyleClass().setAll("status-box", "status-box-picked");
            statusTitle.setText("Plot " + chosen.id() + " selected");
            statusDetail.setText(String.format("Row %d, plot %02d. Tap another plot to change.",
                    chosen.row(), chosen.position()));
            continueBtn.setText("Build Combo");
            UiControls.applyForwardArrow(continueBtn, "#FFFFFF");
            continueBtn.setDisable(false);
        };

        Label legendLabel = new Label("Legend:");
        legendLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 700;");
        HBox legend = new HBox(12,
                legendLabel,
                UiControls.badge("Available", "badge-available"),
                UiControls.badge("Reserved", "badge-reserved"),
                UiControls.badge("Occupied", "badge-occupied"),
                UiControls.badge("Selected", "badge-sold-out")
        );
        legend.setAlignment(Pos.CENTER_LEFT);

        List<Integer> rowNums = nav.services().state().sortedRowNumbers(section.id());
        Map<Integer, LinkedList<Plot>> rowsMap = nav.services().state().rowsForSection(section.id());
        int maxCols = 1;
        for (int rowNum : rowNums) {
            LinkedList<Plot> rowPlots = rowsMap.get(rowNum);
            if (rowPlots != null && rowPlots.size() > maxCols) {
                maxCols = rowPlots.size();
            }
        }

        GridPane board = new GridPane();
        board.setHgap(10);
        board.setVgap(10);
        board.setMinSize(0, 0);
        VBox.setVgrow(board, Priority.ALWAYS);

        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setMinWidth(66);
        labelCol.setPrefWidth(76);
        labelCol.setMaxWidth(84);
        board.getColumnConstraints().add(labelCol);

        for (int c = 0; c < maxCols; c++) {
            ColumnConstraints cellCol = new ColumnConstraints();
            cellCol.setHgrow(Priority.ALWAYS);
            cellCol.setFillWidth(true);
            board.getColumnConstraints().add(cellCol);
        }

        int gridRow = 0;
        for (int rowNum : rowNums) {
            LinkedList<Plot> rowPlots = rowsMap.get(rowNum);
            if (rowPlots == null) {
                continue;
            }
            RowConstraints rc = new RowConstraints();
            rc.setVgrow(Priority.ALWAYS);
            rc.setFillHeight(true);
            board.getRowConstraints().add(rc);

            Label rowLabel = new Label("Row " + rowNum);
            rowLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: 700; -fx-text-fill: -jb-ink;");
            board.add(rowLabel, 0, gridRow);

            int col = 1;
            for (Plot plot : rowPlots) {
                Button cell = new Button(String.format("R%d-%02d", plot.row(), plot.position()));
                cell.getStyleClass().add("plot");
                cell.setMaxWidth(Double.MAX_VALUE);
                cell.setMaxHeight(110);
                cell.setPrefWidth(0);
                applyStatusStyle(cell, plot.status());
                plotButtons.put(plot.id(), cell);

                if (plot.status() == PlotStatus.AVAILABLE) {
                    Runnable pickThis = () -> {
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
                        selectPlotAction.run();
                    };
                    cell.setOnAction(e -> pickThis.run());
                    if (initialPlotId != null && initialPlotId.equals(plot.id())) {
                        pickThis.run();
                    }
                } else {
                    cell.setDisable(true);
                }
                board.add(cell, col++, gridRow);
            }
            gridRow++;
        }

        VBox mapCard = new VBox(12, legend, board);
        mapCard.getStyleClass().add("card");
        mapCard.setStyle("-fx-padding: 18px 22px;");
        mapCard.setMinSize(0, 0);
        HBox.setHgrow(mapCard, Priority.ALWAYS);

        VBox highlightsBox = new VBox(4);
        StackPane sidePhoto = Images.responsiveCoverPane(
                ProductCatalogUi.section(section.id()).imagePath(), 480, 260, 14, 0.50);
        VBox sideCard = buildSectionPreviewPanel(section, sidePhoto, highlightsBox, statusBox, continueBtn);

        HBox body = new HBox(22, mapCard, sideCard);
        body.setPadding(new Insets(18, 32, 20, 32));
        body.setMinSize(0, 0);

        root.heightProperty().addListener((obs, o, newH) -> {
            double h = newH.doubleValue();
            boolean compact = h <= 800;
            body.setPadding(compact ? new Insets(12, 28, 14, 28) : new Insets(22, 32, 24, 32));
            mapCard.setStyle(compact ? "-fx-padding: 12px 18px;" : "-fx-padding: 20px 26px;");
            board.setVgap(compact ? 7 : 12);
            board.setHgap(compact ? 8 : 12);
            highlightsBox.setVisible(!compact);
            highlightsBox.setManaged(!compact);
            double photoH = compact ? 116 : 176;
            sidePhoto.setMinHeight(photoH);
            sidePhoto.setPrefHeight(photoH);
            sidePhoto.setMaxHeight(photoH);
            continueBtn.setStyle(compact ? "-fx-font-size: 19px; -fx-min-height: 66px; -fx-padding: 0 18px;" : "");
        });
        root.widthProperty().addListener((obs, o, newW) -> {
            double w = newW.doubleValue();
            double sideW = Math.max(320, Math.min(420, w * 0.225));
            sideCard.setMinWidth(sideW);
            sideCard.setPrefWidth(sideW);
            sideCard.setMaxWidth(sideW);
        });

        root.setCenter(body);
        return root;
    }

    private static VBox buildSectionPreviewPanel(
            Section section, StackPane photo, VBox highlights, VBox statusBox, Button continueBtn
    ) {
        ProductCatalogUi.SectionMeta meta = ProductCatalogUi.section(section.id());
        photo.setMinHeight(120);
        photo.setPrefHeight(136);
        photo.setMaxHeight(180);

        Label secTitle = UiControls.wrapLabel(section.name());
        secTitle.setStyle("-fx-font-size: 25px; -fx-font-weight: 800; -fx-text-fill: -jb-ink;");
        Label price = new Label("Base lot: " + section.basePrice().format());
        price.setStyle("-fx-font-size: 23px; -fx-font-weight: 800; -fx-text-fill: -jb-red;");

        for (String h : meta.highlights()) {
            Label item = UiControls.wrapLabel("•  " + h, "small", "muted");
            highlights.getChildren().add(item);
        }

        VBox card = new VBox(10, photo, secTitle, price, highlights, new Separator(), statusBox, UiControls.spacer(), continueBtn);
        card.getStyleClass().add("card");
        card.setStyle("-fx-padding: 18px;");
        card.setMinWidth(320);
        card.setPrefWidth(340);
        card.setMaxWidth(420);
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
