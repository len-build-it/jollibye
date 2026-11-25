package jollibye.ui.common;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import jollibye.domain.BookingStatus;
import jollibye.domain.PlotStatus;

/**
 * Shared styled JavaFX controls so screens stay small and visually consistent with jollibye.css.
 */
public final class UiControls {
    public static final PseudoClass ERROR_PSEUDO = PseudoClass.getPseudoClass("error");

    private UiControls() {
    }

    public static Button primaryButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-primary");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    public static Button accentButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-accent");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    public static Button secondaryButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-secondary");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    public static Button ghostButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-ghost");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    public static Button dangerButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-danger");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    public static Label badge(String text, String styleClass) {
        Label lbl = new Label(text);
        lbl.getStyleClass().addAll("badge", styleClass);
        lbl.setMinWidth(Region.USE_PREF_SIZE);
        return lbl;
    }

    public static Label wrapLabel(String text, String... styleClasses) {
        Label lbl = new Label(text);
        if (styleClasses != null && styleClasses.length > 0) {
            lbl.getStyleClass().addAll(styleClasses);
        }
        lbl.setWrapText(true);
        lbl.setMinHeight(Region.USE_PREF_SIZE);
        return lbl;
    }

    public static ScrollPane cleanScroll(Node content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("clean-scroll");
        return scroll;
    }

    public static Label plotStatusBadge(PlotStatus status) {
        return switch (status) {
            case AVAILABLE -> badge("Available", "badge-available");
            case RESERVED -> badge("Reserved", "badge-reserved");
            case OCCUPIED -> badge("Occupied", "badge-occupied");
        };
    }

    public static Label bookingStatusBadge(BookingStatus status) {
        return switch (status) {
            case PENDING -> badge("Pending", "badge-pending");
            case APPROVED -> badge("Approved", "badge-approved");
            case OCCUPIED -> badge("Occupied", "badge-occupied");
            case CANCELLED -> badge("Cancelled", "badge-cancelled");
        };
    }

    public static VBox fieldGroup(String labelText, Control field, Label errorLabel, String helpText) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        VBox box = new VBox(5, label, field);
        if (helpText != null && !helpText.isBlank()) {
            Label help = wrapLabel(helpText, "help");
            box.getChildren().add(help);
        }
        errorLabel.getStyleClass().add("field-error");
        errorLabel.setWrapText(true);
        errorLabel.setMinHeight(Region.USE_PREF_SIZE);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        box.getChildren().add(errorLabel);
        return box;
    }

    public static void setFieldError(Control field, Label errorLabel, String message) {
        boolean hasError = message != null && !message.isBlank();
        field.pseudoClassStateChanged(ERROR_PSEUDO, hasError);
        errorLabel.setText(hasError ? message : "");
        errorLabel.setVisible(hasError);
        errorLabel.setManaged(hasError);
    }

    public static HBox kioskTopBar(String titleText, Runnable onBack, Runnable onHome, Runnable onSecretClick) {
        ImageView logo = Images.viewByHeight(Images.LOGO, 46);
        logo.setOnMouseClicked(e -> {
            if (onSecretClick != null) {
                onSecretClick.run();
            }
        });

        Label title = new Label(titleText);
        title.getStyleClass().add("h2");
        title.setMinWidth(0);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(16, logo, title, spacer);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("kiosk-bar");

        if (onBack != null) {
            Button backBtn = secondaryButton("Back", onBack);
            backBtn.getStyleClass().add("btn-compact");
            backBtn.setMinWidth(Region.USE_PREF_SIZE);
            bar.getChildren().add(backBtn);
        }
        if (onHome != null) {
            Button homeBtn = accentButton("Home", onHome);
            homeBtn.getStyleClass().add("btn-compact");
            homeBtn.setMinWidth(Region.USE_PREF_SIZE);
            bar.getChildren().add(homeBtn);
        }
        return bar;
    }

    public static HBox stepperBar(int activeStep, String... labels) {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("stepper-bar");
        for (int i = 0; i < labels.length; i++) {
            int stepNo = i + 1;
            String prefix = stepNo < activeStep ? "OK  " : (stepNo + ". ");
            Label pill = new Label(prefix + labels[i]);
            pill.getStyleClass().add("step-pill");
            pill.setMinWidth(Region.USE_PREF_SIZE);
            if (stepNo == activeStep) {
                pill.getStyleClass().add("step-pill-active");
            } else if (stepNo < activeStep) {
                pill.getStyleClass().add("step-pill-done");
            }
            bar.getChildren().add(pill);
            if (i < labels.length - 1) {
                Label arrow = new Label(">");
                arrow.getStyleClass().add("caption");
                bar.getChildren().add(arrow);
            }
        }
        return bar;
    }

    public static VBox emptyState(String title, String subtitle) {
        ImageView mascot = Images.view(Images.BYEBEE_SORRY, 128);
        Label heading = new Label(title);
        heading.getStyleClass().add("h3");
        Label sub = wrapLabel(subtitle, "body", "muted");
        sub.setAlignment(Pos.CENTER);
        VBox box = new VBox(10, mascot, heading, sub);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-padding: 28px;");
        return box;
    }

    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    public static VBox card(Node... children) {
        VBox box = new VBox(14, children);
        box.getStyleClass().add("card");
        return box;
    }

    public static VBox staffCard(Node... children) {
        VBox box = new VBox(12, children);
        box.getStyleClass().add("card-s");
        return box;
    }
}
