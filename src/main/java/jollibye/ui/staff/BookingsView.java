package jollibye.ui.staff;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import jollibye.booking.CancellationResult;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.ValidationException;
import jollibye.records.BookingSortField;
import jollibye.records.TimedResult;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * S15 & S16: Staff Bookings Records screen with Linear Search, Binary Search by ID,
 * Merge/Insertion Sort controls, algorithm timing status line, and CRUD actions (REQ-071).
 */
public final class BookingsView {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private BookingsView() {
    }

    public static Node build(Navigator nav, StaffShell shell, Consumer<Node> showSubView) {
        Label heading = new Label("Bookings Records");
        heading.getStyleClass().add("h2");

        TextField searchField = new TextField();
        searchField.setPromptText("Linear search (ID, buyer, occupant, phone, plot)...");
        searchField.setPrefWidth(280);

        TextField findIdField = new TextField();
        findIdField.setPromptText("Exact ID (e.g. B-0042)");
        findIdField.setPrefWidth(170);

        ComboBox<BookingSortField> sortFieldBox = new ComboBox<>();
        sortFieldBox.getItems().addAll(BookingSortField.values());
        sortFieldBox.setValue(BookingSortField.ID);

        Label statusLine = UiControls.wrapLabel("", "caption");

        TableView<Booking> table = buildTable();
        table.setPlaceholder(UiControls.emptyState("No matching bookings", Copy.EMPTY_SEARCH));
        VBox.setVgrow(table, Priority.ALWAYS);

        final List<Booking>[] currentRows = new List[]{nav.services().records().allBookings()};
        final StaffTables.SegmentedChoice<jollibye.records.SortDirection>[] dirRef = new StaffTables.SegmentedChoice[1];
        final StaffTables.SegmentedChoice<jollibye.algorithms.SortAlgorithm>[] algRef = new StaffTables.SegmentedChoice[1];

        Runnable applySort = () -> {
            TimedResult<List<Booking>> sorted = nav.services().records().sortTimed(
                    currentRows[0], sortFieldBox.getValue(), dirRef[0].value().get(), algRef[0].value().get());
            currentRows[0] = sorted.value();
            table.setItems(FXCollections.observableArrayList(currentRows[0]));
            statusLine.setText("Showing " + currentRows[0].size() + " booking(s) | Sorted by "
                    + sortFieldBox.getValue().displayName() + " (" + dirRef[0].value().get().displayName()
                    + ") using " + sorted.algorithmName() + " in " + sorted.formattedDuration() + ".");
        };

        dirRef[0] = StaffTables.directionControl(applySort);
        algRef[0] = StaffTables.algorithmControl(applySort);
        sortFieldBox.setOnAction(e -> applySort.run());

        Runnable runSearch = () -> {
            TimedResult<List<Booking>> res = nav.services().records().searchTimed(searchField.getText());
            currentRows[0] = res.value();
            table.setItems(FXCollections.observableArrayList(currentRows[0]));
            statusLine.setText("Found " + currentRows[0].size() + " booking(s) using "
                    + res.algorithmName() + " in " + res.formattedDuration() + ".");
        };

        Runnable runBinaryFind = () -> {
            TimedResult<Booking> res = nav.services().records().findByIdTimed(findIdField.getText());
            if (res.value() == null) {
                currentRows[0] = List.of();
                table.setItems(FXCollections.observableArrayList());
                statusLine.setText("No booking with ID '" + findIdField.getText().trim() + "' | "
                        + res.algorithmName() + " took " + res.formattedDuration() + ".");
            } else {
                currentRows[0] = List.of(res.value());
                table.setItems(FXCollections.observableArrayList(currentRows[0]));
                table.getSelectionModel().selectFirst();
                statusLine.setText("Found " + res.value().id() + " (" + res.value().buyerName() + ") using "
                        + res.algorithmName() + " in " + res.formattedDuration() + ".");
            }
        };

        searchField.setOnAction(e -> runSearch.run());
        findIdField.setOnAction(e -> runBinaryFind.run());

        Button searchBtn = UiControls.secondaryButton("Search", runSearch);
        Button findBtn = UiControls.secondaryButton("Find by ID", runBinaryFind);
        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> {
            searchField.clear();
            findIdField.clear();
            currentRows[0] = nav.services().records().allBookings();
            applySort.run();
        });

        FlowPane searchRow = new FlowPane(8, 8, searchField, searchBtn, findIdField, findBtn, clearBtn);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        FlowPane sortRow = new FlowPane(8, 8, new Label("Sort by:"), sortFieldBox, dirRef[0].view(), algRef[0].view(),
                UiControls.secondaryButton("Apply Sort", applySort));
        sortRow.setAlignment(Pos.CENTER_LEFT);

