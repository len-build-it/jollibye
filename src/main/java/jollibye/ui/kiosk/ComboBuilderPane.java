package jollibye.ui.kiosk;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Catalog;
import jollibye.domain.Headstone;
import jollibye.domain.ValidationException;
import jollibye.domain.Validator;
import jollibye.ui.common.Images;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reusable S05 / S07 Step 2 Combo Builder producing two non-scrolling columns:
 * - Left column: 3 headstone cards, live HeadstonePreview beside the epitaph box, and wreath ribbons.
 * - Middle column: AddOnListPane with 5 tappable add-on rows.
 */
public final class ComboBuilderPane {
    private final VBox leftColumn;
    private final AddOnListPane addOnList;
    private final HeadstonePreview preview;
    private final WreathRibbonBar ribbonBar;
    private final Map<Headstone, HeadstoneCardRef> headstoneCards = new LinkedHashMap<>();
    private final TextArea epitaphArea = new TextArea();
    private final Label epitaphCounter = new Label("0 / " + Validator.MAX_EPITAPH_LENGTH);
    private final Label epitaphErr = new Label();
    private final Label hsSub = new Label("Required");
    private final Label ideasLead = new Label("Need an idea? Tap one:");
    private final Runnable onChange;

    private Headstone selectedHeadstone = Headstone.GRANITE;
    private String occupantPreviewName = "";
    private String plotReference;

    public ComboBuilderPane(String initialPlotRef, Runnable onChange) {
        this.plotReference = initialPlotRef == null ? "" : initialPlotRef;
        this.onChange = onChange;
        this.preview = new HeadstonePreview(this.plotReference);
        this.ribbonBar = new WreathRibbonBar(idea -> epitaphArea.setText(idea));
        this.addOnList = new AddOnListPane(onChange);
        this.leftColumn = buildLeftColumn();
        refreshHeadstoneStyles();
    }

    public VBox leftColumn() {
        return leftColumn;
    }

    public VBox middleColumn() {
        return addOnList.view();
    }

    public void setCompact(boolean compact) {
        hsSub.setVisible(!compact);
        hsSub.setManaged(!compact);
        ideasLead.setVisible(!compact);
        ideasLead.setManaged(!compact);

        leftColumn.setSpacing(compact ? 10 : 14);
        leftColumn.setStyle(compact ? "-fx-padding: 14px 16px;" : "-fx-padding: 20px 22px;");
        epitaphArea.setPrefHeight(compact ? 64 : 96);
        epitaphArea.setMinHeight(compact ? 64 : 96);
        epitaphArea.setMaxHeight(compact ? 64 : 96);
        ribbonBar.setCompact(compact);
        addOnList.setCompact(compact);

        for (HeadstoneCardRef ref : headstoneCards.values()) {
            double h = compact ? 68 : 118;
            ref.photo.setMinHeight(h);
            ref.photo.setPrefHeight(h);
            ref.photo.setMaxHeight(h);
            ref.desc.setVisible(!compact);
            ref.desc.setManaged(!compact);
        }
    }

    public Headstone selectedHeadstone() {
        return selectedHeadstone;
    }

    public List<AddOn> selectedAddOns() {
        return addOnList.selectedAddOns();
    }

    public String epitaph() {
        return epitaphArea.getText();
    }

    public void setOccupantPreview(String occupantName) {
        this.occupantPreviewName = occupantName == null ? "" : occupantName;
        preview.update(selectedHeadstone, occupantPreviewName, epitaphArea.getText(), plotReference);
    }

    public void setPlotReference(String plotRef) {
        this.plotReference = plotRef == null ? "" : plotRef;
        preview.update(selectedHeadstone, occupantPreviewName, epitaphArea.getText(), plotReference);
    }

    public boolean validateEpitaph() {
        setEpitaphError(null);
        try {
            Validator.validateEpitaph(epitaphArea.getText());
            return true;
        } catch (ValidationException ex) {
            setEpitaphError(ex.getMessage());
            return false;
        }
    }

    public void reset() {
        selectedHeadstone = Headstone.GRANITE;
        addOnList.reset();
        epitaphArea.clear();
        ribbonBar.syncText("");
        setEpitaphError(null);
        refreshHeadstoneStyles();
        preview.update(selectedHeadstone, occupantPreviewName, "", plotReference);
        if (onChange != null) {
            onChange.run();
        }
    }

    private void setEpitaphError(String message) {
        boolean hasError = message != null && !message.isBlank();
        epitaphArea.pseudoClassStateChanged(UiControls.ERROR_PSEUDO, hasError);
        epitaphErr.setText(hasError ? message : "");
        epitaphErr.setVisible(hasError);
    }

