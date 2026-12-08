package jollibye.checks;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import jollibye.activity.ActivityService;
import jollibye.analytics.AnalyticsService;
import jollibye.auth.AuthService;
import jollibye.booking.ApprovalService;
import jollibye.booking.BookingService;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.Catalog;
import jollibye.domain.Headstone;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.records.RecordsService;
import jollibye.store.CemeteryState;
import jollibye.store.LoadReport;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.Notifier;
import jollibye.ui.common.Services;
import jollibye.ui.kiosk.AboutScreen;
import jollibye.ui.kiosk.AttractScreen;
import jollibye.ui.kiosk.CustomizeOrderScreen;
import jollibye.ui.kiosk.FamilyDealScreen;
import jollibye.ui.kiosk.HomeScreen;
import jollibye.ui.kiosk.OrderConfirmScreen;
import jollibye.ui.kiosk.OrderDraft;
import jollibye.ui.kiosk.PlotMapScreen;
import jollibye.ui.kiosk.PlotMenuScreen;
import jollibye.ui.kiosk.ReceiptScreen;
import jollibye.ui.kiosk.WaitlistScreen;
import jollibye.ui.staff.StaffBookingForm;
import jollibye.ui.staff.StaffLoginScreen;
import jollibye.ui.staff.StaffSection;
import jollibye.ui.staff.StaffShell;
import jollibye.waitlist.WaitlistService;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Live JavaFX responsive layout verifier covering all Kiosk (S01-S11) and Staff (S12-S21) screens
 * across 1280x720, 1366x768, 1536x864, and 1920x1080 viewports. Captures 1280x720 preview PNGs into out/responsive-preview/.
 */
public final class ResponsiveLayoutTest {
    private static final int[][] VIEWPORTS = { {1280, 720}, {1366, 768}, {1536, 864}, {1920, 1080} };
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T05:30:00Z"), ZoneOffset.ofHours(8));

    private ResponsiveLayoutTest() {
    }

    public static void main(String[] args) throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        if (!started.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("JavaFX platform did not start in time.");
        }

