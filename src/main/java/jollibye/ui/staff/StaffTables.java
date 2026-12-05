package jollibye.ui.staff;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import jollibye.algorithms.SortAlgorithm;
import jollibye.records.SortDirection;

import java.util.function.Function;

/**
 * Shared helpers for staff tables (guaranteeing setSortable(false) on every column)
 * and segmented sort controls styled by jollibye.css.
 */
public final class StaffTables {
    private StaffTables() {
    }

    public static <S> TableColumn<S, String> column(String title, double prefWidth, Function<S, String> getter) {
        TableColumn<S, String> col = new TableColumn<>(title);
        col.setSortable(false);
        col.setReorderable(false);
        col.setPrefWidth(prefWidth);
        col.setMinWidth(Math.round(prefWidth * 0.8));
        col.setCellValueFactory(data -> new ReadOnlyStringWrapper(getter.apply(data.getValue())));
        return col;
    }

    /** Shrinks columns to fit the table width so no column hides behind a sideways scroll. */
    public static <S> void fitColumnsToWidth(TableView<S> table) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    public static <S> void disableBuiltInSort(TableView<S> table) {
        table.setSortPolicy(t -> false);
        for (TableColumn<S, ?> col : table.getColumns()) {
            col.setSortable(false);
        }
    }

    public static SegmentedChoice<SortDirection> directionControl(Runnable onChange) {
        ToggleGroup group = new ToggleGroup();
        ToggleButton asc = new ToggleButton("Asc");
        ToggleButton desc = new ToggleButton("Desc");
        asc.setUserData(SortDirection.ASC);
        desc.setUserData(SortDirection.DESC);
        asc.setToggleGroup(group);
        desc.setToggleGroup(group);
        asc.setSelected(true);
        group.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == null && o != null) {
                o.setSelected(true);
            } else if (n != null && onChange != null) {
                onChange.run();
            }
        });
        HBox box = new HBox(asc, desc);
        box.getStyleClass().add("segmented");
        return new SegmentedChoice<>(box, () -> (SortDirection) group.getSelectedToggle().getUserData());
    }

    public static SegmentedChoice<SortAlgorithm> algorithmControl(Runnable onChange) {
        ToggleGroup group = new ToggleGroup();
        ToggleButton merge = new ToggleButton("Merge Sort");
        ToggleButton ins = new ToggleButton("Insertion Sort");
        merge.setUserData(SortAlgorithm.MERGE);
        ins.setUserData(SortAlgorithm.INSERTION);
        merge.setToggleGroup(group);
        ins.setToggleGroup(group);
        merge.setSelected(true);
        group.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == null && o != null) {
                o.setSelected(true);
            } else if (n != null && onChange != null) {
                onChange.run();
            }
        });
        HBox box = new HBox(merge, ins);
        box.getStyleClass().add("segmented");
        return new SegmentedChoice<>(box, () -> (SortAlgorithm) group.getSelectedToggle().getUserData());
    }

    public record SegmentedChoice<T>(HBox view, java.util.function.Supplier<T> value) {
    }
}
