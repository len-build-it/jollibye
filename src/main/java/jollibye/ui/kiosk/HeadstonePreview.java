package jollibye.ui.kiosk;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;
import jollibye.domain.Headstone;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.Images;

/**
 * Live headstone preview: the chosen headstone photo with the customer's occupant name and
 * epitaph engraved on its blank face. Falls back to a drawn stone when the photo is missing.
 */
public final class HeadstonePreview {
    private static final double WIDTH = 340;
    private static final double HEIGHT = WIDTH * 0.75;
    private static final double SCALE = WIDTH / 480.0;
    private static final String SERIF = "-fx-font-family: 'Georgia', 'Times New Roman', serif; ";

    private final VBox container;
    private final Pane stage = new Pane();
    private final ImageView photo = new ImageView();
    private final VBox engraving = new VBox(4);
    private final Label headerTag = new Label("IN LOVING MEMORY");
    private final Label occupantLabel = new Label();
    private final Label epitaphLabel = new Label();
    private final Label plotTag = new Label();
    private final Label materialCaption = new Label();

    public HeadstonePreview(String plotReference) {
        Label title = new Label("Live Headstone Preview");
        title.getStyleClass().add("field-label");
        materialCaption.getStyleClass().add("caption");

        for (Label l : new Label[]{headerTag, occupantLabel, epitaphLabel, plotTag}) {
            l.setWrapText(true);
            l.setTextAlignment(TextAlignment.CENTER);
            l.setAlignment(Pos.CENTER);
            l.setMinHeight(Region.USE_PREF_SIZE);
        }
        epitaphLabel.setMinHeight(0); // a long epitaph shortens with an ellipsis instead of spilling off the stone
        engraving.getChildren().addAll(headerTag, occupantLabel, epitaphLabel, plotTag);
        engraving.setAlignment(Pos.CENTER);

        photo.setPreserveRatio(true);
        photo.setSmooth(true);
        photo.setFitWidth(WIDTH);
        stage.getChildren().addAll(photo, engraving);
        stage.setMinSize(WIDTH, HEIGHT);
        stage.setPrefSize(WIDTH, HEIGHT);
        stage.setMaxSize(WIDTH, HEIGHT);
        Rectangle clip = new Rectangle(WIDTH, HEIGHT);
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        stage.setClip(clip);

        StackPane frame = new StackPane(stage);
        frame.setMaxWidth(WIDTH);
        frame.setStyle("-fx-background-radius: 14px; -fx-effect: dropshadow(gaussian, rgba(59,31,14,0.18), 12, 0, 0, 4);");

        container = new VBox(8, new VBox(2, title, materialCaption), frame);
        update(Headstone.GRANITE, "", "", plotReference);
    }

    public VBox view() {
        return container;
    }

    public void update(Headstone headstone, String occupantName, String epitaph, String plotReference) {
        Headstone active = headstone == null ? Headstone.GRANITE : headstone;
        materialCaption.setText(active.displayName() + "  (" + active.price().format() + ")");

        occupantLabel.setText(occupantName == null || occupantName.isBlank() ? "To be determined" : occupantName.trim());
        String cleanEp = epitaph == null ? "" : epitaph.trim();
        epitaphLabel.setText(cleanEp.isEmpty() ? "Your epitaph appears here" : "“" + cleanEp + "”");
        if (plotReference != null) {
            plotTag.setText(plotReference);
        }

        Image img = Images.load(ProductCatalogUi.headstone(active).imagePath());
        photo.setImage(img);
        stage.setStyle(img == null ? fallbackBackground(active) : "");

        // Blank-face boxes measured on the 480x360 product photos: x, y, width, height, tilt.
        switch (active) {
            case GRANITE -> {
                placeEngraving(128, 72, 224, 196, 0);
                styleText("#E4E8ED", "rgba(0,0,0,0.85)", 17, cleanEp.isEmpty());
            }
            case MARBLE -> {
                placeEngraving(128, 66, 224, 202, 0);
                styleText("#4A3B2E", "rgba(255,255,255,0.9)", 17, cleanEp.isEmpty());
            }
            case BRONZE_PLAQUE -> {
                placeEngraving(96, 104, 296, 124, -13);
                styleText("#2E1B0A", "rgba(255,214,150,0.75)", 15, cleanEp.isEmpty());
            }
        }
    }

    private void placeEngraving(double x, double y, double w, double h, double tilt) {
        engraving.setPrefSize(w * SCALE, h * SCALE);
        engraving.setMaxSize(w * SCALE, h * SCALE);
        engraving.setLayoutX(x * SCALE);
        engraving.setLayoutY(y * SCALE);
        engraving.setRotate(tilt);
        for (Label l : new Label[]{headerTag, occupantLabel, epitaphLabel, plotTag}) {
            l.setMaxWidth(w * SCALE - 12);
        }
    }

    /** Text cut into the stone: a fill colour plus a one-pixel shadow or highlight for depth. */
    private void styleText(String ink, String depth, int nameSize, boolean placeholderEp) {
        String effect = "-fx-effect: dropshadow(one-pass-box, " + depth + ", 1, 0, 0, 1); -fx-text-fill: " + ink + "; ";
        headerTag.setStyle(SERIF + effect + "-fx-font-size: 9px; -fx-font-weight: bold; -fx-opacity: 0.85;");
        occupantLabel.setStyle(SERIF + effect + "-fx-font-size: " + nameSize + "px; -fx-font-weight: bold;");
        epitaphLabel.setStyle(SERIF + effect + "-fx-font-size: 12px; -fx-font-style: italic; -fx-opacity: "
                + (placeholderEp ? "0.6;" : "1;"));
        plotTag.setStyle(SERIF + effect + "-fx-font-size: 9px; -fx-opacity: 0.75;");
    }

    private static String fallbackBackground(Headstone headstone) {
        String stone = switch (headstone) {
            case GRANITE -> "#2F343B";
            case MARBLE -> "#EEE9E1";
            case BRONZE_PLAQUE -> "#8A5A2C";
        };
        return "-fx-background-color: linear-gradient(to bottom, #CFE8F6 0%, #F5EFD9 62%, #6FA866 62%, #5B9354 100%), "
                + stone + "; -fx-background-insets: 0, 34 76 44 76; -fx-background-radius: 0, 90 90 6 6;";
    }
}
