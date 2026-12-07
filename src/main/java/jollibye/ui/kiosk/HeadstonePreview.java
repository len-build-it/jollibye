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
import jollibye.ui.common.Images;
import jollibye.ui.common.ProductCatalogUi;

/**
 * Live headstone preview: cover-cropped headstone photo that scales smoothly to its container
 * while keeping the engraved occupant name and epitaph aligned on the blank stone face.
 */
public final class HeadstonePreview {
    private static final double NATIVE_W = 480.0;
    private static final double NATIVE_H = 360.0;
    private static final String SERIF = "-fx-font-family: 'Georgia', 'Times New Roman', serif; ";

    private final StackPane frame;
    private final Pane stage = new Pane();
    private final ImageView photo = new ImageView();
    private final VBox engraving = new VBox(3);
    private final Label headerTag = new Label("IN LOVING MEMORY");
    private final Label occupantLabel = new Label();
    private final Label epitaphLabel = new Label();

    private Headstone activeHeadstone = Headstone.GRANITE;
    private boolean emptyEpitaph = true;

    public HeadstonePreview(String plotReference) {
        for (Label l : new Label[]{headerTag, occupantLabel, epitaphLabel}) {
            l.setWrapText(true);
            l.setTextAlignment(TextAlignment.CENTER);
            l.setAlignment(Pos.CENTER);
            l.setMinHeight(Region.USE_PREF_SIZE);
        }
        epitaphLabel.setMinHeight(0);
        engraving.getChildren().addAll(headerTag, occupantLabel, epitaphLabel);
        engraving.setAlignment(Pos.CENTER);
        engraving.setManaged(false);

        photo.setPreserveRatio(false);
        photo.setSmooth(true);
        photo.setManaged(false);

        stage.getChildren().addAll(photo, engraving);
        stage.setMinSize(0, 0);
        stage.setPrefSize(0, 0);
        stage.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Rectangle clip = new Rectangle();
        clip.setArcWidth(32);
        clip.setArcHeight(32);
        clip.widthProperty().bind(stage.widthProperty());
        clip.heightProperty().bind(stage.heightProperty());
        stage.setClip(clip);

        stage.widthProperty().addListener((o, a, b) -> layoutStone());
        stage.heightProperty().addListener((o, a, b) -> layoutStone());

        frame = new StackPane(stage);
        frame.setMinSize(120, 100);
        frame.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        frame.setStyle("-fx-background-radius: 16px; -fx-background-color: -jb-sand;");

        update(Headstone.GRANITE, "", "", plotReference);
    }

    public StackPane view() {
        return frame;
    }

    public void update(Headstone headstone, String occupantName, String epitaph, String plotReference) {
        this.activeHeadstone = headstone == null ? Headstone.GRANITE : headstone;
        occupantLabel.setText(occupantName == null || occupantName.isBlank()
                ? "To be determined" : occupantName.trim());
        String cleanEp = epitaph == null ? "" : epitaph.trim();
        this.emptyEpitaph = cleanEp.isEmpty();
        epitaphLabel.setText(emptyEpitaph ? "Your epitaph appears here" : cleanEp);

        Image img = Images.loadScaled(ProductCatalogUi.headstone(activeHeadstone).imagePath(), 640, 480);
        photo.setImage(img);
        layoutStone();
    }

    private void layoutStone() {
        double cw = stage.getWidth();
        double ch = stage.getHeight();
        if (cw <= 0 || ch <= 0) {
            return;
        }
        double scale = Math.max(cw / NATIVE_W, ch / NATIVE_H);
        double dw = NATIVE_W * scale;
        double dh = NATIVE_H * scale;
        double ox = (cw - dw) / 2.0;
        double oy = (ch - dh) / 2.0;

        photo.setFitWidth(dw);
        photo.setFitHeight(dh);
        photo.relocate(ox, oy);

        switch (activeHeadstone) {
            case GRANITE -> {
                placeEngraving(ox, oy, scale, 128, 72, 224, 196, 0);
                styleText("#EDE6DA", "rgba(0,0,0,0.85)", scale, 22);
            }
            case MARBLE -> {
                placeEngraving(ox, oy, scale, 128, 66, 224, 202, 0);
                styleText("#4A3B2E", "rgba(255,255,255,0.9)", scale, 22);
            }
            case BRONZE_PLAQUE -> {
                placeEngraving(ox, oy, scale, 96, 104, 296, 124, -13);
                styleText("#2E1B0A", "rgba(255,214,150,0.75)", scale, 19);
            }
        }
    }

    private void placeEngraving(
            double ox, double oy, double scale, double x, double y, double w, double h, double tilt
    ) {
        double cw = stage.getWidth();
        double ch = stage.getHeight();
        double ex = Math.max(12, ox + x * scale);
        double ey = Math.max(10, oy + y * scale);
        double ew = Math.max(40, Math.min(w * scale, cw - ex - 12));
        double eh = Math.max(40, Math.min(h * scale, ch - ey - 10));
        engraving.resizeRelocate(ex, ey, ew, eh);
        engraving.setRotate(tilt);
        for (Label l : new Label[]{headerTag, occupantLabel, epitaphLabel}) {
            l.setMaxWidth(Math.max(30, ew - 8));
        }
    }

    private void styleText(String ink, String depth, double scale, double baseNamePx) {
        String effect = "-fx-effect: dropshadow(one-pass-box, " + depth + ", 1, 0, 0, 1); -fx-text-fill: " + ink + "; ";
        int headerPx = (int) Math.max(8, Math.min(12, Math.round(11 * scale)));
        int namePx = (int) Math.max(13, Math.min(24, Math.round(baseNamePx * scale)));
        int epPx = (int) Math.max(10, Math.min(15, Math.round(14 * scale)));
        headerTag.setStyle(SERIF + effect + "-fx-font-size: " + headerPx + "px; -fx-font-weight: bold; -fx-opacity: 0.88;");
        occupantLabel.setStyle(SERIF + effect + "-fx-font-size: " + namePx + "px; -fx-font-weight: bold;");
        epitaphLabel.setStyle(SERIF + effect + "-fx-font-size: " + epPx + "px; -fx-font-style: italic; -fx-opacity: "
                + (emptyEpitaph ? "0.65;" : "1;"));
    }
}
