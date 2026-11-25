package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

/**
 * S11: About and Credits screen stating the student-parody disclaimer (REQ-056).
 */
public final class AboutScreen {
    private AboutScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("About Jollibye", nav::back, nav::goHome, nav::recordLogoClick));

        ImageView mascot = Images.view(Images.BYEBEE_CELEBRATE, 170);

        Label title = UiControls.wrapLabel(Copy.BRAND_NAME + " - " + Copy.TAGLINE, "h2", "price-red");
        Label slogan = UiControls.wrapLabel("\"" + Copy.SLOGAN + "\"", "h3");
        Label disclaimerTitle = new Label("Student Parody Disclaimer");
        disclaimerTitle.getStyleClass().add("h3");
        Label disclaimerBody = UiControls.wrapLabel(Copy.DISCLAIMER_FULL, "body");
        Label courseNote = UiControls.wrapLabel(
                "Built with Java 21 and JavaFX (BellSoft Liberica Full JDK 21) for CC 104: Data Structures and Algorithms.",
                "small", "muted");

        VBox textCol = new VBox(12, title, slogan, disclaimerTitle, disclaimerBody, courseNote);
        textCol.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        HBox cardBody = new HBox(28, mascot, textCol);
        cardBody.setAlignment(Pos.CENTER_LEFT);

        VBox card = UiControls.card(cardBody);
        card.setMaxWidth(980);

        VBox center = new VBox(card);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(28, 36, 36, 36));
        root.setCenter(UiControls.cleanScroll(center));

        return root;
    }
}
