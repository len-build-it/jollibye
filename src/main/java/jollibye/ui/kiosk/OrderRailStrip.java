package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.ui.common.Images;
import jollibye.ui.common.UiControls;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * Kitchen order rail plot strip (Direction B): walks the chosen row's existing LinkedList<Plot>
 * from head to tail, hanging one order ticket per plot from order-rail.png with HEAD/TAIL tags
 * and rotated TAKEN / RESERVED / OPEN / YOURS rubber stamps.
 */
public final class OrderRailStrip {
    private final VBox container;
    private final Label rowCaption = new Label();
    private final Label sideCaption = new Label();
    private final HBox ticketsRow = new HBox(12);
    private final Image railImg;
    private final Image ticketImg;
    private boolean compactMode;

    private int lastRowNum;
    private LinkedList<Plot> lastRowPlots;
    private List<Plot> lastSelected = List.of();

    public OrderRailStrip() {
        this.railImg = Images.loadScaled(Images.ORDER_RAIL, 1200, 60);
        this.ticketImg = Images.loadScaled(Images.ORDER_TICKET_BLANK, 180, 240);

        rowCaption.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: -jb-ink;");
        sideCaption.setStyle("-fx-font-size: 15px; -fx-text-fill: -jb-muted;");
        HBox capRow = new HBox(12, rowCaption, UiControls.spacer(), sideCaption);
        capRow.setAlignment(Pos.CENTER_LEFT);

        Label headTag = new Label("HEAD");
        headTag.getStyleClass().add("rail-tag");
        headTag.setMinWidth(Region.USE_PREF_SIZE);

        Label tailTag = new Label("TAIL");
        tailTag.getStyleClass().add("rail-tag");
        tailTag.setMinWidth(Region.USE_PREF_SIZE);

        StackPane railBar = buildRailBar();
        HBox.setHgrow(railBar, Priority.ALWAYS);

        HBox railHeader = new HBox(6, headTag, railBar, tailTag);
        railHeader.setAlignment(Pos.CENTER);
        railHeader.setMinHeight(26);
        railHeader.setPrefHeight(28);
        railHeader.setMaxHeight(28);

        ticketsRow.setAlignment(Pos.TOP_CENTER);
        ticketsRow.setPadding(new Insets(16, 32, 4, 32));
        ticketsRow.setMinHeight(96);
        ticketsRow.setMaxHeight(Double.MAX_VALUE);

        StackPane railStage = new StackPane(ticketsRow, railHeader);
        StackPane.setAlignment(railHeader, Pos.TOP_CENTER);
        StackPane.setAlignment(ticketsRow, Pos.TOP_CENTER);
        railStage.setMinHeight(110);
        VBox.setVgrow(railStage, Priority.ALWAYS);

        container = new VBox(8, capRow, railStage);
        container.getStyleClass().add("rail-wrap");
        container.setMinHeight(130);
        VBox.setVgrow(container, Priority.ALWAYS);
    }

    public VBox view() {
        return container;
    }

    public void setCompact(boolean compact) {
        this.compactMode = compact;
        container.setSpacing(compact ? 4 : 8);
        container.setStyle(compact ? "-fx-padding: 8px 14px;" : "-fx-padding: 14px 18px;");
        ticketsRow.setSpacing(compact ? 8 : 14);
        ticketsRow.setPadding(compact ? new Insets(16, 26, 2, 26) : new Insets(18, 42, 6, 42));
        if (lastRowPlots != null) {
            render(lastRowNum, lastRowPlots, lastSelected);
        }
    }

    /** Rebuilds the strip directly by walking rowPlots (the row's LinkedList) from head to tail. */
    public void render(int rowNum, LinkedList<Plot> rowPlots, List<Plot> selectedPlots) {
        this.lastRowNum = rowNum;
        this.lastRowPlots = rowPlots;
        this.lastSelected = selectedPlots == null ? List.of() : selectedPlots;

        ticketsRow.getChildren().clear();
        if (rowPlots == null || rowPlots.isEmpty()) {
            rowCaption.setText("No plots in this section");
            sideCaption.setText("");
            return;
        }

        Set<String> selectedIds = new HashSet<>();
        for (Plot p : lastSelected) {
            selectedIds.add(p.id());
        }

        rowCaption.setText("Row " + rowNum + ", head to tail");
        sideCaption.setText(selectedIds.isEmpty()
                ? "No adjacent run of that size in this row"
                : "Your " + selectedIds.size() + " plots are linked side by side");

        boolean dense = rowPlots.size() >= 10 || compactMode;
        for (Plot plot : rowPlots) {
            boolean isYours = selectedIds.contains(plot.id());
            StackPane ticket = buildTicket(plot, isYours, dense);
            HBox.setHgrow(ticket, Priority.ALWAYS);
            HBox.setMargin(ticket, isYours
                    ? new Insets(compactMode ? 12 : 20, 0, 0, 0)
                    : Insets.EMPTY);
            ticketsRow.getChildren().add(ticket);
        }
    }

