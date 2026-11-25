package jollibye;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        VBox root = new VBox(24);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("kiosk");

        var logoUrl = getClass().getResource("/jollibye/images/logo.png");
        if (logoUrl != null) {
            ImageView logo = new ImageView(new Image(logoUrl.toExternalForm()));
            logo.setPreserveRatio(true);
            logo.setFitWidth(560);
            root.getChildren().add(logo);
        }

        Label tagline = new Label("A service to die for.");
        tagline.getStyleClass().add("h2");
        root.getChildren().add(tagline);

        Scene scene = new Scene(root, 1280, 720);
        var cssUrl = getClass().getResource("/jollibye/jollibye.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Jollibye");
        stage.setScene(scene);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);
        stage.show();
    }
}
