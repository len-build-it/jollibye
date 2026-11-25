package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import jollibye.domain.Headstone;
import jollibye.ui.common.UiControls;

/**
 * Pure-Java live headstone engraving preview that renders Granite, Marble, or Bronze plaque
 * styling along with the customer's live occupant name and epitaph text.
 */
public final class HeadstonePreview {
    private final VBox container;
    private final StackPane monumentBox = new StackPane();
    private final VBox engravingBox = new VBox(6);
    private final Label headerTag = new Label("IN LOVING MEMORY");
    private final Label occupantLabel = new Label("To be determined");
    private final Label epitaphLabel = new Label("\"Forever loved and remembered\"");
    private final Label plotTag = new Label();
    private final Region basePlinth = new Region();
    private final HBox topRivets = new HBox();
    private final HBox botRivets = new HBox();
    private final Label materialCaption = new Label();

    public HeadstonePreview(String plotReference) {
        Label title = new Label("Live Headstone Preview");
        title.getStyleClass().add("field-label");

        materialCaption.getStyleClass().add("caption");

        VBox topRow = new VBox(2, title, materialCaption);
        topRow.setAlignment(Pos.CENTER_LEFT);

        headerTag.setStyle("-fx-font-size: 10px; -fx-font-weight: bold;");
        occupantLabel.setWrapText(true);
        occupantLabel.setMinHeight(Region.USE_PREF_SIZE);
        occupantLabel.setAlignment(Pos.CENTER);

        epitaphLabel.setWrapText(true);
        epitaphLabel.setMinHeight(Region.USE_PREF_SIZE);
        epitaphLabel.setAlignment(Pos.CENTER);

        plotTag.setText(plotReference == null ? "" : plotReference);
        plotTag.setStyle("-fx-font-size: 10px; -fx-font-weight: 600;");

        engravingBox.getChildren().addAll(headerTag, occupantLabel, epitaphLabel, plotTag);
        engravingBox.setAlignment(Pos.CENTER);
        engravingBox.setPadding(new Insets(18, 22, 16, 22));
        engravingBox.setMaxWidth(260);

        topRivets.getChildren().addAll(rivet(), UiControls.spacer(), rivet());
        topRivets.setPadding(new Insets(10, 14, 0, 14));
        botRivets.getChildren().addAll(rivet(), UiControls.spacer(), rivet());
        botRivets.setPadding(new Insets(0, 14, 10, 14));
        StackPane.setAlignment(topRivets, Pos.TOP_CENTER);
        StackPane.setAlignment(botRivets, Pos.BOTTOM_CENTER);

        monumentBox.getChildren().addAll(engravingBox, topRivets, botRivets);
        monumentBox.setAlignment(Pos.CENTER);
        monumentBox.setPrefSize(290, 168);
        monumentBox.setMaxWidth(310);

        basePlinth.setPrefSize(320, 16);
        basePlinth.setMaxWidth(330);

        VBox stage = new VBox(0, monumentBox, basePlinth);
        stage.setAlignment(Pos.CENTER);
        stage.setPadding(new Insets(14, 16, 12, 16));
        stage.setStyle("-fx-background-color: linear-gradient(to bottom, #E8F4FB 0%, #FBF5E8 72%, #7EB472 72%, #679E5E 100%);"
                + "-fx-background-radius: 14px; -fx-border-color: -jb-line; -fx-border-radius: 14px;");

        container = new VBox(8, topRow, stage);
        update(Headstone.GRANITE, "", "", plotReference);
    }

    public VBox view() {
        return container;
    }

    public void update(Headstone headstone, String occupantName, String epitaph, String plotReference) {
        Headstone active = headstone == null ? Headstone.GRANITE : headstone;
        materialCaption.setText(active.displayName() + "  (" + active.price().format() + ")");

        String cleanOcc = (occupantName == null || occupantName.isBlank()) ? "To be determined" : occupantName.trim();
        occupantLabel.setText(cleanOcc);

        String cleanEp = epitaph == null ? "" : epitaph.trim();
        epitaphLabel.setText(cleanEp.isEmpty() ? "\"Your epitaph appears here...\"" : "\"" + cleanEp + "\"");
        if (plotReference != null) {
            plotTag.setText(plotReference);
        }

        switch (active) {
            case GRANITE -> {
                monumentBox.setPrefSize(270, 174);
                monumentBox.setStyle("-fx-background-color: linear-gradient(to bottom, #4A515B, #252A30);"
                        + "-fx-background-radius: 110 110 8 8; -fx-border-color: #8E97A3;"
                        + "-fx-border-width: 2; -fx-border-radius: 110 110 8 8;"
                        + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.22), 10, 0, 0, 3);");
                basePlinth.setStyle("-fx-background-color: #1F2328; -fx-background-radius: 4;");
                basePlinth.setVisible(true);
                basePlinth.setManaged(true);
                topRivets.setVisible(false);
                botRivets.setVisible(false);
                styleText("#CBD4DF", "#FFFFFF", "#DCE4EE", "#9AA5B4", cleanEp.isEmpty());
            }
            case MARBLE -> {
                monumentBox.setPrefSize(270, 174);
                monumentBox.setStyle("-fx-background-color: linear-gradient(to bottom right, #FFFFFF, #F2EDE4, #E8E1D5);"
                        + "-fx-background-radius: 110 110 8 8; -fx-border-color: #D7B97B;"
                        + "-fx-border-width: 2.5; -fx-border-radius: 110 110 8 8;"
                        + "-fx-effect: dropshadow(gaussian, rgba(59,31,14,0.16), 10, 0, 0, 3);");
                basePlinth.setStyle("-fx-background-color: #D8CFC2; -fx-background-radius: 4;");
                basePlinth.setVisible(true);
                basePlinth.setManaged(true);
                topRivets.setVisible(false);
                botRivets.setVisible(false);
                styleText("#8C7754", "#2B1A12", "#4B3B30", "#8A7A6E", cleanEp.isEmpty());
            }
            case BRONZE_PLAQUE -> {
                monumentBox.setPrefSize(304, 146);
                monumentBox.setStyle("-fx-background-color: linear-gradient(to bottom right, #A3713E, #6E4620);"
                        + "-fx-background-radius: 10; -fx-border-color: #F0CB8B;"
                        + "-fx-border-width: 3; -fx-border-radius: 10;"
                        + "-fx-effect: dropshadow(gaussian, rgba(59,31,14,0.24), 10, 0, 0, 3);");
                basePlinth.setStyle("-fx-background-color: #5C626A; -fx-background-radius: 4;");
                basePlinth.setVisible(true);
                basePlinth.setManaged(true);
                topRivets.setVisible(true);
                botRivets.setVisible(true);
                styleText("#F7DEB0", "#FFF5DE", "#FCE7BD", "#E4C185", cleanEp.isEmpty());
            }
        }
    }

    private void styleText(String hdr, String occ, String ep, String tag, boolean placeholderEp) {
        headerTag.setStyle("-fx-font-size: 10px; -fx-font-weight: 800; -fx-text-fill: " + hdr + ";");
        occupantLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 800; -fx-text-fill: " + occ + ";");
        epitaphLabel.setStyle("-fx-font-size: 13px; -fx-font-style: italic; -fx-text-fill: " + ep
                + "; -fx-opacity: " + (placeholderEp ? "0.72;" : "1.0;"));
        plotTag.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + tag + ";");
    }

    private static Circle rivet() {
        Circle c = new Circle(4.5, Color.web("#F2CE8E"));
        c.setStroke(Color.web("#5B3818"));
        c.setStrokeWidth(1.2);
        return c;
    }
}
