package jollibye.ui.staff;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * S14: Staff back-office shell with left navigation menu, Logout, and confirmed Exit System (REQ-055).
 */
public final class StaffShell {
    private final Navigator nav;
    private final Function<StaffSection, Node> contentBuilder;
    private final BorderPane root = new BorderPane();
    private final Map<StaffSection, Button> navButtons = new EnumMap<>(StaffSection.class);

    public StaffShell(Navigator nav, Function<StaffSection, Node> contentBuilder) {
        this.nav = nav;
        this.contentBuilder = contentBuilder;
        root.getStyleClass().add("staff");
        root.setLeft(buildSideMenu());
    }

    public Parent view(StaffSection section) {
        nav.services().auth().requireSession();
        select(section);
        return root;
    }

    public void select(StaffSection section) {
        for (Map.Entry<StaffSection, Button> entry : navButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("active");
            if (entry.getKey() == section) {
                entry.getValue().getStyleClass().add("active");
            }
        }
        refreshPendingBadge();
        Node content = contentBuilder.apply(section);
        root.setCenter(content);
    }

    public void refreshPendingBadge() {
        Button pendingBtn = navButtons.get(StaffSection.PENDING);
        if (pendingBtn != null) {
            int count = nav.services().state().pendingQueue().size();
            pendingBtn.setText(count > 0 ? "Pending Approvals (" + count + ")" : "Pending Approvals");
        }
    }

    private VBox buildSideMenu() {
        ImageView logo = Images.view(Images.LOGO, 200);
        String user = nav.services().auth().isLoggedIn()
                ? nav.services().auth().currentSession().username()
                : "staff";
        Label staffBadge = new Label("Signed in as: " + user);
        staffBadge.setStyle("-fx-text-fill: #F6EADB; -fx-font-size: 13px; -fx-padding: 0 0 12 4;");

        VBox menu = new VBox(8, logo, staffBadge);
        menu.getStyleClass().add("side-menu");
        menu.setAlignment(Pos.TOP_LEFT);

        for (StaffSection section : StaffSection.values()) {
            Button btn = new Button(section.label());
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> select(section));
            navButtons.put(section, btn);
            menu.getChildren().add(btn);
        }

        menu.getChildren().add(UiControls.spacer());

        Button logoutBtn = new Button("Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> handleLogout());

        Button exitBtn = new Button("Exit System");
        exitBtn.setMaxWidth(Double.MAX_VALUE);
        exitBtn.setStyle("-fx-background-color: -jb-red; -fx-text-fill: white;");
        exitBtn.setOnAction(e -> handleExit());

        menu.getChildren().addAll(logoutBtn, exitBtn);
        return menu;
    }

    private void handleLogout() {
        if (nav.notifier().confirm(Copy.CONFIRM_LOGOUT_TITLE, Copy.CONFIRM_LOGOUT_BODY)) {
            nav.services().auth().logout();
            nav.notifier().showSuccess("Clocked out. Back to customer kiosk mode.");
            nav.goHome();
        }
    }

    private void handleExit() {
        if (nav.notifier().confirm(Copy.CONFIRM_EXIT_TITLE, Copy.CONFIRM_EXIT_BODY)) {
            try {
                nav.services().saveOnExit().run();
            } catch (PersistenceException ex) {
                nav.notifier().showError("Save Failed Before Exit", ex.getMessage());
                return;
            }
            Platform.exit();
        }
    }

    public static Node placeholderSection(StaffSection section) {
        Label heading = new Label(section.label());
        heading.getStyleClass().add("h2");
        Label note = new Label("Staff module ready for phase 8 screen implementation.");
        note.getStyleClass().addAll("body", "muted");
        VBox box = new VBox(16, heading, note);
        box.setPadding(new Insets(36));
        return box;
    }
}
