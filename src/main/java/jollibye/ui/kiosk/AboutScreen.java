package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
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
 * S11: About and Credits screen stating the student-parody disclaimer (REQ-056).
 */
public final class AboutScreen {
    private AboutScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("About Jollibye", nav::back, nav::goHome, nav::recordLogoClick));

        ImageView mascot = Images.view(Images.BYEBEE_CELEBRATE, 220);

        Label title = new Label(Copy.BRAND_NAME + " - " + Copy.TAGLINE);
        title.getStyleClass().add("h2");
        title.setStyle("-fx-text-fill: -jb-red;");

        Label slogan = new Label("\"" + Copy.SLOGAN + "\"");
        slogan.getStyleClass().add("h3");

        Label disclaimerTitle = new Label("Student Parody Disclaimer");
        disclaimerTitle.getStyleClass().add("h3");

        Label disclaimerBody = new Label(Copy.DISCLAIMER_FULL);
        disclaimerBody.getStyleClass().add("body");
        disclaimerBody.setWrapText(true);
        disclaimerBody.setMaxWidth(820);

        Label courseNote = new Label("Built with Java 21 and JavaFX (BellSoft Liberica Full JDK 21) for CC 104: Data Structures and Algorithms.");
        courseNote.getStyleClass().addAll("small", "muted");
        courseNote.setWrapText(true);

        VBox textCol = new VBox(16, title, slogan, disclaimerTitle, disclaimerBody, courseNote);
        textCol.setAlignment(Pos.CENTER_LEFT);

        HBox cardBody = new HBox(40, mascot, textCol);
        cardBody.setAlignment(Pos.CENTER);

        VBox card = UiControls.card(cardBody);
        card.setMaxWidth(1160);

        VBox center = new VBox(card);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(48));
        root.setCenter(center);

        return root;
    }
}
