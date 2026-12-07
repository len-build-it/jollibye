package jollibye.ui.staff;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import jollibye.domain.ActivityEntry;
import jollibye.domain.ValidationException;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * S21 & S26: Activity Log (LIFO Stack, newest on top) with Undo Last Action and stale-record refusal (REQ-075).
 */
public final class ActivityLogView {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ActivityLogView() {
    }

    public static Node build(Navigator nav, StaffShell shell) {
        Label heading = new Label("Activity Log (LIFO Stack)");
        heading.getStyleClass().add("h2");
        Label subtitle = new Label("Newest actions sit on top of the stack. Undo checks that the target record still matches its saved after-state.");
        subtitle.getStyleClass().add("caption");

        List<ActivityEntry> entries = nav.services().activity().entriesNewestFirst();
        ActivityEntry top = nav.services().activity().peekLast();

        Label topSummary = UiControls.wrapLabel(top == null
                ? "Stack is empty - nothing to undo."
                : "Top of stack: " + top.id() + " [" + top.action().displayName() + "] - " + top.description(), "body");
        topSummary.setStyle("-fx-font-weight: bold;");
        HBox.setHgrow(topSummary, Priority.ALWAYS);

        Button undoBtn = UiControls.primaryButton("Undo Last Action", () -> {
            try {
                ActivityEntry undone = nav.services().activity().undoLast();
                shell.select(StaffSection.ACTIVITY);
                nav.notifier().showSuccess(Copy.undoSuccessBanner(undone.description()));
            } catch (ValidationException ex) {
                nav.notifier().showError("Undo Refused", ex.getMessage());
            } catch (PersistenceException ex) {
                nav.notifier().showError("Save Failed After Undo", ex.getMessage());
            }
        });
        undoBtn.setDisable(top == null);
        undoBtn.setMinWidth(Region.USE_PREF_SIZE);

        HBox topBar = new HBox(16, topSummary, undoBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        VBox topCard = UiControls.staffCard(topBar);

        TableView<ActivityEntry> table = new TableView<>();
        table.getColumns().addAll(
                StaffTables.column("ID", 95, ActivityEntry::id),
                StaffTables.column("Action", 130, a -> a.action().displayName()),
                StaffTables.column("Type", 100, a -> a.recordType().displayName()),
                StaffTables.column("Description", 480, ActivityEntry::description),
                StaffTables.column("Timestamp", 180, a -> a.timestamp().format(DATE_FMT))
        );
        StaffTables.disableBuiltInSort(table);
        StaffTables.fitColumnsToWidth(table);
        table.setPlaceholder(UiControls.emptyState("No Activity Yet", Copy.EMPTY_ACTIVITY));
        table.setItems(FXCollections.observableArrayList(entries));
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox layout = new VBox(16, new VBox(4, heading, subtitle), topCard, table);
        layout.setPadding(new Insets(24, 28, 24, 28));
        return layout;
    }
}
