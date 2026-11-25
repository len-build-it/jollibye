package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

/**
 * S02: Jollibee POS-inspired Home screen with two visual hero choices ("Browse Plots" & "Family Meal Deal")
 * and a compact secondary strip for Waitlist and About, scaling cleanly from 1280x720 to 1920x1080.
 */
public final class HomeScreen {
    private HomeScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Welcome to Jollibye", nav::goAttract, null, nav::recordLogoClick));

        ImageView mascot = Images.view(Images.BYEBEE_WAVE, 86);
        Label heading = new Label(Copy.SLOGAN);
        heading.getStyleClass().add("h1");
        Label subtitle = UiControls.wrapLabel(Copy.HOME_SUBTITLE, "body", "muted");
        VBox greetingText = new VBox(2, heading, subtitle);
        greetingText.setAlignment(Pos.CENTER_LEFT);

        HBox heroHeader = new HBox(18, mascot, greetingText);
        heroHeader.setAlignment(Pos.CENTER_LEFT);

        GridPane primaryGrid = twoColGrid(20);
        primaryGrid.add(heroCard(
                false,
                "START AN ORDER",
                "badge-sample",
                "Browse Plots",
                "Explore 5 memorial neighborhoods with photos, live row maps, and custom headstones.",
                "Open Menu Board",
                "btn-primary",
                nav::goPlotMenu), 0, 0);
        primaryGrid.add(heroCard(
                true,
                "10% OFF FOR 3+ PLOTS",
                "badge-gold",
                "Family Meal Deal",
                "Reserve 2 to 6 adjacent side-by-side plots together in one family bundle.",
                "Build Family Deal",
                "btn-accent",
                nav::goFamilyDeal), 1, 0);

        GridPane secondaryGrid = twoColGrid(20);
        secondaryGrid.add(compactTile(
                "Join Waitlist",
                "Section sold out? Grab a FIFO queue ticket number.",
                "Join Queue",
                nav::goWaitlist), 0, 0);
        secondaryGrid.add(compactTile(
                "About & Credits",
                "Student parody disclaimer, team info, and CC 104 details.",
                "Read About",
                nav::goAbout), 1, 0);

        VBox content = new VBox(18, heroHeader, primaryGrid, secondaryGrid);
        content.setPadding(new Insets(18, 36, 18, 36));
        content.setMaxWidth(1220);
        content.setAlignment(Pos.TOP_CENTER);

        VBox centerWrap = new VBox(content);
        centerWrap.setAlignment(Pos.TOP_CENTER);
        root.setCenter(UiControls.cleanScroll(centerWrap));

        Label disclaimer = UiControls.wrapLabel(Copy.DISCLAIMER_SHORT, "caption");
        Button staffLink = UiControls.ghostButton("Staff Login", nav::openStaffLogin);
        staffLink.getStyleClass().add("btn-compact");
        staffLink.setMinWidth(Region.USE_PREF_SIZE);
        staffLink.setStyle("-fx-font-size: 14px; -fx-min-height: 34px; -fx-padding: 0 12px; -fx-text-fill: -jb-muted;");

        HBox footer = new HBox(16, disclaimer, UiControls.spacer(), staffLink);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(8, 36, 12, 36));
        footer.setStyle("-fx-background-color: -jb-cream; -fx-border-color: -jb-line transparent transparent transparent;");
        root.setBottom(footer);

        return root;
    }

    private static GridPane twoColGrid(double gap) {
        GridPane grid = new GridPane();
        grid.setHgap(gap);
        grid.setVgap(gap);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);
        return grid;
    }

    private static VBox heroCard(
            boolean familyDeal, String badgeText, String badgeClass,
            String title, String description, String ctaLabel, String btnClass, Runnable action
    ) {
        Node art = ProductCatalogUi.heroVisual(familyDeal, 520, 146, 14);
        Label pill = UiControls.badge(badgeText, badgeClass);
        StackPane visual = new StackPane(art, pill);
        StackPane.setAlignment(pill, Pos.TOP_LEFT);
        StackPane.setMargin(pill, new Insets(10));
        visual.setMaxWidth(Double.MAX_VALUE);

        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("h2");
        Label descLbl = UiControls.wrapLabel(description, "small", "muted");

        Button cta = new Button(ctaLabel);
        cta.getStyleClass().add(btnClass);
        cta.setMaxWidth(Double.MAX_VALUE);
        cta.setOnAction(e -> action.run());

        VBox card = UiControls.card(visual, titleLbl, descLbl, UiControls.spacer(), cta);
        card.setSpacing(10);
        card.setStyle("-fx-padding: 16px; -fx-cursor: hand;");
        card.setOnMouseClicked(e -> action.run());
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private static HBox compactTile(String title, String description, String ctaLabel, Runnable action) {
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("h3");
        Label descLbl = UiControls.wrapLabel(description, "small", "muted");
        VBox text = new VBox(4, titleLbl, descLbl);
        text.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(text, Priority.ALWAYS);

        Button cta = UiControls.secondaryButton(ctaLabel, action);
        cta.getStyleClass().add("btn-compact");
        cta.setMinWidth(Region.USE_PREF_SIZE);

        HBox row = new HBox(16, text, cta);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("card");
        row.setStyle("-fx-padding: 14px 18px; -fx-cursor: hand;");
        row.setOnMouseClicked(e -> action.run());
        GridPane.setHgrow(row, Priority.ALWAYS);
        return row;
    }
}
