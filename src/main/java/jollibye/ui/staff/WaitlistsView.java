package jollibye.ui.staff;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.domain.ValidationException;
import jollibye.domain.WaitlistEntry;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * S20: Waitlists management showing each section's FIFO queue and "Offer freed plot" action (REQ-074, D-15).
 */
public final class WaitlistsView {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private WaitlistsView() {
    }

    public static Node build(Navigator nav, StaffShell shell, Consumer<Node> showSubView) {
        Label heading = new Label("Section Waitlists (FIFO Queues)");
        heading.getStyleClass().add("h2");
        Label subtitle = new Label("Each section has its own first-in, first-out queue. Offering a freed plot pops the front guest and prefills a Pending booking.");
        subtitle.getStyleClass().add("caption");

        ComboBox<Section> sectionBox = new ComboBox<>();
        sectionBox.getItems().addAll(nav.services().state().sections());
        sectionBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Section s) {
                if (s == null) {
                    return "";
                }
                int waiting = nav.services().waitlist().queueForSection(s.id()).size();
                int open = nav.services().state().availablePlotCount(s.id());
                return s.name() + " (" + s.id() + ") - " + waiting + " waiting, " + open + " open";
            }

            @Override
            public Section fromString(String s) {
                return null;
            }
        });

        Section defaultSec = nav.services().state().findSection("SUNR");
        if (defaultSec == null && !sectionBox.getItems().isEmpty()) {
            defaultSec = sectionBox.getItems().get(0);
        }
        sectionBox.setValue(defaultSec);

        ComboBox<String> freedPlotBox = new ComboBox<>();
        freedPlotBox.setPrefWidth(180);

        TableView<WaitlistEntry> table = new TableView<>();
        table.getColumns().addAll(
                StaffTables.column("Ticket ID", 110, WaitlistEntry::id),
                StaffTables.column("Section", 100, WaitlistEntry::sectionId),
                StaffTables.column("Customer Name", 220, WaitlistEntry::customerName),
                StaffTables.column("Contact Number", 160, WaitlistEntry::contactNumber),
                StaffTables.column("Joined At", 180, w -> w.joinedAt().format(DATE_FMT))
        );
        StaffTables.disableBuiltInSort(table);
        StaffTables.fitColumnsToWidth(table);
        table.setPlaceholder(UiControls.emptyState("Waitlist Empty", Copy.EMPTY_WAITLIST));
        VBox.setVgrow(table, Priority.ALWAYS);

        Label infoLabel = new Label();
        infoLabel.getStyleClass().add("caption");

        Button offerBtn = UiControls.primaryButton("Offer Freed Plot to Next Guest", () -> {
            Section sec = sectionBox.getValue();
            if (sec == null) {
                return;
            }
            String chosenPlot = freedPlotBox.getValue();
            if (chosenPlot == null || chosenPlot.isBlank()) {
                nav.notifier().showError("No Available Plot",
                        "No available plot exists in " + sec.name() + " yet. Cancel or delete a booking in "
                                + sec.id() + " first to free a plot.");
                return;
            }
            try {
                WaitlistEntry front = nav.services().waitlist().offerNext(sec.id());
                showSubView.accept(StaffBookingForm.forWaitlistOffer(
                        nav, front, chosenPlot, () -> shell.select(StaffSection.BOOKINGS)));
                nav.notifier().showSuccess("Dequeued " + front.customerName() + " (" + front.id()
                        + "). Complete the prefilled Pending booking for " + chosenPlot + ".");
            } catch (ValidationException | PersistenceException ex) {
                nav.notifier().showError("Could Not Offer Plot", ex.getMessage());
            }
        });

        Runnable refresh = () -> {
            Section sec = sectionBox.getValue();
            if (sec == null) {
                return;
            }
            List<WaitlistEntry> entries = nav.services().waitlist().queueForSection(sec.id());
            table.setItems(FXCollections.observableArrayList(entries));

            List<String> openPlots = new ArrayList<>();
            for (Plot p : nav.services().state().plots()) {
                if (p.sectionId().equals(sec.id())
                        && p.status() == PlotStatus.AVAILABLE
                        && nav.services().state().findActiveBookingForPlot(p.id()) == null) {
                    openPlots.add(p.id());
                }
            }
            freedPlotBox.setItems(FXCollections.observableArrayList(openPlots));
            if (!openPlots.isEmpty()) {
                freedPlotBox.setValue(openPlots.get(0));
            } else {
                freedPlotBox.setValue(null);
            }
            offerBtn.setDisable(entries.isEmpty() || openPlots.isEmpty());
            infoLabel.setText(entries.size() + " waiting in " + sec.name() + "  |  " + openPlots.size() + " freed plot(s) ready to offer.");
        };

        sectionBox.setOnAction(e -> refresh.run());
        refresh.run();

        FlowPane controls = new FlowPane(10, 8, new Label("Section:"), sectionBox, new Label("Freed Plot:"), freedPlotBox, offerBtn);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox layout = new VBox(12, new VBox(4, heading, subtitle), controls, infoLabel, table);
        layout.setPadding(new Insets(20, 24, 20, 24));
        return layout;
    }
}
