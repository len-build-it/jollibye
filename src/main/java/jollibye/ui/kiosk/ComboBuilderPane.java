package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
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
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Step 1 (Visual POS Combo Builder): Illustrated Headstone cards, live pure-Java HeadstonePreview
 * with epitaph editor, and Jollibee-style visual Add-On upsell cards.
 */
public final class ComboBuilderPane {
    private final VBox root;
    private final HeadstonePreview preview;
    private final Map<Headstone, VBox> headstoneCards = new LinkedHashMap<>();
    private final Map<Headstone, Label> headstoneStateLabels = new LinkedHashMap<>();
    private final Map<AddOn, VBox> addOnCards = new LinkedHashMap<>();
    private final Map<AddOn, Button> addOnButtons = new LinkedHashMap<>();
    private final Set<AddOn> selectedAddOns = new LinkedHashSet<>();
    private final TextArea epitaphArea = new TextArea();
    private final Label epitaphCounter = new Label("0 / " + Validator.MAX_EPITAPH_LENGTH);
    private final Label epitaphErr = new Label();
    private final Runnable onChange;
    private Headstone selectedHeadstone = Headstone.GRANITE;
    private String occupantPreviewName = "";
    private String plotReference;

    public ComboBuilderPane(String initialPlotRef, Runnable onChange) {
        this.plotReference = initialPlotRef == null ? "" : initialPlotRef;
        this.onChange = onChange;
        this.preview = new HeadstonePreview(this.plotReference);

        Label hsHeading = new Label("1. Choose Your Headstone (Required)");
        hsHeading.getStyleClass().add("h3");
        Label hsSub = UiControls.wrapLabel("Tap a material below to preview how your monument will look.", "caption");

        FlowPane headstoneGrid = new FlowPane(14, 14);
        headstoneGrid.setAlignment(Pos.TOP_LEFT);
        for (Headstone hs : Catalog.headstones()) {
            VBox card = buildHeadstoneCard(hs);
            headstoneCards.put(hs, card);
            headstoneGrid.getChildren().add(card);
        }

        VBox epitaphCard = buildEpitaphBox();
        HBox.setHgrow(epitaphCard, Priority.ALWAYS);
        VBox previewView = preview.view();
        previewView.setPrefWidth(340);
        previewView.setMinWidth(Region.USE_PREF_SIZE);

        HBox previewRow = new HBox(18, previewView, epitaphCard);
        previewRow.setAlignment(Pos.TOP_LEFT);

        Label upHeading = new Label("2. Would You Like to Upsize? (Optional Add-Ons)");
        upHeading.getStyleClass().add("h3");
        Label upSub = UiControls.wrapLabel("Add floral arrangements, candles, lifetime lawn care, or a family bench.", "caption");

        FlowPane addOnGrid = new FlowPane(14, 14);
        addOnGrid.setAlignment(Pos.TOP_LEFT);
        for (AddOn addOn : Catalog.addOns()) {
            VBox card = buildAddOnCard(addOn);
            addOnCards.put(addOn, card);
            addOnGrid.getChildren().add(card);
        }

        VBox hsSection = UiControls.card(hsHeading, hsSub, headstoneGrid, new Separator(), previewRow);
        VBox upSection = UiControls.card(upHeading, upSub, addOnGrid);

        root = new VBox(18, hsSection, upSection);
        refreshSelectionStyles();
    }

    public VBox view() {
        return root;
    }

    public Headstone selectedHeadstone() {
        return selectedHeadstone;
    }

    public List<AddOn> selectedAddOns() {
        return new ArrayList<>(selectedAddOns);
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
        UiControls.setFieldError(epitaphArea, epitaphErr, null);
        try {
            Validator.validateEpitaph(epitaphArea.getText());
            return true;
        } catch (ValidationException ex) {
            UiControls.setFieldError(epitaphArea, epitaphErr, ex.getMessage());
            return false;
        }
    }

    public void reset() {
        selectedHeadstone = Headstone.GRANITE;
        selectedAddOns.clear();
        epitaphArea.clear();
        UiControls.setFieldError(epitaphArea, epitaphErr, null);
        refreshSelectionStyles();
        preview.update(selectedHeadstone, occupantPreviewName, "", plotReference);
        if (onChange != null) {
            onChange.run();
        }
    }

    private VBox buildHeadstoneCard(Headstone hs) {
        ProductCatalogUi.HeadstoneMeta meta = ProductCatalogUi.headstone(hs);
        Node art = ProductCatalogUi.headstoneVisual(hs, 212, 110, 12);
        Label badge = UiControls.badge(meta.badgeText(), "badge-gold");
        StackPane thumb = new StackPane(art, badge);
        StackPane.setAlignment(badge, Pos.TOP_LEFT);
        StackPane.setMargin(badge, new Insets(8));

        Label name = new Label(hs.displayName());
        name.getStyleClass().add("h3");
        Label price = new Label(hs.price().format());
        price.getStyleClass().addAll("body", "price-red");
        Label desc = UiControls.wrapLabel(meta.summary(), "caption");

        Label statePill = UiControls.badge("Tap to select", "badge-sample");
        headstoneStateLabels.put(hs, statePill);

        VBox card = new VBox(8, thumb, name, price, desc, UiControls.spacer(), statePill);
        card.getStyleClass().add("pos-card");
        card.setPrefWidth(240);
        card.setMaxWidth(240);
        card.setOnMouseClicked(e -> selectHeadstone(hs));
        return card;
    }

