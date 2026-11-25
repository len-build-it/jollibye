package jollibye.ui.kiosk;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Catalog;
import jollibye.domain.Headstone;
import jollibye.domain.ValidationException;
import jollibye.domain.Validator;
import jollibye.ui.common.UiControls;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reusable booking customization form for S05/S06 and S07 with live epitaph counter and inline errors (REQ-062).
 */
public final class CustomizationForm {
    private final VBox root;
    private final TextField buyerField = new TextField();
    private final Label buyerErr = new Label();
    private final TextField contactField = new TextField();
    private final Label contactErr = new Label();
    private final TextField occupantField = new TextField();
    private final Label occupantErr = new Label();
    private final ToggleGroup headstoneGroup = new ToggleGroup();
    private final Map<Headstone, ToggleButton> headstoneButtons = new LinkedHashMap<>();
    private final Label headstoneErr = new Label();
    private final TextArea epitaphArea = new TextArea();
    private final Label epitaphCounter = new Label("0 / " + Validator.MAX_EPITAPH_LENGTH);
    private final Label epitaphErr = new Label();
    private final Map<AddOn, ToggleButton> addOnButtons = new LinkedHashMap<>();

    public CustomizationForm(boolean multiOccupantMode, Runnable onChange) {
        buyerField.setPromptText("e.g., Ana Dela Cruz");
        contactField.setPromptText("0917 123 4567");
        occupantField.setPromptText(multiOccupantMode
                ? "Optional: comma-separated names (blank defaults to 'To be determined')"
                : "Full name, or tap 'To be determined'");

        Button tbdBtn = UiControls.secondaryButton("To be determined", () -> occupantField.setText("To be determined"));
        tbdBtn.setStyle("-fx-min-height: 44px; -fx-font-size: 16px; -fx-padding: 0 18px;");
        HBox occRow = new HBox(12, occupantField, tbdBtn);
        occRow.setAlignment(Pos.CENTER_LEFT);
        occupantField.setPrefWidth(460);

        FlowPane headstonePane = new FlowPane(12, 12);
        for (Headstone hs : Catalog.headstones()) {
            ToggleButton chip = new ToggleButton(hs.displayName() + "  (" + hs.price().format() + ")");
            chip.getStyleClass().add("chip");
            chip.setToggleGroup(headstoneGroup);
            chip.setOnAction(e -> onChange.run());
            headstoneButtons.put(hs, chip);
            headstonePane.getChildren().add(chip);
        }
        headstoneButtons.get(Headstone.GRANITE).setSelected(true);

        epitaphArea.setPromptText("Optional short message on the headstone (max 120 characters)");
        epitaphArea.setWrapText(true);
        epitaphArea.textProperty().addListener((obs, oldV, newV) -> {
            int len = newV == null ? 0 : newV.length();
            epitaphCounter.setText(len + " / " + Validator.MAX_EPITAPH_LENGTH);
            epitaphCounter.setStyle(len > Validator.MAX_EPITAPH_LENGTH ? "-fx-text-fill: -jb-error; -fx-font-weight: bold;" : "");
        });

        FlowPane addOnPane = new FlowPane(12, 12);
        for (AddOn addOn : Catalog.addOns()) {
            ToggleButton chip = new ToggleButton(addOn.displayName() + " - " + addOn.description() + " (" + addOn.price().format() + ")");
            chip.getStyleClass().add("chip");
            chip.setOnAction(e -> onChange.run());
            addOnButtons.put(addOn, chip);
            addOnPane.getChildren().add(chip);
        }

        Label hsTitle = new Label("Headstone Material (required)");
        hsTitle.getStyleClass().add("field-label");
        headstoneErr.getStyleClass().add("field-error");
        headstoneErr.setVisible(false);
        headstoneErr.setManaged(false);

        Label addOnTitle = new Label("Upsize Your Order - Optional Add-Ons");
        addOnTitle.getStyleClass().add("field-label");

        Label epTitle = new Label("Epitaph (optional)");
        epTitle.getStyleClass().add("field-label");
        HBox epHeader = new HBox(12, epTitle, UiControls.spacer(), epitaphCounter);
        epHeader.setAlignment(Pos.CENTER_LEFT);
        epitaphErr.getStyleClass().add("field-error");
        epitaphErr.setVisible(false);
        epitaphErr.setManaged(false);

        Label occTitle = new Label(multiOccupantMode ? "Occupant Names (optional)" : "Occupant Name");
        occTitle.getStyleClass().add("field-label");
        occupantErr.getStyleClass().add("field-error");
        occupantErr.setVisible(false);
        occupantErr.setManaged(false);

        root = new VBox(20,
                UiControls.fieldGroup("Buyer Name", buyerField, buyerErr, "Person placing the order."),
                UiControls.fieldGroup("Contact Number", contactField, contactErr, "11 digits starting with 09 (spaces allowed)."),
                new VBox(6, occTitle, occRow, occupantErr),
                new VBox(8, hsTitle, headstonePane, headstoneErr),
                new VBox(6, epHeader, epitaphArea, epitaphErr),
                new VBox(8, addOnTitle, addOnPane)
        );
    }

