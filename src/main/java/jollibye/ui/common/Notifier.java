package jollibye.ui.common;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.Optional;

/**
 * Shared notification surface (REQ-052, D-04):
 * - Success banners appear at top-center for 4 seconds.
 * - Error dialogs and banners stay open until closed.
 * - Confirmation dialogs always offer explicit Yes and Cancel buttons.
 */
public final class Notifier {
    private static final int SUCCESS_SECONDS = 4;

    private final StackPane overlayHost;
    private final String stylesheetUrl;
    private Window owner;
    private HBox activeBanner;
    private PauseTransition activeHide;
    private boolean activeIsSuccess;

    public Notifier(StackPane overlayHost, String stylesheetUrl) {
        this.overlayHost = overlayHost;
        this.stylesheetUrl = stylesheetUrl;
    }

    public void setOwner(Window owner) {
        this.owner = owner;
    }

    public void showSuccess(String message) {
        clearBanner();
        HBox banner = buildBanner(message, "banner-success", false);
        activeBanner = banner;
        activeIsSuccess = true;
        overlayHost.getChildren().add(banner);
        activeHide = new PauseTransition(Duration.seconds(SUCCESS_SECONDS));
        activeHide.setOnFinished(e -> clearBanner());
        activeHide.play();
    }

    public void showErrorBanner(String message) {
        clearBanner();
        HBox banner = buildBanner(message, "banner-error", true);
        activeBanner = banner;
        activeIsSuccess = false;
        overlayHost.getChildren().add(banner);
    }

    public void clearSuccessBanner() {
        if (activeIsSuccess) {
            clearBanner();
        }
    }

    public void clearBanner() {
        if (activeHide != null) {
            activeHide.stop();
            activeHide = null;
        }
        if (activeBanner != null) {
            overlayHost.getChildren().remove(activeBanner);
            activeBanner = null;
        }
        activeIsSuccess = false;
    }

    public void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        configureAlert(alert, title, message);
        alert.showAndWait();
    }

    public void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        configureAlert(alert, title, message);
        alert.showAndWait();
    }

    public boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        ButtonType yesBtn = new ButtonType("Yes", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(yesBtn, cancelBtn);
        configureAlert(alert, title, message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yesBtn;
    }

    private HBox buildBanner(String message, String styleClass, boolean closeButton) {
        Label text = new Label(message);
        text.setWrapText(true);
        text.setMaxWidth(900);
        HBox.setHgrow(text, Priority.ALWAYS);

        HBox banner = new HBox(16, text);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.getStyleClass().addAll("banner", styleClass);
        banner.setMaxWidth(980);
        banner.setMaxHeight(HBox.USE_PREF_SIZE);

        if (closeButton) {
            Button close = new Button("Close");
            close.getStyleClass().add("btn-secondary");
            close.setStyle("-fx-min-height: 36px; -fx-font-size: 15px; -fx-padding: 0 16px;");
            close.setOnAction(e -> clearBanner());
            banner.getChildren().add(close);
        }

        StackPane.setAlignment(banner, Pos.CENTER);
        StackPane.setMargin(banner, new Insets(8, 24, 8, 24));
        return banner;
    }

    private void configureAlert(Alert alert, String title, String message) {
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        if (alert.getAlertType() == Alert.AlertType.ERROR) {
            alert.setGraphic(null);
        }
        DialogPane pane = alert.getDialogPane();
        if (stylesheetUrl != null) {
            pane.getStylesheets().add(stylesheetUrl);
        }
        pane.setMinWidth(480);
        pane.setPrefWidth(520);
        // Let the dialog grow to fit long messages instead of cutting them off.
        pane.setMinHeight(Region.USE_PREF_SIZE);
    }
}
