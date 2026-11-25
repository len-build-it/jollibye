package jollibye.ui.common;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import jollibye.domain.AddOn;
import jollibye.domain.Headstone;

/**
 * Pure-Java vector fallback illustrations for product cards whenever AI PNG mockups
 * have not yet been dropped into src/main/resources/jollibye/images/.
 */
public final class ProductArtwork {
    private ProductArtwork() {
    }

    public static StackPane sectionArt(String sectionId, double w, double h, double radius) {
        Pane canvas = new Pane();
        canvas.setPrefSize(w, h);

        String topHex;
        String midHex;
        String hill1Hex;
        String hill2Hex;
        String sunHex;
        switch (sectionId) {
            case "HILL" -> { topHex = "#B7E4FA"; midHex = "#E9F7FE"; hill1Hex = "#5E9E6E"; hill2Hex = "#3E7D52"; sunHex = "#FFD65A"; }
            case "GRDN" -> { topHex = "#D2F0FB"; midHex = "#FFF6E3"; hill1Hex = "#78B872"; hill2Hex = "#519655"; sunHex = "#FFE066"; }
            case "SUNR" -> { topHex = "#FFBE88"; midHex = "#FFE8B6"; hill1Hex = "#7FA95D"; hill2Hex = "#5A8746"; sunHex = "#FFF3A1"; }
            case "FAMT" -> { topHex = "#C6E7F9"; midHex = "#F8F3E6"; hill1Hex = "#6BA56F"; hill2Hex = "#488152"; sunHex = "#FFCF56"; }
            default     -> { topHex = "#CFE8DF"; midHex = "#EEF7F0"; hill1Hex = "#63966F"; hill2Hex = "#3F7350"; sunHex = "#FDE68A"; }
        }

        Rectangle sky = new Rectangle(w, h);
        sky.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(topHex)), new Stop(0.62, Color.web(midHex)), new Stop(1, Color.web(hill1Hex))));
        canvas.getChildren().add(sky);

        Circle sun = new Circle(w * 0.78, h * 0.24, Math.min(w, h) * 0.14, Color.web(sunHex));
        Ellipse cloud1 = new Ellipse(w * 0.24, h * 0.22, w * 0.12, h * 0.07);
        cloud1.setFill(Color.web("#FFFFFF", 0.78));
        Ellipse cloud2 = new Ellipse(w * 0.34, h * 0.24, w * 0.09, h * 0.055);
        cloud2.setFill(Color.web("#FFFFFF", 0.72));
        canvas.getChildren().addAll(sun, cloud1, cloud2);

        Ellipse backHill = new Ellipse(w * 0.30, h * 0.90, w * 0.56, h * 0.42);
        backHill.setFill(Color.web(hill1Hex));
        Ellipse frontHill = new Ellipse(w * 0.72, h * 0.96, w * 0.62, h * 0.40);
        frontHill.setFill(Color.web(hill2Hex));
        canvas.getChildren().addAll(backHill, frontHill);

        // Decorative stone path + miniature markers/trees per section personality
        Polygon path = new Polygon(w * 0.44, h * 0.58, w * 0.54, h * 0.58, w * 0.68, h, w * 0.34, h);
        path.setFill(Color.web("#F7EFE2", 0.88));
        canvas.getChildren().add(path);

        addTree(canvas, w * 0.16, h * 0.62, h * 0.16, "#2F6641");
        addTree(canvas, w * 0.84, h * 0.58, h * 0.18, "#295B3A");
        if ("GRDN".equals(sectionId)) {
            addFlowerDot(canvas, w * 0.28, h * 0.78, "#E85D75");
            addFlowerDot(canvas, w * 0.33, h * 0.84, "#FFCB3D");
            addFlowerDot(canvas, w * 0.70, h * 0.80, "#E85D75");
            addFlowerDot(canvas, w * 0.75, h * 0.75, "#FFFFFF");
        } else if ("FAMT".equals(sectionId)) {
            for (int i = 0; i < 4; i++) {
                Rectangle marker = new Rectangle(w * (0.24 + i * 0.15), h * 0.67, w * 0.06, h * 0.12);
                marker.setArcWidth(6);
                marker.setArcHeight(6);
                marker.setFill(Color.web("#FFFFFF", 0.92));
                canvas.getChildren().add(marker);
            }
        }
        return clipFrame(canvas, w, h, radius);
    }

    public static StackPane headstoneArt(Headstone headstone, double w, double h, double radius) {
        Pane canvas = new Pane();
        canvas.setPrefSize(w, h);

        Rectangle bg = new Rectangle(w, h);
        bg.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#EAF5FC")), new Stop(0.72, Color.web("#FFF8EC")), new Stop(1, Color.web("#7AB06E"))));
        Rectangle lawn = new Rectangle(0, h * 0.72, w, h * 0.28);
        lawn.setFill(Color.web("#669E60"));
        canvas.getChildren().addAll(bg, lawn);

        if (headstone == Headstone.BRONZE_PLAQUE) {
            Rectangle border = new Rectangle(w * 0.18, h * 0.34, w * 0.64, h * 0.40);
            border.setArcWidth(12);
            border.setArcHeight(12);
            border.setFill(Color.web("#5D636B"));
            Rectangle plaque = new Rectangle(w * 0.22, h * 0.39, w * 0.56, h * 0.30);
            plaque.setArcWidth(8);
            plaque.setArcHeight(8);
            plaque.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#A87743")), new Stop(1, Color.web("#6D4722"))));
            plaque.setStroke(Color.web("#E9C284"));
            plaque.setStrokeWidth(2);
            Rectangle line1 = new Rectangle(w * 0.32, h * 0.49, w * 0.36, 4);
            line1.setFill(Color.web("#F6DCAA"));
            Rectangle line2 = new Rectangle(w * 0.37, h * 0.58, w * 0.26, 3);
            line2.setFill(Color.web("#E6C384"));
            canvas.getChildren().addAll(border, plaque, line1, line2);
        } else {
            boolean marble = headstone == Headstone.MARBLE;
            Color topColor = marble ? Color.web("#FFFFFF") : Color.web("#4A515B");
            Color botColor = marble ? Color.web("#E5DFD5") : Color.web("#272C33");
            Color stroke = marble ? Color.web("#D2C7B8") : Color.web("#7B8490");
            Color engrave = marble ? Color.web("#6E655D") : Color.web("#D6DDE6");

            Rectangle plinth = new Rectangle(w * 0.22, h * 0.68, w * 0.56, h * 0.12);
            plinth.setArcWidth(6);
            plinth.setArcHeight(6);
            plinth.setFill(botColor);

            Rectangle stone = new Rectangle(w * 0.30, h * 0.20, w * 0.40, h * 0.50);
            stone.setArcWidth(w * 0.24);
            stone.setArcHeight(w * 0.24);
            stone.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, topColor), new Stop(1, botColor)));
            stone.setStroke(stroke);
            stone.setStrokeWidth(2);

            Rectangle line1 = new Rectangle(w * 0.38, h * 0.38, w * 0.24, 4);
            line1.setFill(engrave);
            Rectangle line2 = new Rectangle(w * 0.41, h * 0.47, w * 0.18, 3);
            line2.setFill(engrave);
            canvas.getChildren().addAll(plinth, stone, line1, line2);
        }
        return clipFrame(canvas, w, h, radius);
    }

    public static StackPane addOnArt(AddOn addOn, double w, double h, double radius) {
        Pane canvas = new Pane();
        canvas.setPrefSize(w, h);

        String bgStart;
        String bgEnd;
        String accent;
        String glyph;
        switch (addOn) {
            case JOLLY_SPOOK_GHETTI -> { bgStart = "#FFE8EC"; bgEnd = "#FFF7E8"; accent = "#C7253E"; glyph = "FLOWERS"; }
            case REST_IN_PEACH_MANGO_PIE -> { bgStart = "#FFF0CE"; bgEnd = "#FFF9EC"; accent = "#D98A00"; glyph = "CANDLES"; }
            case BURIAL_STEAK -> { bgStart = "#E1F5E6"; bgEnd = "#F5FBF3"; accent = "#2E7D4F"; glyph = "LAWN CARE"; }
            case TOMB_BURGER -> { bgStart = "#E2F1FB"; bgEnd = "#F7FBFE"; accent = "#1F5F8B"; glyph = "PHOTO PLATE"; }
            default -> { bgStart = "#F6EBDC"; bgEnd = "#FFF9F0"; accent = "#8A5A32"; glyph = "VISIT BENCH"; }
        }

        Rectangle bg = new Rectangle(w, h);
        bg.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(bgStart)), new Stop(1, Color.web(bgEnd))));
        canvas.getChildren().add(bg);

        Circle halo = new Circle(w * 0.5, w >= 120 ? h * 0.42 : h * 0.5, Math.min(w, h) * 0.30, Color.web("#FFFFFF", 0.85));
        halo.setStroke(Color.web(accent, 0.35));
        halo.setStrokeWidth(2);
        canvas.getChildren().add(halo);

        drawAddOnEmblem(canvas, addOn, w * 0.5, w >= 120 ? h * 0.42 : h * 0.5, Math.min(w, h) * 0.19, Color.web(accent));

        StackPane frame = clipFrame(canvas, w, h, radius);
        if (w >= 120) {
            Label tag = new Label(glyph);
            tag.setStyle("-fx-font-size: 11px; -fx-font-weight: 800; -fx-text-fill: " + accent
                    + "; -fx-background-color: rgba(255,255,255,0.92); -fx-background-radius: 999; -fx-padding: 3 10;");
            StackPane.setAlignment(tag, Pos.BOTTOM_CENTER);
            StackPane.setMargin(tag, new javafx.geometry.Insets(0, 0, 8, 0));
            frame.getChildren().add(tag);
        }
        return frame;
    }

    private static void drawAddOnEmblem(Pane c, AddOn addOn, double cx, double cy, double r, Color accent) {
        switch (addOn) {
            case JOLLY_SPOOK_GHETTI -> {
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    c.getChildren().add(new Circle(cx + Math.cos(a) * r * 0.72, cy + Math.sin(a) * r * 0.72, r * 0.45, accent));
                }
                c.getChildren().add(new Circle(cx, cy, r * 0.38, Color.web("#FFCB3D")));
            }
            case REST_IN_PEACH_MANGO_PIE -> {
                Rectangle body = new Rectangle(cx - r * 0.45, cy - r * 0.2, r * 0.9, r * 1.15);
                body.setArcWidth(6);
                body.setArcHeight(6);
                body.setFill(Color.web("#FFE49E"));
                body.setStroke(accent);
                Ellipse flame = new Ellipse(cx, cy - r * 0.58, r * 0.28, r * 0.42);
                flame.setFill(Color.web("#FF8C24"));
                c.getChildren().addAll(body, flame);
            }
            case BURIAL_STEAK -> {
                Ellipse turf = new Ellipse(cx, cy + r * 0.45, r * 1.1, r * 0.45);
                turf.setFill(accent);
                Polygon leaf1 = new Polygon(cx, cy + r * 0.3, cx - r * 0.6, cy - r * 0.55, cx - r * 0.1, cy - r * 0.2);
                leaf1.setFill(Color.web("#4CAF6D"));
                Polygon leaf2 = new Polygon(cx, cy + r * 0.3, cx + r * 0.6, cy - r * 0.55, cx + r * 0.1, cy - r * 0.2);
                leaf2.setFill(Color.web("#3B995C"));
                c.getChildren().addAll(turf, leaf1, leaf2);
            }
            case TOMB_BURGER -> {
                Ellipse outer = new Ellipse(cx, cy, r * 0.85, r * 1.05);
                outer.setFill(Color.WHITE);
                outer.setStroke(accent);
                outer.setStrokeWidth(3);
                Circle head = new Circle(cx, cy - r * 0.22, r * 0.28, Color.web("#90BBD8"));
                Ellipse shoulders = new Ellipse(cx, cy + r * 0.35, r * 0.46, r * 0.30);
                shoulders.setFill(Color.web("#90BBD8"));
                c.getChildren().addAll(outer, head, shoulders);
            }
            case COFFINJOY_BUCKET -> {
                Rectangle back = new Rectangle(cx - r * 1.0, cy - r * 0.55, r * 2.0, r * 0.42);
                back.setArcWidth(6);
                back.setArcHeight(6);
                back.setFill(accent);
                Rectangle seat = new Rectangle(cx - r * 1.05, cy, r * 2.1, r * 0.30);
                seat.setArcWidth(5);
                seat.setArcHeight(5);
                seat.setFill(Color.web("#B07D4F"));
                Rectangle leg1 = new Rectangle(cx - r * 0.82, cy + r * 0.30, r * 0.22, r * 0.60);
                leg1.setFill(Color.web("#5B4636"));
                Rectangle leg2 = new Rectangle(cx + r * 0.60, cy + r * 0.30, r * 0.22, r * 0.60);
                leg2.setFill(Color.web("#5B4636"));
                c.getChildren().addAll(back, seat, leg1, leg2);
            }
        }
    }

    private static void addTree(Pane c, double x, double y, double r, String colorHex) {
        Rectangle trunk = new Rectangle(x - r * 0.16, y, r * 0.32, r * 1.1);
        trunk.setFill(Color.web("#6B4C35"));
        Circle canopy = new Circle(x, y - r * 0.15, r, Color.web(colorHex));
        c.getChildren().addAll(trunk, canopy);
    }

    private static void addFlowerDot(Pane c, double x, double y, String colorHex) {
        c.getChildren().add(new Circle(x, y, 4.5, Color.web(colorHex)));
    }

    private static StackPane clipFrame(Node content, double w, double h, double radius) {
        StackPane frame = new StackPane(content);
        frame.setMinSize(w, h);
        frame.setPrefSize(w, h);
        frame.setMaxSize(w, h);
        Rectangle clip = new Rectangle(w, h);
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        frame.setClip(clip);
        return frame;
    }
}
