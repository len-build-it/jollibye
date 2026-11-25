package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

/**
 * S02: Customer dashboard and kiosk navigation menu with big touch-friendly tiles.
 */
public final class HomeScreen {
    private HomeScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");

        HBox topBar = UiControls.kioskTopBar("Welcome to Jollibye", nav::goAttract, null, nav::recordLogoClick);
        root.setTop(topBar);

        ImageView mascot = Images.view(Images.BYEBEE_WAVE, 170);
        Label heading = new Label(Copy.SLOGAN);
        heading.getStyleClass().add("h1");
        Label subtitle = new Label(Copy.HOME_SUBTITLE);
        subtitle.getStyleClass().addAll("body-l", "muted");
        subtitle.setWrapText(true);
        VBox greetingText = new VBox(8, heading, subtitle);
        greetingText.setAlignment(Pos.CENTER_LEFT);

        HBox hero = new HBox(28, mascot, greetingText);
        hero.setAlignment(Pos.CENTER_LEFT);

        GridPane tiles = new GridPane();
        tiles.setHgap(28);
        tiles.setVgap(28);
        tiles.setAlignment(Pos.CENTER);

        tiles.add(navTile("Browse Plots", "Explore sections, live availability, and pick your ideal spot.",
                "Open Menu Board", "btn-primary", nav::goPlotMenu), 0, 0);
        tiles.add(navTile("Family Meal Deal", "Reserve 2 to 6 adjacent plots together. 10% off base price for 3+!",
                "Build Family Deal", "btn-accent", nav::goFamilyDeal), 1, 0);
        tiles.add(navTile("Join Waitlist", "Section sold out? Hop into the queue and get your ticket number.",
                "Join Queue", "btn-secondary", nav::goWaitlist), 0, 1);
        tiles.add(navTile("About & Credits", "Student parody disclaimer, team info, and CC 104 project details.",
                "Read About", "btn-secondary", nav::goAbout), 1, 1);

        VBox content = new VBox(32, hero, tiles);
        content.setPadding(new Insets(36, 64, 24, 64));
        content.setAlignment(Pos.TOP_CENTER);
        root.setCenter(content);

        Label disclaimer = new Label(Copy.DISCLAIMER_SHORT);
        disclaimer.getStyleClass().add("caption");
        Button staffLink = UiControls.ghostButton("Staff Login", nav::openStaffLogin);
        staffLink.setStyle("-fx-font-size: 16px; -fx-min-height: 40px; -fx-padding: 0 16px; -fx-text-fill: -jb-muted;");

        HBox footer = new HBox(16, disclaimer, UiControls.spacer(), staffLink);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(12, 48, 20, 48));
        root.setBottom(footer);

        return root;
    }

    private static VBox navTile(String title, String description, String ctaLabel, String btnClass, Runnable action) {
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("h2");

        Label descLbl = new Label(description);
        descLbl.getStyleClass().addAll("body", "muted");
        descLbl.setWrapText(true);
        descLbl.setMinHeight(64);

        Button cta = new Button(ctaLabel);
        cta.getStyleClass().add(btnClass);
        cta.setMaxWidth(Double.MAX_VALUE);
        cta.setOnAction(e -> action.run());

        VBox card = UiControls.card(titleLbl, descLbl, UiControls.spacer(), cta);
        card.setPrefWidth(540);
        card.setMinHeight(240);
        card.setOnMouseClicked(e -> action.run());
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }
}
