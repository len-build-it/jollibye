package jollibye;

import javafx.application.Application;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import jollibye.activity.ActivityService;
import jollibye.analytics.AnalyticsService;
import jollibye.auth.AuthService;
import jollibye.booking.ApprovalService;
import jollibye.booking.BookingService;
import jollibye.persistence.TextFileDataStore;
import jollibye.records.RecordsService;
import jollibye.store.CemeteryState;
import jollibye.store.LoadReport;
import jollibye.ui.common.IdleTimer;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.Notifier;
import jollibye.ui.common.Services;
import jollibye.ui.common.UiControls;
import jollibye.ui.kiosk.AboutScreen;
import jollibye.ui.kiosk.AttractScreen;
import jollibye.ui.kiosk.HomeScreen;
import jollibye.ui.staff.StaffLoginScreen;
import jollibye.ui.staff.StaffSection;
import jollibye.ui.staff.StaffShell;
import jollibye.waitlist.WaitlistService;

import java.nio.file.Path;
import java.time.Clock;

/**
 * Composition root: loads text-file persistence, wires all services, configures the full-screen
 * kiosk stage, idle timeout (D-02), and secret staff shortcut (D-03).
 */
public class App extends Application {
    @Override
    public void start(Stage stage) {
        Clock clock = Clock.systemDefaultZone();
        TextFileDataStore store = new TextFileDataStore(Path.of("data"));
        CemeteryState state = new CemeteryState();
        LoadReport loadReport = store.load(state);

        Services services = new Services(
                state,
                new BookingService(state, store, clock),
                new ApprovalService(state, store, clock),
                new RecordsService(state, store, clock),
                new WaitlistService(state, store, clock),
                new ActivityService(state, store, clock),
                new AnalyticsService(state, store, clock),
                new AuthService(state, store, clock),
                loadReport,
                () -> store.save(state)
        );

        StackPane contentHost = new StackPane();
        StackPane sceneRoot = new StackPane(contentHost);

        var cssUrl = getClass().getResource("/jollibye/jollibye.css");
        String cssHref = cssUrl == null ? null : cssUrl.toExternalForm();

        Notifier notifier = new Notifier(sceneRoot, cssHref);
        Navigator navigator = new Navigator(contentHost, services, notifier);

        navigator.registerRoutes(
                () -> AttractScreen.build(navigator),
                () -> HomeScreen.build(navigator),
                () -> AboutScreen.build(navigator),
                () -> StaffLoginScreen.build(navigator),
                key -> {
                    StaffSection section = StaffSection.valueOf(key);
                    StaffShell shell = new StaffShell(navigator, StaffShell::placeholderSection);
                    navigator.showRoot(() -> shell.view(section));
                },
                () -> kioskPlaceholder(navigator, "Plot Menu Board"),
                () -> kioskPlaceholder(navigator, "Family Meal Deal"),
                () -> kioskPlaceholder(navigator, "Join Waitlist")
        );

        Scene scene = new Scene(sceneRoot, 1280, 720);
        if (cssHref != null) {
            scene.getStylesheets().add(cssHref);
        }

        // D-03: Ctrl+Shift+A opens Staff Login
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.isControlDown() && event.isShiftDown() && event.getCode() == KeyCode.A) {
                event.consume();
                navigator.openStaffLogin();
            }
        });

        // D-02: 60-second idle timeout ends staff session and returns to Attract
        new IdleTimer(scene, navigator::goAttract);

        stage.setTitle("Jollibye Kiosk");
        stage.setScene(scene);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(true);
        // REQ-050: consume window close requests so exits go through confirmed Staff Exit
        stage.setOnCloseRequest(Event::consume);
        notifier.setOwner(stage);

        navigator.goAttract();
        stage.show();
    }

    private static Node kioskPlaceholderNode(String title) {
        Label h = new Label(title);
        h.getStyleClass().add("h2");
        VBox box = new VBox(16, h, new Label("Coming in Phase 7."));
        box.setPadding(new Insets(48));
        return box;
    }

    private static BorderPane kioskPlaceholder(Navigator nav, String title) {
        BorderPane pane = new BorderPane();
        pane.getStyleClass().add("kiosk");
        pane.setTop(UiControls.kioskTopBar(title, nav::back, nav::goHome, nav::recordLogoClick));
        pane.setCenter(kioskPlaceholderNode(title));
        return pane;
    }
}