        AtomicReference<Throwable> failure = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                runSuite();
            } catch (Throwable t) {
                failure.set(t);
            } finally {
                done.countDown();
            }
        });

        if (!done.await(60, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Responsive layout test timed out.");
        }
        Platform.exit();

        if (failure.get() != null) {
            failure.get().printStackTrace(System.err);
            System.exit(1);
        }
        System.out.println("[PASS] ResponsiveLayoutTest: all Kiosk and Staff screens verified at 1280x720, 1366x768, 1536x864, and 1920x1080.");
    }

    private static void runSuite() throws IOException {
        InMemoryDataStore store = new InMemoryDataStore();
        CemeteryState state = new CemeteryState();
        store.load(state);
        Services services = new Services(
                state,
                new BookingService(state, store, FIXED_CLOCK),
                new ApprovalService(state, store, FIXED_CLOCK),
                new RecordsService(state, store, FIXED_CLOCK),
                new WaitlistService(state, store, FIXED_CLOCK),
                new ActivityService(state, store),
                new AnalyticsService(state),
                new AuthService(FIXED_CLOCK),
                new LoadReport(),
                () -> { },
                () -> { }
        );

        String cssUrl = ResponsiveLayoutTest.class.getResource("/jollibye/jollibye.css").toExternalForm();
        StackPane host = new StackPane();
        Notifier notifier = new Notifier(host, cssUrl);
        Navigator nav = new Navigator(host, services, notifier);

        Section grdn = state.findSection("GRDN");
        Plot plot = state.findPlot("GRDN-R4-06");
        List<AddOn> allAddOns = Catalog.addOns();
        OrderDraft draft = new OrderDraft(grdn, List.of(plot), "Ana Dela Cruz", "09171234567",
                List.of("To be determined"), Headstone.MARBLE, "Forever loved", allAddOns,
                false, Catalog.calculateBookingTotal(grdn.basePrice(), Headstone.MARBLE, allAddOns, false));
        Booking sampleBooking = state.bookings().get(0);

        Map<String, Supplier<Parent>> screens = new LinkedHashMap<>();
        screens.put("S01-Attract", () -> AttractScreen.build(nav));
        screens.put("S02-Home", () -> HomeScreen.build(nav));
        screens.put("S03-PlotMenu", () -> PlotMenuScreen.build(nav));
        screens.put("S04-PlotMap", () -> PlotMapScreen.build(nav, grdn));
        screens.put("S04-PlotMap-Selected", () -> PlotMapScreen.build(nav, grdn, "GRDN-R4-06"));
        screens.put("S05-Customize", () -> CustomizeOrderScreen.build(nav, grdn, plot));
        screens.put("S07-FamilyDeal", () -> FamilyDealScreen.build(nav));
        screens.put("S08-Confirm", () -> OrderConfirmScreen.build(nav, draft));
        screens.put("S09-Receipt", () -> ReceiptScreen.forBooking(nav, sampleBooking));
        screens.put("S10-Waitlist", () -> WaitlistScreen.build(nav, "SUNR"));
        screens.put("S11-About", () -> AboutScreen.build(nav));
        screens.put("S12-StaffLogin", () -> StaffLoginScreen.build(nav));

        services.auth().login("admin", "byebee2026");
        for (StaffSection sec : StaffSection.values()) {
            screens.put("Staff-" + sec.name(), () -> new StaffShell(nav).view(sec));
        }
        screens.put("S17-StaffForm", () -> {
            StaffShell shell = new StaffShell(nav);
            Parent p = shell.view(StaffSection.BOOKINGS);
            shell.showSubView(StaffBookingForm.forNew(nav, () -> { }));
            return p;
        });

        Path previewDir = Path.of("out", "responsive-preview");
        Files.createDirectories(previewDir);

        List<String> issues = new ArrayList<>();
        for (int[] vp : VIEWPORTS) {
            int w = vp[0];
            int h = vp[1];
            for (Map.Entry<String, Supplier<Parent>> entry : screens.entrySet()) {
                Parent root = entry.getValue().get();
                Scene scene = new Scene(root, w, h);
                scene.getStylesheets().add(cssUrl);
                root.applyCss();
                root.layout();
                root.applyCss();
                root.layout();

                checkLayout(entry.getKey(), w, h, root, issues);
                if (w == 1280 && h == 720) {
                    saveSnapshot(scene, previewDir.resolve(entry.getKey() + ".png"));
                } else if (isRedesignedScreen(entry.getKey())) {
                    saveSnapshot(scene, previewDir.resolve(entry.getKey() + "-" + w + "x" + h + ".png"));
                }
            }
        }

        if (!issues.isEmpty()) {
            throw new AssertionError("Responsive layout issues found:\n  " + String.join("\n  ", issues));
        }
    }

    private static void checkLayout(String screen, int w, int h, Parent root, List<String> issues) {
        List<Node> all = new ArrayList<>();
        collect(root, all);
        boolean confirmFound = false;
        boolean staffLoginFound = false;
        for (Node n : all) {
            if (!n.isVisible() || !n.isManaged()) {
                continue;
            }
            if (n instanceof ButtonBase btn) {
                Bounds b = btn.localToScene(btn.getBoundsInLocal());
                if (b.getWidth() <= 0 || b.getHeight() <= 0) {
                    continue;
                }
                if (screen.startsWith("S08-") && btn.getText() != null && btn.getText().contains("Confirm")) {
                    confirmFound = true;
                    if (b.getMinX() < 0 || b.getMaxX() > w || b.getMinY() < 0 || b.getMaxY() > h) {
                        issues.add(screen + " @" + w + "x" + h + ": Confirm button outside viewport ["
                                + Math.round(b.getMinY()) + ".." + Math.round(b.getMaxY()) + "] vs height " + h);
                    }
                }
                if ((screen.startsWith("S01-") || screen.startsWith("S02-")) && "Staff Login".equals(btn.getText())) {
                    staffLoginFound = true;
                    if (b.getMinX() < 0 || b.getMaxX() > w || b.getMinY() < 0 || b.getMaxY() > h) {
                        issues.add(screen + " @" + w + "x" + h + ": Staff Login button outside the scene ["
                                + Math.round(b.getMinX()) + "," + Math.round(b.getMinY()) + ".."
                                + Math.round(b.getMaxX()) + "," + Math.round(b.getMaxY()) + "]");
                    }
                }
                if (screen.startsWith("S") && !screen.startsWith("S12") && !screen.startsWith("S17")
                        && btn.getStyleClass().contains("btn-primary")
                        && btn.getText() != null && !btn.getText().isBlank()
                        && btn.prefWidth(-1) > b.getWidth() + 2) {
                    issues.add(screen + " @" + w + "x" + h + ": Primary button '" + btn.getText()
                            + "' clipped/ellipsized (pref " + Math.round(btn.prefWidth(-1))
                            + " vs actual " + Math.round(b.getWidth()) + ")");
                }
                if (b.getMinX() < -2 || b.getMaxX() > w + 2) {
                    issues.add(screen + " @" + w + "x" + h + ": Button '" + btn.getText()
                            + "' overflows X [" + Math.round(b.getMinX()) + ".." + Math.round(b.getMaxX()) + "] vs width " + w);
                }
                if (!insideScrollPane(btn) && (b.getMinY() < -2 || b.getMaxY() > h + 2)) {
                    issues.add(screen + " @" + w + "x" + h + ": Non-scrolled Button '" + btn.getText()
                            + "' clips Y [" + Math.round(b.getMinY()) + ".." + Math.round(b.getMaxY()) + "] vs height " + h);
                }
            }
            if (n instanceof Label lbl && lbl.getText() != null && !lbl.getText().isBlank()) {
                if (lbl.getStyleClass().contains("field-label") || lbl.getStyleClass().contains("h2")
                        || lbl.getStyleClass().contains("h3")) {
                    Paint fill = lbl.getTextFill();
                    if (fill instanceof Color c && c.getRed() > 0.96 && c.getGreen() > 0.96 && c.getBlue() > 0.96) {
                        issues.add(screen + " @" + w + "x" + h + ": Light-surface label '" + lbl.getText() + "' rendered WHITE!");
                    }
                }
            }
        }
        if (screen.startsWith("S08-") && !confirmFound) {
            issues.add(screen + " @" + w + "x" + h + ": Confirm button not found");
        }
        if ((screen.startsWith("S01-") || screen.startsWith("S02-")) && !staffLoginFound) {
            issues.add(screen + " @" + w + "x" + h + ": Staff Login button not found");
        }
    }

    private static boolean insideScrollPane(Node node) {
        Node cur = node.getParent();
        while (cur != null) {
            if (cur instanceof ScrollPane) {
                return true;
            }
            cur = cur.getParent();
        }
        return false;
    }

    private static void collect(Node node, List<Node> out) {
        out.add(node);
        if (node instanceof Parent p) {
            for (Node child : p.getChildrenUnmodifiable()) {
                collect(child, out);
            }
        }
    }

    private static boolean isRedesignedScreen(String key) {
        return key.startsWith("S02-") || key.startsWith("S03-") || key.startsWith("S04-")
                || key.startsWith("S05-") || key.startsWith("S07-") || key.startsWith("S08-");
    }

    private static void saveSnapshot(Scene scene, Path target) throws IOException {
        WritableImage fxImg = scene.snapshot(null);
        int width = (int) fxImg.getWidth();
        int height = (int) fxImg.getHeight();
        BufferedImage buf = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = fxImg.getPixelReader();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buf.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        ImageIO.write(buf, "png", target.toFile());
    }
}
