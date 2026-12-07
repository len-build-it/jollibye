package jollibye.ui.common;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Shared styled JavaFX controls so screens stay small and visually consistent with jollibye.css.
 */
public final class UiControls {
    public static final PseudoClass ERROR_PSEUDO = PseudoClass.getPseudoClass("error");
    private static final String ARROW_RIGHT_SVG = "M5 12 H19 M13 6 L19 12 L13 18";
    private static final String ARROW_LEFT_SVG = "M19 12 H5 M11 6 L5 12 L11 18";
    private static final String CHECK_SVG = "M5 12.5 L9.5 17 L19 7.5";

    private UiControls() {
    }

    public static Button primaryButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-primary");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    public static Button primaryArrowButton(String text, Runnable action) {
        Button btn = primaryButton(text, action);
        applyForwardArrow(btn, "#FFFFFF");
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

    public static Button secondaryBackButton(String text, Runnable action) {
        Button btn = secondaryButton(text, action);
        btn.setGraphic(backArrow("#2B1A12"));
        btn.setContentDisplay(ContentDisplay.LEFT);
        btn.setGraphicTextGap(10);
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

    public static void applyForwardArrow(Button btn, String strokeHex) {
        btn.setGraphic(forwardArrow(strokeHex));
        btn.setContentDisplay(ContentDisplay.RIGHT);
        btn.setGraphicTextGap(8);
    }

    public static Node forwardArrow(String strokeHex) {
        return svgIcon(ARROW_RIGHT_SVG, strokeHex, 2.6, 20);
    }

    public static Node backArrow(String strokeHex) {
        return svgIcon(ARROW_LEFT_SVG, strokeHex, 2.6, 20);
    }

    public static Node checkIcon(String strokeHex, double size) {
        return svgIcon(CHECK_SVG, strokeHex, 3.2, size);
    }

    private static Node svgIcon(String pathData, String strokeHex, double strokeWidth, double boxSize) {
        SVGPath path = new SVGPath();
        path.setContent(pathData);
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web(strokeHex));
        path.setStrokeWidth(strokeWidth);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        double scale = boxSize / 24.0;
        path.setScaleX(scale);
        path.setScaleY(scale);
        StackPane wrap = new StackPane(path);
        wrap.setMinSize(boxSize, boxSize);
        wrap.setPrefSize(boxSize, boxSize);
        wrap.setMaxSize(boxSize, boxSize);
        return wrap;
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

    public static void applyPhoneFormatter(TextField field) {
        field.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("[0-9 ]*") ? change : null));
    }

    public static void setFieldError(Control field, Label errorLabel, String message) {
        boolean hasError = message != null && !message.isBlank();
        field.pseudoClassStateChanged(ERROR_PSEUDO, hasError);
        errorLabel.setText(hasError ? message : "");
        errorLabel.setVisible(hasError);
        errorLabel.setManaged(hasError);
    }

    public static HBox kioskTopBar(String titleText, Runnable onBack, Runnable onHome, Runnable onSecretClick) {
        ImageView logo = Images.viewByHeight(Images.LOGO, 64);
        logo.setOnMouseClicked(e -> {
            if (onSecretClick != null) {
                onSecretClick.run();
            }
        });

        Label title = new Label(titleText);
        title.getStyleClass().add("kiosk-title");
        title.setMinWidth(0);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(20, logo, title, spacer);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("kiosk-bar");

        if (onBack != null) {
            Button backBtn = secondaryButton("Back", onBack);
            backBtn.setMinWidth(Region.USE_PREF_SIZE);
            bar.getChildren().add(backBtn);
        }
        if (onHome != null) {
            Button homeBtn = accentButton("Home", onHome);
            homeBtn.setMinWidth(Region.USE_PREF_SIZE);
            bar.getChildren().add(homeBtn);
        }
        return bar;
    }

    public static HBox stepperBar(int activeStep, String... labels) {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("stepper-bar");
        for (int i = 0; i < labels.length; i++) {
            int stepNo = i + 1;
            boolean done = stepNo < activeStep;
            boolean now = stepNo == activeStep;

            StackPane dot = new StackPane();
            dot.getStyleClass().add("step-dot");
            if (done) {
                dot.getStyleClass().add("step-dot-done");
                dot.getChildren().add(checkIcon("#FFFFFF", 18));
            } else {
                Label num = new Label(String.valueOf(stepNo));
                num.getStyleClass().add("step-dot-text");
                dot.getChildren().add(num);
                if (now) {
                    dot.getStyleClass().add("step-dot-active");
                }
            }

            Label name = new Label(labels[i]);
            name.getStyleClass().add("step-label");
            name.setMinWidth(Region.USE_PREF_SIZE);
            if (done) {
                name.getStyleClass().add("step-label-done");
            } else if (now) {
                name.getStyleClass().add("step-label-active");
            }

            HBox stepNode = new HBox(10, dot, name);
            stepNode.setAlignment(Pos.CENTER_LEFT);
            bar.getChildren().add(stepNode);

            if (i < labels.length - 1) {
                Region line = new Region();
                line.getStyleClass().add("step-line");
                if (done) {
                    line.getStyleClass().add("step-line-done");
                }
                line.setMinWidth(24);
                line.setPrefWidth(40);
                line.setMaxWidth(40);
                bar.getChildren().add(line);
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
