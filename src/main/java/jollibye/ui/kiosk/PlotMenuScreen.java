package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jollibye.domain.Section;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

/**
 * S03: Plot Menu Board showing each section like a fast-food menu card with availability and Sold Out state (REQ-060).
 */
public final class PlotMenuScreen {
    private PlotMenuScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Plot Menu Board", nav::back, nav::goHome, nav::recordLogoClick));

        Label subtitle = new Label(Copy.MENU_SUBTITLE);
        subtitle.getStyleClass().addAll("body-l", "muted");
        subtitle.setWrapText(true);

        FlowPane grid = new FlowPane(28, 28);
        grid.setAlignment(Pos.TOP_LEFT);

        for (Section section : nav.services().state().sections()) {
            grid.getChildren().add(sectionCard(nav, section));
        }

        VBox content = new VBox(24, subtitle, grid);
        content.setPadding(new Insets(32, 64, 48, 64));

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scroll);
        return root;
    }

    private static VBox sectionCard(Navigator nav, Section section) {
        int open = nav.services().state().availablePlotCount(section.id());
        int total = nav.services().state().totalPlotCount(section.id());
        boolean soldOut = open == 0;

        Label code = UiControls.badge(section.id(), "badge-sample");
        Label statusBadge = soldOut
                ? UiControls.badge("Sold out", "badge-sold-out")
                : UiControls.badge(open + " of " + total + " open", "badge-available");

        HBox topRow = new HBox(12, code, UiControls.spacer(), statusBadge);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(section.name());
        name.getStyleClass().add("h2");
        name.setWrapText(true);

        Label priceLabel = new Label("Starts at " + section.basePrice().format());
        priceLabel.getStyleClass().add("h3");
        priceLabel.setStyle("-fx-text-fill: -jb-red;");

        Label note = new Label(soldOut
                ? "All spots are spoken for! Join the waitlist to grab the next opening."
                : "Choose your exact plot on the live row map.");
        note.getStyleClass().addAll("small", "muted");
        note.setWrapText(true);
        note.setMinHeight(48);

        Button actionBtn = soldOut
                ? UiControls.accentButton("Join Waitlist", () -> nav.push(() -> WaitlistScreen.build(nav, section.id())))
                : UiControls.primaryButton("View Plot Map", () -> nav.push(() -> PlotMapScreen.build(nav, section)));
        actionBtn.setMaxWidth(Double.MAX_VALUE);

        VBox card = UiControls.card(topRow, name, priceLabel, note, UiControls.spacer(), actionBtn);
        card.setPrefWidth(410);
        card.setMinHeight(310);
        return card;
    }
}
