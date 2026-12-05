package jollibye.ui.common;

import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;
import java.util.Map;

public final class Images {
    public static final String LOGO = "/jollibye/images/logo.png";
    public static final String BYEBEE_WAVE = "/jollibye/images/byebee-wave.png";
    public static final String BYEBEE_CELEBRATE = "/jollibye/images/byebee-celebrate.png";
    public static final String BYEBEE_SORRY = "/jollibye/images/byebee-sorry.png";

    public static final String HERO_SINGLE_PLOT = "/jollibye/images/hero-single-plot.png";
    public static final String HERO_FAMILY_DEAL = "/jollibye/images/hero-family-deal.png";

    public static final String SECTION_HILL = "/jollibye/images/section-hill.png";
    public static final String SECTION_GRDN = "/jollibye/images/section-grdn.png";
    public static final String SECTION_SUNR = "/jollibye/images/section-sunr.png";
    public static final String SECTION_FAMT = "/jollibye/images/section-famt.png";
    public static final String SECTION_QUIE = "/jollibye/images/section-quie.png";

    public static final String HEADSTONE_GRANITE = "/jollibye/images/headstone-granite.png";
    public static final String HEADSTONE_MARBLE = "/jollibye/images/headstone-marble.png";
    public static final String HEADSTONE_BRONZE = "/jollibye/images/headstone-bronze.png";

    public static final String ADDON_SPOOKGHETTI = "/jollibye/images/addon-spookghetti.png";
    public static final String ADDON_PEACHPIE = "/jollibye/images/addon-peachpie.png";
    public static final String ADDON_BURIALSTEAK = "/jollibye/images/addon-burialsteak.png";
    public static final String ADDON_TOMBBURGER = "/jollibye/images/addon-tombburger.png";
    public static final String ADDON_COFFINJOY = "/jollibye/images/addon-coffinjoy.png";

    private static final Map<String, Image> CACHE = new HashMap<>();

    private Images() {
    }

    public static boolean exists(String resourcePath) {
        return load(resourcePath) != null;
    }

    public static Image load(String resourcePath) {
        if (resourcePath == null) {
            return null;
        }
        if (CACHE.containsKey(resourcePath)) {
            return CACHE.get(resourcePath);
        }
        var url = Images.class.getResource(resourcePath);
        Image img = url == null ? null : new Image(url.toExternalForm());
        CACHE.put(resourcePath, img);
        return img;
    }

    public static ImageView view(String resourcePath, double fitWidth) {
        Image img = load(resourcePath);
        ImageView view = img == null ? new ImageView() : new ImageView(img);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setFitWidth(fitWidth);
        return view;
    }

    public static ImageView viewByHeight(String resourcePath, double fitHeight) {
        Image img = load(resourcePath);
        ImageView view = img == null ? new ImageView() : new ImageView(img);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setFitHeight(fitHeight);
        return view;
    }

    /** Fills the box, cropping the image edges; suits scenery photos. */
    public static StackPane coverFrame(String resourcePath, double width, double height, double radius) {
        Image img = load(resourcePath);
        if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) {
            return null;
        }
        return clipped(new StackPane(coverView(img, width, height)), width, height, radius);
    }

    /**
     * Shows the whole image inside the box so a product is never cut off;
     * a blurred copy of the same image fills the leftover space.
     */
    public static StackPane fitFrame(String resourcePath, double width, double height, double radius) {
        Image img = load(resourcePath);
        if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) {
            return null;
        }
        ImageView backdrop = coverView(img, width, height);
        backdrop.setEffect(new GaussianBlur(24));
        ImageView whole = new ImageView(img);
        whole.setSmooth(true);
        whole.setPreserveRatio(true);
        whole.setFitWidth(width);
        whole.setFitHeight(height);
        return clipped(new StackPane(backdrop, whole), width, height, radius);
    }

    private static ImageView coverView(Image img, double width, double height) {
        ImageView view = new ImageView(img);
        view.setSmooth(true);
        view.setPreserveRatio(true);
        if (img.getWidth() / img.getHeight() > width / height) {
            view.setFitHeight(height);
        } else {
            view.setFitWidth(width);
        }
        return view;
    }

    private static StackPane clipped(StackPane frame, double width, double height, double radius) {
        frame.setMinSize(width, height);
        frame.setPrefSize(width, height);
        frame.setMaxSize(width, height);
        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        frame.setClip(clip);
        return frame;
    }
}