    private StackPane buildRailBar() {
        StackPane bar = new StackPane();
        bar.setMinSize(0, 24);
        bar.setPrefSize(0, 26);
        bar.setMaxHeight(26);

        if (railImg != null && railImg.getWidth() > 0 && railImg.getHeight() > 0) {
            ImageView view = new ImageView(railImg);
            view.setSmooth(true);
            view.setPreserveRatio(false);
            view.setManaged(false);
            Runnable fit = () -> {
                double w = bar.getWidth();
                double h = bar.getHeight();
                if (w > 0 && h > 0) {
                    view.setFitWidth(w);
                    view.setFitHeight(h);
                    view.relocate(0, 0);
                }
            };
            bar.widthProperty().addListener((o, a, b) -> fit.run());
            bar.heightProperty().addListener((o, a, b) -> fit.run());
            bar.getChildren().add(view);
        } else {
            Region fallback = new Region();
            fallback.setStyle("-fx-background-color: linear-gradient(to bottom, #E9E6E1, #B9B3AA 55%, #8E877D); "
                    + "-fx-background-radius: 9px;");
            fallback.setPrefHeight(16);
            bar.getChildren().add(fallback);
        }
        return bar;
    }

    private StackPane buildTicket(Plot plot, boolean isYours, boolean dense) {
        StackPane ticket = new StackPane();
        ticket.setMinWidth(0);
        ticket.setPrefWidth(0);
        ticket.setMaxWidth(Double.MAX_VALUE);
        ticket.setMinHeight(compactMode ? 94 : 148);
        ticket.setMaxHeight(compactMode ? 132 : 206);

        boolean taken = !isYours && plot.status() == PlotStatus.OCCUPIED;
        boolean onHold = !isYours && plot.status() == PlotStatus.RESERVED;

        if (ticketImg != null && ticketImg.getWidth() > 0 && ticketImg.getHeight() > 0) {
            ImageView paper = new ImageView(ticketImg);
            paper.setSmooth(true);
            paper.setPreserveRatio(false);
            paper.setManaged(false);
            Runnable fit = () -> {
                double w = ticket.getWidth();
                double h = ticket.getHeight();
                if (w > 0 && h > 0) {
                    paper.setFitWidth(w);
                    paper.setFitHeight(h);
                    paper.relocate(0, 0);
                }
            };
            ticket.widthProperty().addListener((o, a, b) -> fit.run());
            ticket.heightProperty().addListener((o, a, b) -> fit.run());
            ticket.getChildren().add(paper);
        } else {
            ticket.setStyle("-fx-background-color: " + (taken ? "#F1ECE4;" : "#FFFDF8;")
                    + " -fx-background-radius: 4 4 10 10; "
                    + "-fx-effect: dropshadow(gaussian, rgba(43,26,18,0.14), 10, 0, 0, 4);");
        }

        if (taken) {
            Region shade = new Region();
            shade.setStyle("-fx-background-color: rgba(91,70,54,0.11); -fx-background-radius: 6px;");
            StackPane.setMargin(shade, new Insets(8, 6, 8, 6));
            ticket.getChildren().add(shade);
        }

        if (isYours) {
            Region redTop = new Region();
            redTop.setMinHeight(5);
            redTop.setPrefHeight(5);
            redTop.setMaxHeight(5);
            redTop.setStyle("-fx-background-color: -jb-red; -fx-background-radius: 2px;");
            StackPane.setAlignment(redTop, Pos.TOP_CENTER);
            StackPane.setMargin(redTop, new Insets(7, 8, 0, 8));
            ticket.getChildren().add(redTop);
        }

        Label rowLbl = new Label("ROW " + plot.row());
        rowLbl.setStyle("-fx-font-size: " + (dense ? "10px" : "13px")
                + "; -fx-font-weight: 700; -fx-text-fill: -jb-muted;");

        Label numLbl = new Label(String.format("%02d", plot.position()));
        numLbl.setStyle("-fx-font-size: " + (dense ? "26px" : "42px")
                + "; -fx-font-weight: 900; -fx-text-fill: " + (taken ? "#8C7D70;" : "-jb-ink;"));

        String stampText = isYours ? "YOURS" : taken ? "TAKEN" : onHold ? "RESERVED" : "OPEN";
        String stampColor = isYours ? "#C7253E" : taken ? "#5B4636" : onHold ? "#B07A00" : "#1F5F8B";
        double angle = (!isYours && !taken && !onHold) ? 4.0 : -7.0;

        Label stamp = new Label(stampText);
        stamp.getStyleClass().add("ticket-stamp");
        stamp.setMinWidth(Region.USE_PREF_SIZE);
        stamp.setRotate(angle);
        stamp.setStyle("-fx-font-size: " + (dense ? "10px" : "13px")
                + "; -fx-text-fill: " + stampColor + "; -fx-border-color: " + stampColor + ";");

        VBox content = new VBox(dense ? 2 : 5, rowLbl, numLbl, stamp);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(dense ? 14 : 20, 4, dense ? 8 : 14, 4));
        ticket.getChildren().add(content);
        return ticket;
    }
}
