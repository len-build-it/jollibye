package jollibye.ui.staff;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import jollibye.booking.CancellationResult;
import jollibye.domain.Booking;
import jollibye.domain.ValidationException;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * S19: Pending Approvals FIFO queue screen highlighting the oldest pending booking (REQ-073).
 */
public final class PendingApprovalsView {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private PendingApprovalsView() {
    }

    public static Node build(Navigator nav, StaffShell shell) {
        Label heading = new Label("Pending Approvals (FIFO Queue)");
        heading.getStyleClass().add("h2");
        Label subtitle = new Label("Orders arrive from the kiosk in first-in, first-out order. Approval confirms counter payment.");
        subtitle.getStyleClass().add("caption");

        List<Booking> pending = nav.services().approval().pendingBookings();
        Booking next = nav.services().approval().peekNext();

        VBox nextCard;
        if (next == null) {
            nextCard = UiControls.staffCard(UiControls.emptyState("No Pending Approvals", Copy.EMPTY_PENDING));
        } else {
            Label badge = UiControls.badge("NEXT IN QUEUE (FIFO HEAD)", "badge-pending");
            Label title = UiControls.wrapLabel(next.id() + "  -  " + next.buyerName() + "  (Plot " + next.plotId() + ")", "h3");
            Label detail = UiControls.wrapLabel("Occupant: " + next.occupantName()
                    + "  |  Headstone: " + next.headstone().displayName()
                    + "  |  Total: " + next.total().format()
                    + "  |  Arrived: " + next.createdAt().format(DATE_FMT), "caption");

            Button approveBtn = UiControls.primaryButton("Approve Next (" + next.id() + ")", () -> {
                try {
                    Booking approved = nav.services().approval().approveNext();
                    shell.select(StaffSection.PENDING);
                    nav.notifier().showSuccess(Copy.bookingApprovedBanner(approved.id()));
                } catch (ValidationException | PersistenceException ex) {
                    nav.notifier().showError("Approval Failed", ex.getMessage());
                }
            });

            Button cancelBtn = UiControls.dangerButton("Cancel Next (" + next.id() + ")", () -> {
                if (!nav.notifier().confirm("Cancel pending order " + next.id() + "?",
                        "This cancels the booking and frees plot " + next.plotId() + ".")) {
                    return;
                }
                try {
                    CancellationResult res = nav.services().approval().cancelNext();
                    if (res.waitlistWaiting() && nav.notifier().confirm("Waitlist Waiting",
                            "Customers are waiting in " + res.sectionId() + ". Open Waitlists to offer " + res.freedPlotId() + "?")) {
                        shell.select(StaffSection.WAITLISTS);
                        nav.notifier().showSuccess(Copy.bookingCancelledBanner(res.booking().id(), res.freedPlotId()));
                        return;
                    }
                    shell.select(StaffSection.PENDING);
                    nav.notifier().showSuccess(Copy.bookingCancelledBanner(res.booking().id(), res.freedPlotId()));
                } catch (ValidationException | PersistenceException ex) {
                    nav.notifier().showError("Cancellation Failed", ex.getMessage());
                }
            });

            FlowPane buttons = new FlowPane(10, 8, approveBtn, cancelBtn);
            buttons.setAlignment(Pos.CENTER_LEFT);
            nextCard = UiControls.staffCard(badge, title, detail, buttons);
            nextCard.setStyle("-fx-border-color: -jb-honey-edge; -fx-border-width: 2; -fx-border-radius: 13;");
        }

        TableView<Booking> table = new TableView<>();
        table.getColumns().addAll(
                StaffTables.column("Queue #", 80, b -> "#" + (pending.indexOf(b) + 1)),
                StaffTables.column("Booking ID", 100, Booking::id),
                StaffTables.column("Plot", 120, Booking::plotId),
                StaffTables.column("Buyer", 180, Booking::buyerName),
                StaffTables.column("Contact", 130, Booking::contactNumber),
                StaffTables.column("Total", 130, b -> b.total().format()),
                StaffTables.column("Arrived", 150, b -> b.createdAt().format(DATE_FMT)),
                StaffTables.column("Bundle", 100, b -> b.bundleId().isEmpty() ? "-" : b.bundleId())
        );
        StaffTables.disableBuiltInSort(table);
        StaffTables.fitColumnsToWidth(table);
        table.setPlaceholder(UiControls.emptyState("Queue Empty", Copy.EMPTY_PENDING));
        table.setItems(FXCollections.observableArrayList(pending));
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox layout = new VBox(16, new VBox(4, heading, subtitle), nextCard, table);
        layout.setPadding(new Insets(24, 28, 24, 28));
        return layout;
    }
}
