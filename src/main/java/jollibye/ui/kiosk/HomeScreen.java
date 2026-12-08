package jollibye.ui.kiosk;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

/**
 * S02 Home: full-viewport hero banner (~60% height) with headline, Start My Order CTA, and Bye-Bee,
 * followed by three tiles in one row (Family Meal Deal, Sold out? Join Queue, About Jollibye)
 * and the subtle Staff Login link at bottom right.
 */
public final class HomeScreen {
    private HomeScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Welcome to Jollibye", null, null, nav::recordLogoClick));

        StackPane hero = heroBanner(nav, root);
        GridPane tiles = lowerTiles(nav, root);

        GridPane main = new GridPane();
        main.setVgap(20);
        main.setPadding(new Insets(20, 32, 6, 32));

        ColumnConstraints fullCol = new ColumnConstraints();
        fullCol.setPercentWidth(100);
        fullCol.setHgrow(Priority.ALWAYS);
        main.getColumnConstraints().add(fullCol);

        RowConstraints heroRow = new RowConstraints();
        heroRow.setPercentHeight(60);
        heroRow.setVgrow(Priority.ALWAYS);
        RowConstraints tilesRow = new RowConstraints();
        tilesRow.setPercentHeight(40);
        tilesRow.setVgrow(Priority.ALWAYS);
        main.getRowConstraints().addAll(heroRow, tilesRow);

        main.add(hero, 0, 0);
        main.add(tiles, 0, 1);
        root.setCenter(main);

        Button staffLink = UiControls.ghostButton("Staff Login", nav::openStaffLogin);
        staffLink.setMinWidth(Region.USE_PREF_SIZE);
        staffLink.setStyle("-fx-font-size: 13px; -fx-font-weight: 600; -fx-min-height: 24px; "
                + "-fx-pref-height: 24px; -fx-padding: 0 8px; -fx-text-fill: -jb-muted;");