    private VBox buildAddOnCard(AddOn addOn) {
        ProductCatalogUi.AddOnMeta meta = ProductCatalogUi.addOn(addOn);
        Node art = ProductCatalogUi.addOnVisual(addOn, 212, 108, 12);

        Label name = UiControls.wrapLabel(addOn.displayName(), "field-label");
        Label realItem = UiControls.wrapLabel("Includes: " + meta.realItem(), "caption");
        realItem.setStyle("-fx-font-weight: bold; -fx-text-fill: -jb-sky-deep;");
        Label desc = UiControls.wrapLabel(meta.summary(), "caption");
        Label price = new Label("+" + addOn.price().format());
        price.getStyleClass().addAll("body", "price-red");

        Button toggleBtn = UiControls.secondaryButton("+ Add", () -> toggleAddOn(addOn));
        toggleBtn.getStyleClass().add("btn-compact");
        toggleBtn.setMaxWidth(Double.MAX_VALUE);
        addOnButtons.put(addOn, toggleBtn);

        VBox card = new VBox(6, art, name, realItem, desc, price, UiControls.spacer(), toggleBtn);
        card.getStyleClass().add("pos-card");
        card.setPrefWidth(240);
        card.setMaxWidth(240);
        card.setOnMouseClicked(e -> {
            if (e.getTarget() != toggleBtn) {
                toggleAddOn(addOn);
            }
        });
        return card;
    }

    private VBox buildEpitaphBox() {
        Label title = new Label("Personal Epitaph (Optional)");
        title.getStyleClass().add("field-label");
        epitaphCounter.getStyleClass().add("caption");
        HBox header = new HBox(10, title, UiControls.spacer(), epitaphCounter);
        header.setAlignment(Pos.CENTER_LEFT);

        epitaphArea.setPromptText("Type a short message to engrave (max 120 characters)...");
        epitaphArea.setWrapText(true);
        epitaphArea.setPrefHeight(108);
        epitaphArea.textProperty().addListener((obs, oldV, newV) -> {
            int len = newV == null ? 0 : newV.length();
            epitaphCounter.setText(len + " / " + Validator.MAX_EPITAPH_LENGTH);
            epitaphCounter.setStyle(len > Validator.MAX_EPITAPH_LENGTH
                    ? "-fx-text-fill: -jb-error; -fx-font-weight: bold;" : "");
            preview.update(selectedHeadstone, occupantPreviewName, newV, plotReference);
        });

        Label tip = UiControls.wrapLabel("Tip: Your message updates live on the headstone preview to the left.", "help");
        epitaphErr.getStyleClass().add("field-error");
        epitaphErr.setWrapText(true);
        epitaphErr.setMinHeight(Region.USE_PREF_SIZE);
        epitaphErr.setVisible(false);
        epitaphErr.setManaged(false);

        FlowPane ideas = new FlowPane(8, 8, UiControls.wrapLabel("Need an idea? Tap one:", "caption"));
        for (String idea : new String[]{"Forever in our hearts", "Checked out, never forgotten", "Gone but never forgotten"}) {
            Button chip = new Button(idea);
            chip.getStyleClass().add("idea-chip");
            chip.setOnAction(e -> epitaphArea.setText(idea));
            ideas.getChildren().add(chip);
        }

        VBox box = new VBox(8, header, epitaphArea, ideas, tip, epitaphErr);
        box.setAlignment(Pos.TOP_LEFT);
        return box;
    }

    private void selectHeadstone(Headstone hs) {
        selectedHeadstone = hs;
        refreshSelectionStyles();
        preview.update(selectedHeadstone, occupantPreviewName, epitaphArea.getText(), plotReference);
        if (onChange != null) {
            onChange.run();
        }
    }

    private void toggleAddOn(AddOn addOn) {
        if (!selectedAddOns.remove(addOn)) {
            selectedAddOns.add(addOn);
        }
        refreshSelectionStyles();
        if (onChange != null) {
            onChange.run();
        }
    }

    private void refreshSelectionStyles() {
        for (Map.Entry<Headstone, VBox> entry : headstoneCards.entrySet()) {
            boolean sel = entry.getKey() == selectedHeadstone;
            VBox card = entry.getValue();
            card.getStyleClass().remove("pos-card-selected");
            Label state = headstoneStateLabels.get(entry.getKey());
            if (sel) {
                card.getStyleClass().add("pos-card-selected");
                state.setText("Selected");
                state.getStyleClass().setAll("badge", "badge-sold-out");
            } else {
                state.setText("Tap to select");
                state.getStyleClass().setAll("badge", "badge-sample");
            }
        }
        for (Map.Entry<AddOn, VBox> entry : addOnCards.entrySet()) {
            boolean sel = selectedAddOns.contains(entry.getKey());
            VBox card = entry.getValue();
            Button btn = addOnButtons.get(entry.getKey());
            card.getStyleClass().remove("pos-card-selected");
            btn.getStyleClass().removeAll("btn-primary", "btn-secondary");
            if (sel) {
                card.getStyleClass().add("pos-card-selected");
                btn.setText("Added (Tap to remove)");
                btn.getStyleClass().add("btn-primary");
            } else {
                btn.setText("+ Add to Order");
                btn.getStyleClass().add("btn-secondary");
            }
        }
    }
}
