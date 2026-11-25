package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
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
        root.setPadding(new Insets(36, 48, 28, 48));

        ImageView logo = Images.view(Images.LOGO, 540);
        logo.setOnMouseClicked(e -> {
            e.consume();
            nav.recordLogoClick();
        });

        ImageView mascot = Images.view(Images.BYEBEE_WAVE, 280);

        Label slogan = new Label(Copy.SLOGAN);
        slogan.getStyleClass().add("h1");
        slogan.setStyle("-fx-text-fill: -jb-red;");

        Label tagline = new Label(Copy.TAGLINE);
        tagline.getStyleClass().addAll("h3", "muted");

        Button startBtn = UiControls.primaryButton(Copy.ATTRACT_CTA, nav::goHome);
        startBtn.setMinWidth(520);
        startBtn.setMinHeight(86);

        VBox center = new VBox(18, logo, mascot, slogan, tagline, startBtn);
        center.setAlignment(Pos.CENTER);
        center.setOnMouseClicked(e -> nav.goHome());
        root.setCenter(center);

        Label disclaimer = new Label(Copy.DISCLAIMER_SHORT);
        disclaimer.getStyleClass().add("caption");

        Button staffBtn = UiControls.ghostButton("Staff Login", nav::openStaffLogin);
        staffBtn.setStyle("-fx-font-size: 16px; -fx-min-height: 40px; -fx-padding: 0 16px; -fx-text-fill: -jb-muted;");

        HBox footer = new HBox(16, disclaimer, UiControls.spacer(), staffBtn);
        footer.setAlignment(Pos.CENTER_LEFT);
        root.setBottom(footer);

        return root;
    }
}
