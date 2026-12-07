package jollibye.ui.staff;

import javafx.application.Platform;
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

/**
 * S14: Staff back-office shell with left navigation menu, Logout, and confirmed Exit System (REQ-055).
 */
public final class StaffShell {
    private final Navigator nav;
    private final BorderPane root = new BorderPane();
    private final Map<StaffSection, Button> navButtons = new EnumMap<>(StaffSection.class);

    public StaffShell(Navigator nav) {
        this.nav = nav;
        root.getStyleClass().add("staff");
        root.setLeft(buildSideMenu());
    }

    public Parent view(StaffSection section) {
        nav.services().auth().requireSession();
        select(section);
        return root;
    }

    public void select(StaffSection section) {
        nav.notifier().clearSuccessBanner();
        for (Map.Entry<StaffSection, Button> entry : navButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("active");
            if (entry.getKey() == section) {
                entry.getValue().getStyleClass().add("active");
            }
        }
        refreshPendingBadge();
        Node content = switch (section) {
            case DASHBOARD -> DashboardView.build(nav);
            case BOOKINGS -> BookingsView.build(nav, this, this::showSubView);
            case PLOTS -> PlotsView.build(nav);
            case PENDING -> PendingApprovalsView.build(nav, this);
            case WAITLISTS -> WaitlistsView.build(nav, this, this::showSubView);
            case ACTIVITY -> ActivityLogView.build(nav, this);
        };
        root.setCenter(content);
    }

    public void showSubView(Node node) {
        nav.notifier().clearSuccessBanner();
        refreshPendingBadge();
        root.setCenter(node);
    }

    public void refreshPendingBadge() {
        Button pendingBtn = navButtons.get(StaffSection.PENDING);
        if (pendingBtn != null) {
            int count = nav.services().state().pendingQueue().size();
            pendingBtn.setText(count > 0 ? "Pending Approvals (" + count + ")" : "Pending Approvals");
        }
    }

    private VBox buildSideMenu() {
        ImageView logo = Images.view(Images.LOGO, 120);
        String user = nav.services().auth().isLoggedIn()
                ? nav.services().auth().currentSession().username()
                : "staff";
        Label staffBadge = new Label("Signed in as: " + user);
        staffBadge.setStyle("-fx-text-fill: #F6EADB; -fx-font-size: 12px; -fx-padding: 0 0 8 4;");

        VBox menu = new VBox(6, logo, staffBadge);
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
            nav.goHome();
            nav.notifier().showSuccess("Clocked out. Back to customer kiosk mode.");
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
}
