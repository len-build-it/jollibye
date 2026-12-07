package jollibye.ui.staff;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jollibye.domain.ValidationException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

/**
 * S12: Staff Login screen reached from the Staff Login corner link or the D-03 secret trigger.
 */
public final class StaffLoginScreen {
    private StaffLoginScreen() {
    }

    public static Parent build(Navigator nav) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Staff Login", nav::back, nav::goHome, null));

        ImageView logo = Images.view(Images.LOGO, 150);
        Label heading = new Label("Back Counter Access");
        heading.getStyleClass().add("h2");
        Label sub = UiControls.wrapLabel("Authorized staff only. Enter your credentials to open the management console.", "small", "muted");

        TextField userField = new TextField();
        userField.setPromptText("Username");
        Label userErr = new Label();

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        Label passErr = new Label();

        Runnable attemptLogin = () -> {
            UiControls.setFieldError(userField, userErr, null);
            UiControls.setFieldError(passField, passErr, null);
            try {
                var session = nav.services().auth().login(userField.getText(), passField.getText());
                nav.openStaff(StaffSection.DASHBOARD.name());
                nav.notifier().showSuccess(Copy.loginWelcomeBanner(session.username()));
                if (nav.services().loadReport().hasWarnings()) {
                    nav.notifier().showError("Startup Load Report",
                            "Some data issues were detected at startup:\n\n" + nav.services().loadReport().summary());
                }
            } catch (ValidationException ex) {
                if ("username".equals(ex.field())) {
                    UiControls.setFieldError(userField, userErr, ex.getMessage());
                } else if ("password".equals(ex.field())) {
                    UiControls.setFieldError(passField, passErr, ex.getMessage());
                } else {
                    UiControls.setFieldError(userField, userErr, "Check username or password.");
                    UiControls.setFieldError(passField, passErr, ex.getMessage());
                    nav.notifier().showError("Login Failed", ex.getMessage());
                }
            }
        };

        passField.setOnAction(e -> attemptLogin.run());
        userField.setOnAction(e -> passField.requestFocus());

        Button loginBtn = UiControls.primaryButton("Log In", attemptLogin);
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Button backBtn = UiControls.secondaryButton("Back to Kiosk", nav::goHome);
        HBox buttons = new HBox(16, backBtn, loginBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = UiControls.card(
                logo,
                heading,
                sub,
                UiControls.fieldGroup("Username", userField, userErr, null),
                UiControls.fieldGroup("Password", passField, passErr, null),
                buttons
        );
        card.setMaxWidth(580);
        card.setAlignment(Pos.CENTER_LEFT);

        VBox center = new VBox(card);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(24, 36, 32, 36));
        root.setCenter(UiControls.cleanScroll(center));

        return root;
    }
}
