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
import jollibye.algorithms.SortAlgorithm;
import jollibye.domain.Booking;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.ValidationException;
import jollibye.records.PlotSortField;
import jollibye.records.SortDirection;
import jollibye.records.TimedResult;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.List;

/**
 * S18: Staff Plots Records table with Linear Search, Binary Search by ID, Merge/Insertion Sort,
 * and direct status editing respecting the active-booking guard (REQ-072).
 */
public final class PlotsView {
    private PlotsView() {
    }

    public static Node build(Navigator nav) {
        Label heading = new Label("Plots Records");
        heading.getStyleClass().add("h2");

        TextField searchField = new TextField();
        searchField.setPromptText("Linear search (plot ID, section, status)...");
        searchField.setPrefWidth(260);

        TextField findIdField = new TextField();
        findIdField.setPromptText("Exact Plot ID (e.g. HILL-R2-07)");
        findIdField.setPrefWidth(200);

        ComboBox<PlotSortField> sortFieldBox = new ComboBox<>();
        sortFieldBox.getItems().addAll(PlotSortField.values());
        sortFieldBox.setValue(PlotSortField.SECTION);

        Label statusLine = UiControls.wrapLabel("", "caption");

        TableView<Plot> table = new TableView<>();
        table.getColumns().addAll(
                StaffTables.column("Plot ID", 140, Plot::id),
                StaffTables.column("Section", 110, Plot::sectionId),
                StaffTables.column("Row", 80, p -> Integer.toString(p.row())),
                StaffTables.column("Position", 90, p -> Integer.toString(p.position())),
                StaffTables.column("Status", 120, p -> p.status().displayName()),
                StaffTables.column("Active Booking", 160, p -> {
                    Booking active = nav.services().state().findActiveBookingForPlot(p.id());
                    return active == null ? "-" : active.id() + " (" + active.status().displayName() + ")";
                })
        );
        StaffTables.disableBuiltInSort(table);
        StaffTables.fitColumnsToWidth(table);
        table.setPlaceholder(UiControls.emptyState("No plots found", Copy.EMPTY_SEARCH));
        VBox.setVgrow(table, Priority.ALWAYS);

        final List<Plot>[] currentRows = new List[]{nav.services().records().allPlots()};
        final StaffTables.SegmentedChoice<SortDirection>[] dirRef = new StaffTables.SegmentedChoice[1];
        final StaffTables.SegmentedChoice<SortAlgorithm>[] algRef = new StaffTables.SegmentedChoice[1];

        Runnable applySort = () -> {
            TimedResult<List<Plot>> sorted = nav.services().records().sortPlotsTimed(
                    currentRows[0], sortFieldBox.getValue(), dirRef[0].value().get(), algRef[0].value().get());
            currentRows[0] = sorted.value();
            table.setItems(FXCollections.observableArrayList(currentRows[0]));
            statusLine.setText("Showing " + currentRows[0].size() + " plot(s) | Sorted by "
                    + sortFieldBox.getValue().displayName() + " (" + dirRef[0].value().get().displayName()
                    + ") using " + sorted.algorithmName() + " in " + sorted.formattedDuration() + ".");
        };

        dirRef[0] = StaffTables.directionControl(applySort);
        algRef[0] = StaffTables.algorithmControl(applySort);
        sortFieldBox.setOnAction(e -> applySort.run());

        Runnable runSearch = () -> {
            TimedResult<List<Plot>> res = nav.services().records().searchPlotsTimed(searchField.getText());
            currentRows[0] = res.value();
            table.setItems(FXCollections.observableArrayList(currentRows[0]));
            statusLine.setText("Found " + currentRows[0].size() + " plot(s) using "
                    + res.algorithmName() + " in " + res.formattedDuration() + ".");
        };

        Runnable runFind = () -> {
            TimedResult<Plot> res = nav.services().records().findPlotByIdTimed(findIdField.getText());
            if (res.value() == null) {
                currentRows[0] = List.of();
                table.setItems(FXCollections.observableArrayList());
                statusLine.setText("Plot '" + findIdField.getText().trim() + "' not found | "
                        + res.algorithmName() + " took " + res.formattedDuration() + ".");
            } else {
                currentRows[0] = List.of(res.value());
                table.setItems(FXCollections.observableArrayList(currentRows[0]));
                table.getSelectionModel().selectFirst();
                statusLine.setText("Found " + res.value().id() + " (" + res.value().status() + ") using "
                        + res.algorithmName() + " in " + res.formattedDuration() + ".");
            }
        };

        searchField.setOnAction(e -> runSearch.run());
        findIdField.setOnAction(e -> runFind.run());

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> {
            searchField.clear();
            findIdField.clear();
            currentRows[0] = nav.services().records().allPlots();
            applySort.run();
        });

        FlowPane searchRow = new FlowPane(8, 8, searchField, UiControls.secondaryButton("Search", runSearch),
                findIdField, UiControls.secondaryButton("Find Plot ID", runFind), clearBtn);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        FlowPane sortRow = new FlowPane(8, 8, new Label("Sort by:"), sortFieldBox, dirRef[0].view(), algRef[0].view(),
                UiControls.secondaryButton("Apply Sort", applySort));
        sortRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<PlotStatus> statusEditBox = new ComboBox<>();
        statusEditBox.getItems().addAll(PlotStatus.values());
        statusEditBox.setValue(PlotStatus.OCCUPIED);
        table.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                statusEditBox.setValue(n.status());
            }
        });

        Button updateStatusBtn = UiControls.primaryButton("Update Selected Plot Status", () -> {
            Plot sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                nav.notifier().showError("No Selection", "Please select a plot from the table first.");
                return;
            }
            try {
                Plot updated = nav.services().records().updatePlotStatus(sel.id(), statusEditBox.getValue());
                nav.notifier().showSuccess(Copy.plotUpdatedBanner(updated.id(), updated.status().displayName()));
                table.refresh();
            } catch (ValidationException | PersistenceException ex) {
                nav.notifier().showError("Cannot Update Plot", ex.getMessage());
            }
        });

        FlowPane editBar = new FlowPane(10, 8, new Label("Change selected plot status to:"), statusEditBox, updateStatusBtn);
        editBar.setAlignment(Pos.CENTER_LEFT);

        applySort.run();

        VBox layout = new VBox(12, heading, searchRow, sortRow, statusLine, table, editBar);
        layout.setPadding(new Insets(20, 24, 20, 24));
        return layout;
    }
}
