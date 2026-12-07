package jollibye.ui.kiosk;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.Section;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.ArrayList;
import java.util.List;

/**
 * S03: Plot Menu Board showing all five neighborhoods in one horizontal row at every kiosk viewport,
 * with filter chips, a separate honey Family Meal Deal tile on the right, and responsive detail hiding
 * at compact heights (<= 800px) so no scrolling is needed.
 */
public final class PlotMenuScreen {
    private enum Filter { ALL, AVAILABLE, SOLD_OUT }

    private PlotMenuScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");

        VBox topArea = new VBox(
                UiControls.kioskTopBar("Plot Menu Board", nav::back, nav::goHome, nav::recordLogoClick),
                UiControls.stepperBar(1, "Choose Neighborhood", "Pick Plot", "Build Combo", "Guest Details", "Review")
        );
        root.setTop(topArea);

        List<Section> allSections = nav.services().state().sections();
        ToggleGroup filterGroup = new ToggleGroup();
        ToggleButton allChip = filterChip("All Neighborhoods (" + allSections.size() + ")", Filter.ALL, filterGroup);
        ToggleButton openChip = filterChip("Available Now", Filter.AVAILABLE, filterGroup);
        ToggleButton soldChip = filterChip("Sold Out / Waitlist", Filter.SOLD_OUT, filterGroup);
        allChip.setSelected(true);

        HBox dealTile = familyDealShortcut(nav);
        HBox filterBar = new HBox(12, allChip, openChip, soldChip, UiControls.spacer(), dealTile);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setMinHeight(0);
        VBox.setVgrow(grid, Priority.ALWAYS);
        for (int i = 0; i < 5; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(20);
            col.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(col);
        }
        RowConstraints row = new RowConstraints();
        row.setPercentHeight(100);
        row.setVgrow(Priority.ALWAYS);
        grid.getRowConstraints().add(row);

        List<VBox> detailBlocks = new ArrayList<>();
        DoubleProperty photoHeight = new SimpleDoubleProperty(260);
        Runnable syncPhotoHeight = () -> {
            double h = grid.getHeight();
            if (h > 0) {
                boolean compact = root.getHeight() > 0 && root.getHeight() <= 800;
                photoHeight.set(compact ? Math.max(110, h - 210) : Math.max(160, h - 340));
            }
        };
        grid.heightProperty().addListener((obs, o, n) -> syncPhotoHeight.run());

        Runnable populate = () -> {
            grid.getChildren().clear();
            detailBlocks.clear();
            Filter active = filterGroup.getSelectedToggle() == null
                    ? Filter.ALL
                    : (Filter) filterGroup.getSelectedToggle().getUserData();
            int colIdx = 0;
            boolean compact = root.getHeight() > 0 && root.getHeight() <= 800;
            for (Section section : allSections) {
                int open = nav.services().state().availablePlotCount(section.id());
                boolean match = switch (active) {
                    case ALL -> true;
                    case AVAILABLE -> open > 0;
                    case SOLD_OUT -> open == 0;
                };
                if (match && colIdx < 5) {
                    VBox details = new VBox(5);
                    VBox card = sectionCard(nav, section, details, compact, photoHeight);
                    detailBlocks.add(details);
                    grid.add(card, colIdx++, 0);
                }
            }
            if (colIdx == 0) {
                VBox empty = UiControls.emptyState(
                        "No neighborhoods in this filter",
                        "Try switching to All Neighborhoods to explore every section.");
                grid.add(empty, 0, 0, 5, 1);
            }
        };

