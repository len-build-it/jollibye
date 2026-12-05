package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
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
 * S02 Home: a wide photo banner with the greeting and "Start My Order", then a Family Meal Deal promo
 * beside smaller Waitlist and About links, scaling from 1280x720 to 1920x1080.
 */
public final class HomeScreen {
    private static final double HERO_WIDTH = 1148;
    private static final double HERO_HEIGHT = 300;

    private HomeScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Welcome to Jollibye", nav::goAttract, null, nav::recordLogoClick));

        VBox content = new VBox(18, heroBanner(nav), lowerRow(nav));
        content.setPadding(new Insets(20, 36, 18, 36));
        content.setMaxWidth(HERO_WIDTH + 72);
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

    /** One wide photo banner with the greeting and main call to action laid over it. */
    private static StackPane heroBanner(Navigator nav) {
        Node photo = ProductCatalogUi.heroVisual(false, HERO_WIDTH, HERO_HEIGHT, 20);
        Region shade = new Region();
        shade.setStyle("-fx-background-color: linear-gradient(to right, rgba(43,26,18,0.82) 0%, "
                + "rgba(43,26,18,0.55) 38%, rgba(43,26,18,0) 68%); -fx-background-radius: 20px;");

        Label eyebrow = UiControls.badge("NOW SERVING  ·  5 NEIGHBORHOODS", "badge-gold");
        Label heading = new Label(Copy.SLOGAN);
        heading.setStyle("-fx-font-size: 46px; -fx-font-weight: 800; -fx-text-fill: white;");
        Label subtitle = new Label(Copy.HOME_SUBTITLE);
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(470);
        subtitle.setMinHeight(Region.USE_PREF_SIZE);
        subtitle.setStyle("-fx-font-size: 17px; -fx-text-fill: rgba(255,255,255,0.92);");

        Button order = UiControls.primaryButton("Start My Order  →", nav::goPlotMenu);
        order.setMinWidth(Region.USE_PREF_SIZE);
        Label hint = new Label("Browse plots, pick a row, build your combo.");
        hint.setStyle("-fx-font-size: 14px; -fx-text-fill: rgba(255,255,255,0.8);");
        VBox text = new VBox(12, eyebrow, heading, subtitle, new VBox(8, order, hint));
        text.setPadding(new Insets(34, 40, 30, 40));
        text.setMaxWidth(560);
        text.setAlignment(Pos.CENTER_LEFT);

        ImageView mascot = Images.view(Images.BYEBEE_WAVE, 150);
        StackPane banner = new StackPane(photo, shade, text, mascot);
        StackPane.setAlignment(text, Pos.CENTER_LEFT);
        StackPane.setAlignment(mascot, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(mascot, new Insets(0, 34, 18, 0));
        banner.setMaxSize(HERO_WIDTH, HERO_HEIGHT);
        banner.setPrefSize(HERO_WIDTH, HERO_HEIGHT);
        banner.setStyle("-fx-effect: dropshadow(gaussian, rgba(59,31,14,0.22), 18, 0, 0, 6); -fx-cursor: hand;");
        banner.setOnMouseClicked(e -> nav.goPlotMenu());
        return banner;
    }

    /** A wide Family Meal Deal promo beside two smaller stacked links, so the page reads like a menu board. */
    private static HBox lowerRow(Navigator nav) {
        Node art = ProductCatalogUi.heroVisual(true, 260, 176, 14);
        Label pill = UiControls.badge("10% OFF FOR 3+ PLOTS", "badge-gold");
        StackPane visual = new StackPane(art, pill);
        StackPane.setAlignment(pill, Pos.TOP_LEFT);
        StackPane.setMargin(pill, new Insets(10));

        Label title = new Label("Family Meal Deal");
        title.getStyleClass().add("h2");
        Label desc = UiControls.wrapLabel(
                "Keep the whole family together: 2 to 6 side-by-side plots in one bundle.", "body", "muted");
        Button cta = UiControls.accentButton("Build Family Deal", nav::goFamilyDeal);
        cta.setMinWidth(Region.USE_PREF_SIZE);
        VBox text = new VBox(8, title, desc, UiControls.spacer(), cta);
        text.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(text, Priority.ALWAYS);
        VBox.setVgrow(text.getChildren().get(2), Priority.ALWAYS);

        HBox promo = new HBox(20, visual, text);
        promo.getStyleClass().add("card");
        promo.setStyle("-fx-padding: 16px; -fx-cursor: hand;");
        promo.setOnMouseClicked(e -> nav.goFamilyDeal());
        HBox.setHgrow(promo, Priority.ALWAYS);

        HBox waitlist = compactTile("Sold out?", "Join the waitlist and get a queue ticket.", "Join Queue", nav::goWaitlist);
        HBox about = compactTile("About Jollibye", "Our student parody, team, and CC 104 credits.", "Read About", nav::goAbout);
        VBox.setVgrow(waitlist, Priority.ALWAYS);
        VBox.setVgrow(about, Priority.ALWAYS);
        VBox side = new VBox(14, waitlist, about);
        side.setPrefWidth(380);
        side.setMinWidth(340);

        HBox row = new HBox(18, promo, side);
        row.setMaxWidth(HERO_WIDTH);
        return row;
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
        return row;
    }
}