        Button addBtn = UiControls.primaryButton("Add", () ->
                showSubView.accept(StaffBookingForm.forNew(nav, () -> shell.select(StaffSection.BOOKINGS))));
        Button viewBtn = UiControls.secondaryButton("View", () -> showDetails(nav, table.getSelectionModel().getSelectedItem()));
        Button updateBtn = UiControls.secondaryButton("Update", () -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                nav.notifier().showError("No Selection", "Please select a booking to update.");
                return;
            }
            showSubView.accept(StaffBookingForm.forEdit(nav, sel, () -> shell.select(StaffSection.BOOKINGS)));
        });
        Button cancelBtn = UiControls.secondaryButton("Cancel Booking", () -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                nav.notifier().showError("No Selection", "Please select a booking to cancel.");
                return;
            }
            if (!nav.notifier().confirm("Cancel booking " + sel.id() + "?", "This will cancel the booking and free plot " + sel.plotId() + ".")) {
                return;
            }
            try {
                CancellationResult res = nav.services().records().cancelBooking(sel.id());
                shell.select(StaffSection.BOOKINGS);
                nav.notifier().showSuccess(Copy.bookingCancelledBanner(res.booking().id(), res.freedPlotId()));
                promptWaitlistIfWaiting(nav, shell, res);
            } catch (ValidationException | PersistenceException ex) {
                nav.notifier().showError("Could Not Cancel", ex.getMessage());
            }
        });
        Button deleteBtn = UiControls.dangerButton("Delete", () -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                nav.notifier().showError("No Selection", "Please select a booking to delete.");
                return;
            }
            if (!nav.notifier().confirm(Copy.CONFIRM_DELETE_TITLE, Copy.CONFIRM_DELETE_BODY)) {
                return;
            }
            try {
                CancellationResult res = nav.services().records().deleteBooking(sel.id());
                shell.select(StaffSection.BOOKINGS);
                nav.notifier().showSuccess(Copy.bookingDeletedBanner(sel.id()));
                promptWaitlistIfWaiting(nav, shell, res);
            } catch (ValidationException | PersistenceException ex) {
                nav.notifier().showError("Could Not Delete", ex.getMessage());
            }
        });

        FlowPane actionRow = new FlowPane(10, 8, addBtn, viewBtn, updateBtn, cancelBtn, deleteBtn);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        applySort.run();

        VBox layout = new VBox(12, heading, searchRow, sortRow, statusLine, table, actionRow);
        layout.setPadding(new Insets(20, 24, 20, 24));
        return layout;
    }

    private static TableView<Booking> buildTable() {
        TableView<Booking> table = new TableView<>();
        table.getColumns().addAll(
                StaffTables.column("ID", 80, Booking::id),
                StaffTables.column("Plot", 115, Booking::plotId),
                StaffTables.column("Buyer", 140, Booking::buyerName),
                StaffTables.column("Occupant", 140, Booking::occupantName),
                StaffTables.column("Contact", 125, Booking::contactNumber),
                StaffTables.column("Headstone", 115, b -> b.headstone().displayName()),
                StaffTables.column("Total", 125, b -> b.total().format()),
                StaffTables.column("Status", 95, b -> b.status().displayName()),
                StaffTables.column("Created", 150, b -> b.createdAt().format(DATE_FMT)),
                StaffTables.column("Bundle", 80, b -> b.bundleId().isEmpty() ? "-" : b.bundleId())
        );
        StaffTables.disableBuiltInSort(table);
        StaffTables.fitColumnsToWidth(table);
        return table;
    }

    private static void showDetails(Navigator nav, Booking b) {
        if (b == null) {
            nav.notifier().showError("No Selection", "Please select a booking to view.");
            return;
        }
        String addOns = b.addOns().isEmpty() ? "None"
                : b.addOns().stream().map(AddOn::displayName).collect(Collectors.joining(", "));
        String info = "Booking ID: " + b.id()
                + "\nPlot: " + b.plotId()
                + "\nBuyer: " + b.buyerName() + " (" + b.contactNumber() + ")"
                + "\nOccupant: " + b.occupantName()
                + "\nHeadstone: " + b.headstone().displayName()
                + "\nEpitaph: " + (b.epitaph().isEmpty() ? "(None)" : b.epitaph())
                + "\nAdd-Ons: " + addOns
                + "\nTotal: " + b.total().format()
                + "\nStatus: " + b.status().displayName()
                + "\nBundle ID: " + (b.bundleId().isEmpty() ? "(Single plot)" : b.bundleId())
                + "\nCreated: " + b.createdAt().format(DATE_FMT);
        nav.notifier().showInfo("Booking Details - " + b.id(), info);
    }

    private static void promptWaitlistIfWaiting(Navigator nav, StaffShell shell, CancellationResult res) {
        if (res.waitlistWaiting()) {
            if (nav.notifier().confirm("Waitlist Available for " + res.sectionId(),
                    "Plot " + res.freedPlotId() + " is now available and customers are waiting in "
                            + res.sectionId() + ". Open Waitlists to offer this plot?")) {
                shell.select(StaffSection.WAITLISTS);
            }
        }
    }
}