        filterGroup.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == null && o != null) {
                o.setSelected(true);
            } else {
                populate.run();
            }
        });

        VBox content = new VBox(16, filterBar, grid);
        content.setPadding(new Insets(18, 32, 22, 32));
        content.setMinHeight(0);

        root.heightProperty().addListener((obs, oldH, newH) -> {
            boolean compact = newH.doubleValue() <= 800;
            content.setPadding(compact ? new Insets(14, 28, 16, 28) : new Insets(20, 32, 24, 32));
            content.setSpacing(compact ? 12 : 18);
            for (VBox details : detailBlocks) {
                details.setVisible(!compact);
                details.setManaged(!compact);
            }
            syncPhotoHeight.run();
        });

        populate.run();
        root.setCenter(content);
        return root;
    }

    private static ToggleButton filterChip(String text, Filter filter, ToggleGroup group) {
        ToggleButton chip = new ToggleButton(text);
        chip.getStyleClass().add("chip");
        chip.setMinWidth(Region.USE_PREF_SIZE);
        chip.setUserData(filter);
        chip.setToggleGroup(group);
        return chip;
    }

    private static HBox familyDealShortcut(Navigator nav) {
        Node thumb = Images.coverFrame(Images.HERO_FAMILY_DEAL, 64, 48, 10);

        Label bold = new Label("Family Meal Deal");
        bold.setStyle("-fx-font-size: 18px; -fx-font-weight: 800; -fx-text-fill: -jb-ink;");
        bold.setMinWidth(Region.USE_PREF_SIZE);

        Label sub = new Label("· 10% off for 3+ plots");
        sub.setStyle("-fx-font-size: 17px; -fx-text-fill: -jb-ink;");
        sub.setMinWidth(Region.USE_PREF_SIZE);

        HBox text = new HBox(6, bold, sub);
        text.setAlignment(Pos.CENTER_LEFT);

        StackPane go = new StackPane(UiControls.forwardArrow("#2B1A12"));
        go.getStyleClass().add("deal-link-go");

        HBox tile = new HBox(12, thumb, text, go);
        tile.setAlignment(Pos.CENTER_LEFT);
        tile.getStyleClass().add("deal-link");
        tile.setMinWidth(Region.USE_PREF_SIZE);
        tile.setOnMouseClicked(e -> nav.goFamilyDeal());
        return tile;
    }

    private static VBox sectionCard(
            Navigator nav, Section section, VBox detailsBox, boolean compact, DoubleProperty photoHeight
    ) {
        int open = nav.services().state().availablePlotCount(section.id());
        int total = nav.services().state().totalPlotCount(section.id());
        boolean soldOut = open == 0;

        ProductCatalogUi.SectionMeta meta = ProductCatalogUi.section(section.id());
        StackPane photo = Images.responsiveCoverPane(meta.imagePath(), 480, 620, 14, 0.50);
        photo.setMinHeight(100);

        Label featureBadge = UiControls.badge(meta.badgeText(), meta.badgeStyle());
        Label openBadge = soldOut
                ? UiControls.badge("Sold out", "badge-sold-out")
                : UiControls.badge(open + " of " + total + " open", "badge-available");
        Label codeBadge = UiControls.badge(section.id(), "badge-sample");

        StackPane pic = new StackPane(photo, featureBadge, openBadge, codeBadge);
        pic.setMinSize(0, 100);
        pic.minHeightProperty().bind(photoHeight);
        pic.prefHeightProperty().bind(photoHeight);
        pic.maxHeightProperty().bind(photoHeight);
        pic.setMaxWidth(Double.MAX_VALUE);
        StackPane.setAlignment(featureBadge, Pos.TOP_LEFT);
        StackPane.setMargin(featureBadge, new Insets(10));
        StackPane.setAlignment(openBadge, Pos.BOTTOM_LEFT);
        StackPane.setMargin(openBadge, new Insets(10));
        StackPane.setAlignment(codeBadge, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(codeBadge, new Insets(10));

        Label name = new Label(section.name());
        name.setStyle("-fx-font-size: 21px; -fx-font-weight: 800; -fx-text-fill: -jb-ink;");
        name.setMinWidth(0);

        Label startsAt = new Label("Starts at");
        startsAt.setStyle("-fx-font-size: 14px; -fx-text-fill: -jb-muted;");
        Label priceLabel = new Label(section.basePrice().format());
        priceLabel.setStyle("-fx-font-size: 25px; -fx-font-weight: 800; -fx-text-fill: -jb-red;");
        VBox priceBox = new VBox(1, startsAt, priceLabel);

        Label tagline = UiControls.wrapLabel(meta.tagline(), "small", "muted");
        VBox bullets = new VBox(2);
        for (String item : meta.highlights()) {
            Label b = UiControls.wrapLabel("•  " + item, "small");
            bullets.getChildren().add(b);
        }
        detailsBox.getChildren().setAll(tagline, bullets);
        detailsBox.setVisible(!compact);
        detailsBox.setManaged(!compact);

        Button actionBtn = soldOut
                ? UiControls.accentButton("Join Waitlist", () -> nav.push(() -> WaitlistScreen.build(nav, section.id())))
                : UiControls.primaryButton("Choose Plot", () -> nav.push(() -> PlotMapScreen.build(nav, section)));
        actionBtn.setMaxWidth(Double.MAX_VALUE);

        VBox card = new VBox(8, pic, name, priceBox, detailsBox, UiControls.spacer(), actionBtn);
        card.getStyleClass().add("card");
        card.setStyle("-fx-padding: 14px;");
        card.setMinSize(0, 0);
        card.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        return card;
    }
}
