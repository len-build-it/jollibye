package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

/**
 * S01: Full-screen idle attract screen with Bye-Bee, logo, tagline, slogan, and tap-to-start CTA.
 */
public final class AttractScreen {
    private AttractScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(24, 40, 20, 40));

        ImageView logo = Images.view(Images.LOGO, 380);
        logo.setOnMouseClicked(e -> {
            e.consume();
            nav.recordLogoClick();
        });

        ImageView mascot = Images.view(Images.BYEBEE_WAVE, 210);

        Label slogan = new Label(Copy.SLOGAN);
        slogan.getStyleClass().add("h1");
        slogan.setStyle("-fx-text-fill: -jb-red;");

        Label tagline = new Label(Copy.TAGLINE);
        tagline.getStyleClass().addAll("h3", "muted");

        Button startBtn = UiControls.primaryButton(Copy.ATTRACT_CTA, nav::goHome);
        startBtn.setMinWidth(420);
        startBtn.setMinHeight(66);

        VBox panel = new VBox(12, logo, mascot, slogan, tagline, startBtn);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        panel.setStyle("-fx-background-color: rgba(255,248,236,0.9); -fx-background-radius: 32px; -fx-padding: 26px 60px 30px 60px;"
                + "-fx-effect: dropshadow(gaussian, rgba(43,26,18,0.28), 40, 0, 0, 12);");
        StackPane center = new StackPane(panel);
        center.setOnMouseClicked(e -> nav.goHome());
        root.setCenter(center);

        Label disclaimer = UiControls.wrapLabel(Copy.DISCLAIMER_SHORT, "caption");

        Button staffBtn = UiControls.ghostButton("Staff Login", nav::openStaffLogin);
        staffBtn.getStyleClass().add("btn-compact");
        staffBtn.setMinWidth(Region.USE_PREF_SIZE);
        staffBtn.setStyle("-fx-font-size: 14px; -fx-min-height: 36px; -fx-padding: 0 14px; -fx-text-fill: -jb-muted;");

        HBox footer = new HBox(16, disclaimer, UiControls.spacer(), staffBtn);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setStyle("-fx-background-color: rgba(255,248,236,0.9); -fx-background-radius: 999px; -fx-padding: 4px 8px 4px 18px;");
        root.setBottom(footer);

        // The park photo fills the whole screen behind the welcome panel; plain cream if it is missing.
        StackPane backdrop = new StackPane(root);
        backdrop.getStyleClass().add("kiosk");
        var photo = Images.class.getResource(Images.HERO_SINGLE_PLOT);
        if (photo != null) {
            backdrop.setStyle("-fx-background-image: url('" + photo.toExternalForm() + "');"
                    + "-fx-background-size: cover; -fx-background-position: center;");
        }
        return backdrop;
    }
}
