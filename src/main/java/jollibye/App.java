package jollibye;

import javafx.application.Application;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import jollibye.activity.ActivityService;
import jollibye.analytics.AnalyticsService;
import jollibye.auth.AuthService;
import jollibye.booking.ApprovalService;
import jollibye.booking.BookingService;
import jollibye.persistence.AppHome;
import jollibye.store.PersistenceException;
import jollibye.persistence.SqlExporter;
import jollibye.persistence.TextFileDataStore;
import jollibye.records.RecordsService;
import jollibye.store.CemeteryState;
import jollibye.store.LoadReport;
import jollibye.ui.common.IdleTimer;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.Notifier;
import jollibye.ui.common.Services;
import jollibye.ui.kiosk.AboutScreen;
import jollibye.ui.kiosk.AttractScreen;
import jollibye.ui.kiosk.FamilyDealScreen;
import jollibye.ui.kiosk.HomeScreen;
import jollibye.ui.kiosk.PlotMenuScreen;
import jollibye.ui.kiosk.WaitlistScreen;
import jollibye.ui.staff.StaffLoginScreen;
import jollibye.ui.staff.StaffSection;
import jollibye.ui.staff.StaffShell;
import jollibye.waitlist.WaitlistService;

import java.nio.file.Files;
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
        Path home = AppHome.resolve(App.class);
        Path dataDir = home.resolve("data");
        boolean firstRun = !Files.isDirectory(dataDir);
        TextFileDataStore store = new TextFileDataStore(dataDir);
        SqlExporter sqlExporter = new SqlExporter(home.resolve("backend").resolve("jollibye_data.sql"));
        CemeteryState state = new CemeteryState();
        LoadReport loadReport = store.load(state);
        if (firstRun) {
            try {
                store.save(state); // seed the data folder so it exists before the first exit
            } catch (PersistenceException ex) {
                System.err.println("[App] Could not create the data folder: " + ex.getMessage());
            }
        }
        sqlExporter.export(state);

        Services services = new Services(
                state,
                new BookingService(state, store, clock),
                new ApprovalService(state, store, clock),
                new RecordsService(state, store, clock),
                new WaitlistService(state, store, clock),
                new ActivityService(state, store),
                new AnalyticsService(state),
                new AuthService(clock),
                loadReport,
                () -> sqlExporter.export(state),
                () -> { store.save(state); sqlExporter.export(state); }
        );

        StackPane bannerHost = new StackPane();
        StackPane contentHost = new StackPane();
        VBox.setVgrow(contentHost, Priority.ALWAYS);
        VBox sceneRoot = new VBox(bannerHost, contentHost);

        var cssUrl = getClass().getResource("/jollibye/jollibye.css");
        String cssHref = cssUrl == null ? null : cssUrl.toExternalForm();

        Notifier notifier = new Notifier(bannerHost, cssHref);
        Navigator navigator = new Navigator(contentHost, services, notifier);

        navigator.registerRoutes(
                () -> AttractScreen.build(navigator),
                () -> HomeScreen.build(navigator),
                () -> AboutScreen.build(navigator),
                () -> StaffLoginScreen.build(navigator),
                key -> {
                    StaffSection section = StaffSection.valueOf(key);
                    StaffShell shell = new StaffShell(navigator);
                    navigator.showRoot(() -> shell.view(section));
                },
                () -> PlotMenuScreen.build(navigator),
                () -> FamilyDealScreen.build(navigator),
                () -> WaitlistScreen.build(navigator, null)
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
        stage.setOnCloseRequest(Event::consume);
        notifier.setOwner(stage);

        navigator.goAttract();
        stage.show();
    }
}
