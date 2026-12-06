package jollibye.ui.kiosk;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Catalog;
import jollibye.ui.common.Images;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Middle column of the S05 / S07 combo builder: five tappable add-on rows with square photo,
 * name, price, and custom checkbox.
 */
public final class AddOnListPane {
    private final VBox column;
    private final Label subtitle = new Label("Optional");
    private final Map<AddOn, RowRef> rows = new LinkedHashMap<>();
    private final Set<AddOn> selected = new LinkedHashSet<>();
    private final Runnable onChange;

    public AddOnListPane(Runnable onChange) {
        this.onChange = onChange;

        Label heading = new Label("2. Would you like to upsize?");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: 800; -fx-text-fill: -jb-ink;");
        subtitle.getStyleClass().addAll("small", "muted");
        HBox headRow = new HBox(8, heading, subtitle);
        headRow.setAlignment(Pos.BASELINE_LEFT);

        VBox list = new VBox(10);
        list.setMinHeight(0);
        VBox.setVgrow(list, Priority.ALWAYS);
        for (AddOn addOn : Catalog.addOns()) {
            RowRef ref = buildRow(addOn);
            rows.put(addOn, ref);
            list.getChildren().add(ref.row);
        }

        column = new VBox(14, headRow, list);
        column.getStyleClass().add("card");
        column.setStyle("-fx-padding: 20px 22px;");
        column.setMinSize(0, 0);
    }

    public VBox view() {
        return column;
    }

    public List<AddOn> selectedAddOns() {
        return new ArrayList<>(selected);
    }

    public void reset() {
        selected.clear();
        refreshStyles();
    }

    public void setCompact(boolean compact) {
        subtitle.setVisible(!compact);
        subtitle.setManaged(!compact);
        column.setSpacing(compact ? 10 : 14);
        column.setStyle(compact ? "-fx-padding: 14px 16px;" : "-fx-padding: 20px 22px;");
        for (RowRef ref : rows.values()) {
            double thumb = compact ? 54 : 78;
            ref.photo.setMinSize(thumb, thumb);
            ref.photo.setPrefSize(thumb, thumb);
            ref.photo.setMaxSize(thumb, thumb);
            ref.desc.setVisible(!compact);
            ref.desc.setManaged(!compact);
            ref.inlinePrice.setVisible(compact);
            ref.inlinePrice.setManaged(compact);
            ref.rightPrice.setVisible(!compact);
            ref.rightPrice.setManaged(!compact);
        }
    }

    private RowRef buildRow(AddOn addOn) {
        ProductCatalogUi.AddOnMeta meta = ProductCatalogUi.addOn(addOn);
        StackPane photo = Images.responsiveCoverPane(meta.imagePath(), 180, 180, 10, 0.50);
        photo.setMinSize(64, 64);
        photo.setPrefSize(72, 72);
        photo.setMaxSize(78, 78);

        Label name = UiControls.wrapLabel(addOn.displayName());
        name.setStyle("-fx-font-size: 17px; -fx-font-weight: 700; -fx-text-fill: -jb-ink;");
        Label desc = UiControls.wrapLabel(addOn.description(), "small", "muted");
        Label inlinePrice = new Label("+" + addOn.price().format());
        inlinePrice.setStyle("-fx-font-size: 14px; -fx-font-weight: 800; -fx-text-fill: -jb-red;");
        inlinePrice.setVisible(false);
        inlinePrice.setManaged(false);

        VBox text = new VBox(2, name, desc, inlinePrice);
        text.setAlignment(Pos.CENTER_LEFT);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);

        Label rightPrice = new Label("+" + addOn.price().format());
        rightPrice.setMinWidth(Region.USE_PREF_SIZE);
        rightPrice.setStyle("-fx-font-size: 16px; -fx-font-weight: 800; -fx-text-fill: -jb-ink;");

        StackPane checkBox = new StackPane();
        checkBox.getStyleClass().add("addon-check");

        HBox row = new HBox(12, photo, text, rightPrice, checkBox);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("pos-card");
        row.setStyle("-fx-padding: 8px 14px 8px 8px;");
        row.setMinHeight(64);
        row.setMaxHeight(124);
        VBox.setVgrow(row, Priority.ALWAYS);
        row.setOnMouseClicked(e -> toggle(addOn));
        return new RowRef(row, photo, desc, inlinePrice, rightPrice, checkBox);
    }

    private void toggle(AddOn addOn) {
        if (!selected.remove(addOn)) {
            selected.add(addOn);
        }
        refreshStyles();
        if (onChange != null) {
            onChange.run();
        }
    }

    private void refreshStyles() {
        for (Map.Entry<AddOn, RowRef> entry : rows.entrySet()) {
            boolean on = selected.contains(entry.getKey());
            RowRef ref = entry.getValue();
            ref.row.getStyleClass().remove("pos-card-selected");
            ref.checkBox.getStyleClass().remove("addon-check-on");
            ref.checkBox.getChildren().clear();
            if (on) {
                ref.row.getStyleClass().add("pos-card-selected");
                ref.checkBox.getStyleClass().add("addon-check-on");
                ref.checkBox.getChildren().add(UiControls.checkIcon("#FFFFFF", 20));
            }
        }
    }

    private record RowRef(
            HBox row, StackPane photo, Label desc, Label inlinePrice, Label rightPrice, StackPane checkBox
    ) {
    }
}
