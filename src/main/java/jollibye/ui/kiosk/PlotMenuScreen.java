package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.Section;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.List;

/**
 * S03: Jollibee POS-style Plot Menu Board with category filter bar, rich section illustrations,
 * highlight tags, clear lot specifications, and Sold Out / Waitlist handling (REQ-060).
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

        Label subtitle = UiControls.wrapLabel(Copy.MENU_SUBTITLE, "body", "muted");

        FlowPane grid = new FlowPane(20, 20);
        grid.setAlignment(Pos.TOP_LEFT);

        List<Section> allSections = nav.services().state().sections();
        Runnable[] populate = new Runnable[1];
        ToggleGroup filterGroup = new ToggleGroup();

        ToggleButton allChip = filterChip("All Neighborhoods (" + allSections.size() + ")", Filter.ALL, filterGroup);
        ToggleButton openChip = filterChip("Available Now", Filter.AVAILABLE, filterGroup);
        ToggleButton soldChip = filterChip("Sold Out / Waitlist", Filter.SOLD_OUT, filterGroup);
        allChip.setSelected(true);

        Button familyShortcut = UiControls.accentButton("Family Meal Deal (10% Off)", nav::goFamilyDeal);
        familyShortcut.getStyleClass().add("btn-compact");
        familyShortcut.setMinWidth(Region.USE_PREF_SIZE);

        FlowPane filterBar = new FlowPane(10, 10, allChip, openChip, soldChip, familyShortcut);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        populate[0] = () -> {
            grid.getChildren().clear();
            Filter active = filterGroup.getSelectedToggle() == null
                    ? Filter.ALL
                    : (Filter) filterGroup.getSelectedToggle().getUserData();
            for (Section section : allSections) {
                int open = nav.services().state().availablePlotCount(section.id());
                boolean match = switch (active) {
                    case ALL -> true;
                    case AVAILABLE -> open > 0;
                    case SOLD_OUT -> open == 0;
                };
                if (match) {
                    grid.getChildren().add(sectionCard(nav, section));
                }
            }
            if (grid.getChildren().isEmpty()) {
                grid.getChildren().add(UiControls.emptyState(
                        "No neighborhoods in this filter",
                        "Try switching to All Neighborhoods to explore every section."));
            }
        };

        filterGroup.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == null && o != null) {
                o.setSelected(true);
            } else {
                populate[0].run();
            }
        });
        populate[0].run();

        VBox content = new VBox(18, subtitle, filterBar, grid);
        content.setPadding(new Insets(20, 36, 32, 36));
        root.setCenter(UiControls.cleanScroll(content));
        return root;
    }

    private static ToggleButton filterChip(String text, Filter filter, ToggleGroup group) {
        ToggleButton chip = new ToggleButton(text);
        chip.getStyleClass().add("chip");
        chip.setUserData(filter);
        chip.setToggleGroup(group);
        return chip;
    }

    private static VBox sectionCard(Navigator nav, Section section) {
        int open = nav.services().state().availablePlotCount(section.id());
        int total = nav.services().state().totalPlotCount(section.id());
        boolean soldOut = open == 0;

        ProductCatalogUi.SectionMeta meta = ProductCatalogUi.section(section.id());

        Node visualArt = ProductCatalogUi.sectionVisual(section.id(), 344, 152, 14);
        Label highlightBadge = UiControls.badge(meta.badgeText(), meta.badgeStyle());
        Label statusBadge = soldOut
                ? UiControls.badge("Sold out", "badge-sold-out")
                : UiControls.badge(open + " of " + total + " open", "badge-available");

        HBox badgeOverlay = new HBox(8, highlightBadge, UiControls.spacer(), statusBadge);
        badgeOverlay.setPadding(new Insets(10));
        badgeOverlay.setAlignment(Pos.TOP_CENTER);

        StackPane banner = new StackPane(visualArt, badgeOverlay);
        StackPane.setAlignment(badgeOverlay, Pos.TOP_CENTER);

        Label code = UiControls.badge(section.id(), "badge-sample");
        Label name = UiControls.wrapLabel(section.name(), "h3");
        HBox titleRow = new HBox(10, name, UiControls.spacer(), code);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label priceLabel = new Label("Starts at " + section.basePrice().format());
        priceLabel.getStyleClass().addAll("h3", "price-red");

        Label tagline = UiControls.wrapLabel(meta.tagline(), "small", "muted");

        VBox bullets = new VBox(4);
        for (String item : meta.highlights()) {
            Label b = UiControls.wrapLabel("•  " + item, "caption");
            b.setStyle("-fx-text-fill: -jb-ink;");
            bullets.getChildren().add(b);
        }

        Button actionBtn = soldOut
                ? UiControls.accentButton("Join Waitlist", () -> nav.push(() -> WaitlistScreen.build(nav, section.id())))
                : UiControls.primaryButton("Choose Plot ->", () -> nav.push(() -> PlotMapScreen.build(nav, section)));
        actionBtn.setMaxWidth(Double.MAX_VALUE);

        VBox card = UiControls.card(banner, titleRow, priceLabel, tagline, bullets, UiControls.spacer(), actionBtn);
        card.setSpacing(10);
        card.setStyle("-fx-padding: 16px;");
        card.setPrefWidth(376);
        card.setMaxWidth(376);
        return card;
    }
}