        HBox footer = new HBox(staffLink);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(0, 32, 6, 32));
        root.setBottom(footer);

        return root;
    }

    private static StackPane heroBanner(Navigator nav, Region root) {
        StackPane photo = Images.responsiveCoverPane(Images.HERO_SINGLE_PLOT, 1600, 900, 26, 0.60);

        Region shade = new Region();
        shade.setStyle("-fx-background-color: linear-gradient(to right, rgba(43,26,18,0.78) 0%, "
                + "rgba(43,26,18,0.45) 42%, rgba(43,26,18,0) 70%); -fx-background-radius: 26px;");

        Label heading = UiControls.wrapLabel(Copy.TAGLINE);
        heading.setStyle("-fx-font-size: 64px; -fx-font-weight: 800; -fx-text-fill: white;");

        Label subtitle = UiControls.wrapLabel(Copy.HOME_SUBTITLE);
        subtitle.setMaxWidth(640);
        subtitle.setStyle("-fx-font-size: 22px; -fx-text-fill: #FFF3DF;");

        Button order = UiControls.primaryArrowButton("Start My Order", nav::goPlotMenu);
        order.getStyleClass().add("btn-xl");
        order.setMinWidth(Region.USE_PREF_SIZE);

        Label meta = new Label("5 neighborhoods now serving  ·  browse plots, pick a row, build your combo");
        meta.setStyle("-fx-font-size: 17px; -fx-font-weight: 600; -fx-text-fill: #FFE7A3;");

        VBox copy = new VBox(14, heading, subtitle, order, meta);
        copy.setPadding(new Insets(0, 40, 0, 56));
        copy.setMaxWidth(760);
        copy.setAlignment(Pos.CENTER_LEFT);

        ImageView mascot = Images.viewByHeight(Images.BYEBEE_WAVE, 240);
        mascot.setManaged(true);

        StackPane banner = new StackPane(photo, shade, copy, mascot);
        banner.setMinSize(0, 0);
        banner.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane.setAlignment(copy, Pos.CENTER_LEFT);
        StackPane.setAlignment(mascot, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(mascot, new Insets(0, 64, 22, 0));
        banner.setStyle("-fx-background-radius: 26px; -fx-cursor: hand; "
                + "-fx-effect: dropshadow(gaussian, rgba(43,26,18,0.16), 18, 0, 0, 6);");
        banner.setOnMouseClicked(e -> nav.goPlotMenu());

        mascot.fitHeightProperty().bind(Bindings.max(150, banner.heightProperty().multiply(0.62)));

        root.heightProperty().addListener((obs, oldH, newH) -> {
            boolean compact = newH.doubleValue() <= 800;
            heading.setStyle("-fx-font-size: " + (compact ? "52px" : "74px") + "; -fx-font-weight: 800; -fx-text-fill: white;");
            subtitle.setStyle("-fx-font-size: " + (compact ? "19px" : "24px") + "; -fx-text-fill: #FFF3DF;");
            meta.setStyle("-fx-font-size: " + (compact ? "15px" : "18px") + "; -fx-font-weight: 600; -fx-text-fill: #FFE7A3;");
            copy.setSpacing(compact ? 10 : 16);
            // The tagline must stay on one line on large screens.
            copy.setMaxWidth(compact ? 760 : 980);
            StackPane.setMargin(mascot, new Insets(0, compact ? 42 : 90, compact ? 14 : 28, 0));
        });
        return banner;
    }

    private static GridPane lowerTiles(Navigator nav, Region root) {
        GridPane grid = new GridPane();
        grid.setHgap(22);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(44.4);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(27.8);
        c2.setHgrow(Priority.ALWAYS);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(27.8);
        c3.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2, c3);

        RowConstraints r = new RowConstraints();
        r.setPercentHeight(100);
        r.setVgrow(Priority.ALWAYS);
        grid.getRowConstraints().add(r);

        grid.add(familyDealTile(nav, root), 0, 0);
        grid.add(smallTile(root, "Sold out?",
                "Join the waitlist and get a queue ticket. We call you when a spot opens.",
                "Join Queue", Images.BYEBEE_SORRY, nav::goWaitlist), 1, 0);
        grid.add(smallTile(root, "About Jollibye",
                "Our student parody disclaimer and CC 104 credits.",
                "Read About", Images.BYEBEE_CELEBRATE, nav::goAbout), 2, 0);
        return grid;
    }

    private static HBox familyDealTile(Navigator nav, Region root) {
        StackPane photo = Images.responsiveCoverPane(Images.HERO_FAMILY_DEAL, 560, 420, 16, 0.50);

        Label pill = UiControls.badge("10% off for 3+ plots", "badge-gold");
        Label title = new Label("Family Meal Deal");
        title.getStyleClass().add("h2");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: 800;");
        Label desc = UiControls.wrapLabel(
                "Keep the whole family together: 2 to 6 side-by-side plots in one bundle.", "body", "muted");

        Button cta = UiControls.accentButton("Build Family Deal", nav::goFamilyDeal);
        cta.setMinWidth(Region.USE_PREF_SIZE);

        VBox body = new VBox(6, pill, title, desc, UiControls.spacer(), cta);
        body.setAlignment(Pos.TOP_LEFT);
        body.setMinWidth(0);
        HBox.setHgrow(body, Priority.ALWAYS);

        HBox card = new HBox(18, photo, body);
        card.getStyleClass().add("card");
        card.setMinSize(0, 0);
        card.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        card.setStyle("-fx-padding: 18px; -fx-cursor: hand;");
        card.setOnMouseClicked(e -> nav.goFamilyDeal());

        photo.prefWidthProperty().bind(card.widthProperty().multiply(0.36));
        photo.minWidthProperty().bind(card.widthProperty().multiply(0.34));
        photo.maxWidthProperty().bind(card.widthProperty().multiply(0.38));

        root.widthProperty().addListener((obs, o, w) -> {
            boolean compact = w.doubleValue() < 1500;
            title.setStyle("-fx-font-size: " + (compact ? "23px" : "30px") + "; -fx-font-weight: 800;");
            desc.setStyle("-fx-font-size: " + (compact ? "15px" : "18px") + ";");
        });
        return card;
    }

    private static HBox smallTile(Region root, String heading, String description, String ctaLabel, String iconPath, Runnable action) {
        Label title = new Label(heading);
        title.getStyleClass().add("h2");
        title.setStyle("-fx-font-size: 23px; -fx-font-weight: 800;");
        title.setMinWidth(Region.USE_PREF_SIZE);
        Label desc = UiControls.wrapLabel(description, "body", "muted");

        Button cta = UiControls.secondaryButton(ctaLabel, action);
        cta.setMinWidth(Region.USE_PREF_SIZE);

        VBox body = new VBox(6, title, desc, UiControls.spacer(), cta);
        body.setAlignment(Pos.TOP_LEFT);
        body.setMinWidth(0);
        HBox.setHgrow(body, Priority.ALWAYS);

        ImageView mascot = Images.viewByHeight(iconPath, 100);

        HBox card = new HBox(10, body, mascot);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("card");
        card.setMinSize(0, 0);
        card.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        card.setStyle("-fx-padding: 18px; -fx-cursor: hand;");
        card.setOnMouseClicked(e -> action.run());

        mascot.fitHeightProperty().bind(Bindings.min(160, Bindings.max(78, card.heightProperty().multiply(0.50))));

        root.widthProperty().addListener((obs, o, w) -> {
            boolean compact = w.doubleValue() < 1500;
            title.setStyle("-fx-font-size: " + (compact ? "22px" : "30px") + "; -fx-font-weight: 800;");
            desc.setStyle("-fx-font-size: " + (compact ? "15px" : "18px") + ";");
        });
        return card;
    }
}
