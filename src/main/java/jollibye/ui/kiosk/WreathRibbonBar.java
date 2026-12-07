package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.text.TextAlignment;
import jollibye.ui.common.Images;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Epitaph ideas rendered as Filipino funeral wreath ribbons (Direction A):
 * white satin sashes with gold trim and notched tails that switch to red with white text when picked.
 */
public final class WreathRibbonBar {
    private static final String[] IDEAS = {
            "Forever in our hearts",
            "Gone but never forgotten",
            "Checked out, never forgotten"
    };
    private static final double NATIVE_HEIGHT = 724.0;
    private static final double BAND_TOP = 235.0;
    private static final double BAND_HEIGHT = 260.0;

    private final HBox row = new HBox(10);
    private final Image whiteSash;
    private final Image redSash;
    private final Map<String, RibbonEntry> entries = new LinkedHashMap<>();
    private String selectedIdea = "";
    private boolean compactMode;

    public WreathRibbonBar(Consumer<String> onPick) {
        this.whiteSash = Images.loadScaled(Images.RIBBON_SASH_WHITE, 724, 241);
        this.redSash = Images.loadScaled(Images.RIBBON_SASH_RED, 724, 241);

        row.setAlignment(Pos.CENTER_LEFT);
        for (String idea : IDEAS) {
            RibbonEntry entry = buildRibbon(idea, onPick);
            entries.put(idea, entry);
            row.getChildren().add(entry.button);
        }
        refreshStyles();
    }

    public HBox view() {
        return row;
    }

    public void setCompact(boolean compact) {
        this.compactMode = compact;
        row.setSpacing(compact ? 6 : 12);
        refreshStyles();
    }

    public void syncText(String currentText) {
        String trimmed = currentText == null ? "" : currentText.trim();
        selectedIdea = entries.containsKey(trimmed) ? trimmed : "";
        refreshStyles();
    }

    private RibbonEntry buildRibbon(String idea, Consumer<String> onPick) {
        Label text = new Label(idea);
        text.setWrapText(true);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setAlignment(Pos.CENTER);

        StackPane graphic = new StackPane();
        graphic.setMinSize(0, 64);
        graphic.setPrefHeight(68);
        graphic.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ImageView bg = null;
        if (whiteSash != null && redSash != null && whiteSash.getWidth() > 0 && whiteSash.getHeight() > 0) {
            bg = new ImageView(whiteSash);
            bg.setSmooth(true);
            bg.setPreserveRatio(false);
            bg.setViewport(sashViewport(whiteSash));
            bg.fitWidthProperty().bind(graphic.widthProperty());
            bg.fitHeightProperty().bind(graphic.heightProperty());
            graphic.getChildren().add(bg);
        }
        graphic.getChildren().add(text);
        StackPane.setMargin(text, new Insets(10, 26, 10, 26));

        Button btn = new Button();
        btn.getStyleClass().add("ribbon-btn");
        btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        btn.setGraphic(graphic);
        btn.setMinWidth(0);
        btn.setPrefWidth(0);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setMinHeight(64);
        btn.setPrefHeight(68);
        btn.setOnAction(e -> {
            selectedIdea = idea;
            refreshStyles();
            if (onPick != null) {
                onPick.accept(idea);
            }
        });
        HBox.setHgrow(btn, Priority.ALWAYS);

        return new RibbonEntry(btn, bg, text);
    }

    private void refreshStyles() {
        double h = compactMode ? 64 : 72;
        int fontPx = compactMode ? 12 : 16;
        Insets textInsets = compactMode ? new Insets(8, 22, 8, 22) : new Insets(10, 30, 10, 30);

        for (Map.Entry<String, RibbonEntry> mapEntry : entries.entrySet()) {
            boolean picked = mapEntry.getKey().equals(selectedIdea);
            RibbonEntry item = mapEntry.getValue();
            item.button.setPrefHeight(h);
            StackPane.setMargin(item.text, textInsets);
            item.text.setStyle("-fx-font-family: 'Georgia', 'Times New Roman', serif; "
                    + "-fx-font-weight: 700; -fx-font-size: " + fontPx + "px; -fx-text-fill: "
                    + (picked ? "#FFFFFF;" : "#7A5B0C;"));

            if (item.bg != null) {
                Image img = picked ? redSash : whiteSash;
                item.bg.setImage(img);
                item.bg.setViewport(sashViewport(img));
                item.button.getStyleClass().removeAll("ribbon-fallback", "ribbon-fallback-on");
            } else {
                item.button.getStyleClass().removeAll("ribbon-fallback", "ribbon-fallback-on");
                item.button.getStyleClass().add(picked ? "ribbon-fallback-on" : "ribbon-fallback");
            }
        }
    }

    private static Rectangle2D sashViewport(Image img) {
        double ih = img.getHeight();
        return new Rectangle2D(0, ih * (BAND_TOP / NATIVE_HEIGHT), img.getWidth(), ih * (BAND_HEIGHT / NATIVE_HEIGHT));
    }

    private record RibbonEntry(Button button, ImageView bg, Label text) {
    }
}