    private VBox buildLeftColumn() {
        Label hsHeading = new Label("1. Choose your headstone");
        hsHeading.setStyle("-fx-font-size: 22px; -fx-font-weight: 800; -fx-text-fill: -jb-ink;");
        hsSub.getStyleClass().addAll("small", "muted");
        HBox hsHeadRow = new HBox(8, hsHeading, hsSub);
        hsHeadRow.setAlignment(Pos.BASELINE_LEFT);

        GridPane stones = new GridPane();
        stones.setHgap(12);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / 3.0);
            col.setHgrow(Priority.ALWAYS);
            stones.getColumnConstraints().add(col);
        }
        int colIdx = 0;
        for (Headstone hs : Catalog.headstones()) {
            HeadstoneCardRef ref = buildHeadstoneCard(hs);
            headstoneCards.put(hs, ref);
            stones.add(ref.card, colIdx++, 0);
        }

        StackPane previewView = preview.view();
        VBox epitaphBox = buildEpitaphBox();
        HBox.setHgrow(epitaphBox, Priority.ALWAYS);

        HBox engraveRow = new HBox(16, previewView, epitaphBox);
        engraveRow.setMinHeight(110);
        VBox.setVgrow(engraveRow, Priority.ALWAYS);

        previewView.minWidthProperty().bind(engraveRow.widthProperty().multiply(0.38));
        previewView.prefWidthProperty().bind(engraveRow.widthProperty().multiply(0.40));
        previewView.maxWidthProperty().bind(engraveRow.widthProperty().multiply(0.42));

        ideasLead.getStyleClass().addAll("small", "muted");
        VBox ideaBar = new VBox(6, ideasLead, ribbonBar.view());

        VBox col = new VBox(14, hsHeadRow, stones, engraveRow, ideaBar);
        col.getStyleClass().add("card");
        col.setStyle("-fx-padding: 20px 22px;");
        col.setMinSize(0, 0);
        return col;
    }

    private HeadstoneCardRef buildHeadstoneCard(Headstone hs) {
        ProductCatalogUi.HeadstoneMeta meta = ProductCatalogUi.headstone(hs);
        StackPane photo = Images.responsiveCoverPane(meta.imagePath(), 360, 220, 10, 0.50);
        photo.setMinHeight(80);
        photo.setPrefHeight(110);
        photo.setMaxHeight(128);

        Label name = new Label(hs.displayName());
        name.setStyle("-fx-font-size: 18px; -fx-font-weight: 800; -fx-text-fill: -jb-ink;");
        Label price = new Label(hs.price().format());
        price.setStyle("-fx-font-size: 16px; -fx-font-weight: 800; -fx-text-fill: -jb-red;");
        Label desc = UiControls.wrapLabel(meta.summary(), "caption");
        Label state = new Label("Tap to select");
        state.setStyle("-fx-font-size: 13px; -fx-text-fill: -jb-muted;");

        VBox card = new VBox(4, photo, name, price, desc, UiControls.spacer(), state);
        card.getStyleClass().add("pos-card");
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setOnMouseClicked(e -> selectHeadstone(hs));
        return new HeadstoneCardRef(card, photo, desc, state);
    }

    private VBox buildEpitaphBox() {
        Label title = new Label("Personal epitaph (optional)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: -jb-ink;");
        epitaphCounter.getStyleClass().addAll("small", "muted");
        HBox header = new HBox(8, title, UiControls.spacer(), epitaphCounter);
        header.setAlignment(Pos.CENTER_LEFT);

        epitaphArea.setPromptText("Type a short message to engrave...");
        epitaphArea.setWrapText(true);
        epitaphArea.setPrefHeight(90);
        epitaphArea.textProperty().addListener((obs, oldV, newV) -> {
            int len = newV == null ? 0 : newV.length();
            epitaphCounter.setText(len + " / " + Validator.MAX_EPITAPH_LENGTH);
            epitaphCounter.setStyle(len > Validator.MAX_EPITAPH_LENGTH
                    ? "-fx-text-fill: -jb-error; -fx-font-weight: bold;" : "");
            ribbonBar.syncText(newV);
            preview.update(selectedHeadstone, occupantPreviewName, newV, plotReference);
        });

        Label tip = UiControls.wrapLabel("Your message updates live on the headstone preview.", "help");
        epitaphErr.getStyleClass().add("field-error");
        epitaphErr.setWrapText(true);
        epitaphErr.setAlignment(Pos.TOP_LEFT);
        epitaphErr.setMinHeight(40);
        epitaphErr.setPrefHeight(40);
        epitaphErr.setMaxHeight(40);
        epitaphErr.setVisible(false);
        epitaphErr.setManaged(true);

        VBox box = new VBox(8, header, epitaphArea, tip, epitaphErr);
        box.setAlignment(Pos.TOP_LEFT);
        box.setMinWidth(0);
        return box;
    }

    private void selectHeadstone(Headstone hs) {
        selectedHeadstone = hs;
        refreshHeadstoneStyles();
        preview.update(selectedHeadstone, occupantPreviewName, epitaphArea.getText(), plotReference);
        if (onChange != null) {
            onChange.run();
        }
    }

    private void refreshHeadstoneStyles() {
        for (Map.Entry<Headstone, HeadstoneCardRef> entry : headstoneCards.entrySet()) {
            boolean sel = entry.getKey() == selectedHeadstone;
            HeadstoneCardRef ref = entry.getValue();
            ref.card.getStyleClass().remove("pos-card-selected");
            if (sel) {
                ref.card.getStyleClass().add("pos-card-selected");
                ref.state.setText("Selected");
                ref.state.setStyle("-fx-font-size: 13px; -fx-font-weight: 700; -fx-text-fill: -jb-red;");
            } else {
                ref.state.setText("Tap to select");
                ref.state.setStyle("-fx-font-size: 13px; -fx-text-fill: -jb-muted;");
            }
        }
    }

    private record HeadstoneCardRef(VBox card, StackPane photo, Label desc, Label state) {
    }
}
