package jollibye.ui.common;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.HashMap;
import java.util.Map;

public final class Images {
    public static final String LOGO = "/jollibye/images/logo.png";
    public static final String BYEBEE_WAVE = "/jollibye/images/byebee-wave.png";
    public static final String BYEBEE_CELEBRATE = "/jollibye/images/byebee-celebrate.png";
    public static final String BYEBEE_SORRY = "/jollibye/images/byebee-sorry.png";

    private static final Map<String, Image> CACHE = new HashMap<>();

    private Images() {
    }

    public static Image load(String resourcePath) {
        return CACHE.computeIfAbsent(resourcePath, path -> {
            var url = Images.class.getResource(path);
            if (url == null) {
                return null;
            }
            return new Image(url.toExternalForm());
        });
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
}
