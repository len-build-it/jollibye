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
        root.getStyleClass().add("kiosk");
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

        VBox center = new VBox(14, logo, mascot, slogan, tagline, startBtn);
        center.setAlignment(Pos.CENTER);
        center.setOnMouseClicked(e -> nav.goHome());
        root.setCenter(center);

        Label disclaimer = UiControls.wrapLabel(Copy.DISCLAIMER_SHORT, "caption");

        Button staffBtn = UiControls.ghostButton("Staff Login", nav::openStaffLogin);
        staffBtn.getStyleClass().add("btn-compact");
        staffBtn.setMinWidth(Region.USE_PREF_SIZE);
        staffBtn.setStyle("-fx-font-size: 14px; -fx-min-height: 36px; -fx-padding: 0 14px; -fx-text-fill: -jb-muted;");

        HBox footer = new HBox(16, disclaimer, UiControls.spacer(), staffBtn);
        footer.setAlignment(Pos.CENTER_LEFT);
        root.setBottom(footer);

        return root;
    }
}