    public VBox view() {
        return root;
    }

    public Headstone selectedHeadstone() {
        for (Map.Entry<Headstone, ToggleButton> entry : headstoneButtons.entrySet()) {
            if (entry.getValue().isSelected()) {
                return entry.getKey();
            }
        }
        return null;
    }

    public List<AddOn> selectedAddOns() {
        List<AddOn> list = new ArrayList<>();
        for (Map.Entry<AddOn, ToggleButton> entry : addOnButtons.entrySet()) {
            if (entry.getValue().isSelected()) {
                list.add(entry.getKey());
            }
        }
        return list;
    }

    public String buyerName() {
        return buyerField.getText();
    }

    public String contactNumber() {
        return contactField.getText();
    }

    public String occupantText() {
        return occupantField.getText();
    }

    public String epitaph() {
        return epitaphArea.getText();
    }

    public void clearFields(Runnable onChange) {
        buyerField.clear();
        contactField.clear();
        occupantField.clear();
        epitaphArea.clear();
        headstoneButtons.get(Headstone.GRANITE).setSelected(true);
        for (ToggleButton btn : addOnButtons.values()) {
            btn.setSelected(false);
        }
        clearErrors();
        onChange.run();
    }

    public void clearErrors() {
        UiControls.setFieldError(buyerField, buyerErr, null);
        UiControls.setFieldError(contactField, contactErr, null);
        UiControls.setFieldError(occupantField, occupantErr, null);
        UiControls.setFieldError(epitaphArea, epitaphErr, null);
        headstoneErr.setVisible(false);
        headstoneErr.setManaged(false);
    }

    public boolean validateAll(boolean requireOccupant) {
        clearErrors();
        boolean valid = true;
        try {
            Validator.requireText("buyerName", buyerField.getText());
        } catch (ValidationException ex) {
            UiControls.setFieldError(buyerField, buyerErr, ex.getMessage());
            valid = false;
        }
        try {
            Validator.normalizePhone("contactNumber", contactField.getText());
        } catch (ValidationException ex) {
            UiControls.setFieldError(contactField, contactErr, ex.getMessage());
            valid = false;
        }
        if (requireOccupant) {
            try {
                Validator.requireText("occupantName", occupantField.getText());
            } catch (ValidationException ex) {
                UiControls.setFieldError(occupantField, occupantErr, ex.getMessage());
                valid = false;
            }
        } else if (!occupantField.getText().isBlank()) {
            try {
                Validator.checkSafeText("occupantName", occupantField.getText());
            } catch (ValidationException ex) {
                UiControls.setFieldError(occupantField, occupantErr, ex.getMessage());
                valid = false;
            }
        }
        if (selectedHeadstone() == null) {
            headstoneErr.setText("Please pick a headstone material.");
            headstoneErr.setVisible(true);
            headstoneErr.setManaged(true);
            valid = false;
        }
        try {
            Validator.validateEpitaph(epitaphArea.getText());
        } catch (ValidationException ex) {
            UiControls.setFieldError(epitaphArea, epitaphErr, ex.getMessage());
            valid = false;
        }
        return valid;
    }
}
