package jollibye.ui.common;

import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Swaps the active screen inside the single Scene root while preserving the notification overlay layer.
 * Guards all staff routes behind an authenticated StaffSession (REQ-054).
 */
public final class Navigator {
    private final StackPane contentHost;
    private final Services services;
    private final Notifier notifier;
    private final Deque<Parent> history = new ArrayDeque<>();
    private final SecretClickTracker secretClicks = new SecretClickTracker();

    private Supplier<Parent> attractFactory;
    private Supplier<Parent> homeFactory;
    private Supplier<Parent> aboutFactory;
    private Supplier<Parent> staffLoginFactory;
    private Consumer<String> staffRouteHandler;
    private Supplier<Parent> plotMenuFactory;
    private Supplier<Parent> familyDealFactory;
    private Supplier<Parent> waitlistFactory;

    private Parent currentNode;

    public Navigator(StackPane contentHost, Services services, Notifier notifier) {
        this.contentHost = contentHost;
        this.services = services;
        this.notifier = notifier;
    }

    public Services services() {
        return services;
    }

    public Notifier notifier() {
        return notifier;
    }

    public void registerRoutes(
            Supplier<Parent> attractFactory,
            Supplier<Parent> homeFactory,
            Supplier<Parent> aboutFactory,
            Supplier<Parent> staffLoginFactory,
            Consumer<String> staffRouteHandler,
            Supplier<Parent> plotMenuFactory,
            Supplier<Parent> familyDealFactory,
            Supplier<Parent> waitlistFactory
    ) {
        this.attractFactory = attractFactory;
        this.homeFactory = homeFactory;
        this.aboutFactory = aboutFactory;
        this.staffLoginFactory = staffLoginFactory;
        this.staffRouteHandler = staffRouteHandler;
        this.plotMenuFactory = plotMenuFactory;
        this.familyDealFactory = familyDealFactory;
        this.waitlistFactory = waitlistFactory;
    }

    public void showRoot(Supplier<Parent> factory) {
        notifier.clearBanner();
        history.clear();
        currentNode = factory.get();
        contentHost.getChildren().setAll(currentNode);
    }

    public void push(Supplier<Parent> factory) {
        notifier.clearBanner();
        if (currentNode != null) {
            history.push(currentNode);
        }
        currentNode = factory.get();
        contentHost.getChildren().setAll(currentNode);
    }

    public void back() {
        notifier.clearBanner();
        if (!history.isEmpty()) {
            currentNode = history.pop();
            contentHost.getChildren().setAll(currentNode);
        } else {
            goHome();
        }
    }

    public void goAttract() {
        services.auth().logout();
        showRoot(attractFactory);
    }

    public void goHome() {
        showRoot(homeFactory);
    }

    public void goAbout() {
        push(aboutFactory);
    }

    public void goPlotMenu() {
        push(plotMenuFactory);
    }

    public void goFamilyDeal() {
        push(familyDealFactory);
    }

    public void goWaitlist() {
        push(waitlistFactory);
    }

    public void openStaffLogin() {
        if (services.auth().isLoggedIn()) {
            openStaff("DASHBOARD");
            return;
        }
        push(staffLoginFactory);
    }

    public void openStaff(String sectionKey) {
        if (!services.auth().isLoggedIn()) {
            notifier.showError("Staff Access Required", "Please log in with staff credentials first.");
            push(staffLoginFactory);
            return;
        }
        staffRouteHandler.accept(sectionKey);
    }

    public void recordLogoClick() {
        if (secretClicks.recordClick(System.nanoTime())) {
            openStaffLogin();
        }
    }
}
