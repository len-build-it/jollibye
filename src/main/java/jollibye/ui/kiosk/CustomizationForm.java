package jollibye.ui.kiosk;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import jollibye.domain.ValidationException;
import jollibye.domain.Validator;
import jollibye.ui.common.UiControls;

import java.util.function.Consumer;

/**
 * Step 2 (Guest & Occupant Details): Clean, scannable buyer and occupant input form
 * with inline validation and live occupant-name callback for the HeadstonePreview.
 */
public final class CustomizationForm {
    private final VBox root;
    private final TextField buyerField = new TextField();
    private final Label buyerErr = new Label();
    private final TextField contactField = new TextField();
    private final Label contactErr = new Label();
    private final TextField occupantField = new TextField();
    private final Label occupantErr = new Label();

    public CustomizationForm(boolean multiOccupantMode, Consumer<String> onOccupantChange) {
        Label heading = new Label(multiOccupantMode ? "Family Contact & Occupant Details" : "Guest & Occupant Details");
        heading.getStyleClass().add("h3");
        Label subtitle = UiControls.wrapLabel(
                "Tell us who is placing the order and who the resting spot is reserved for.", "caption");

        buyerField.setPromptText("e.g., Ana Dela Cruz");
        contactField.setPromptText("0917 123 4567");
        UiControls.applyPhoneFormatter(contactField);
        occupantField.setPromptText(multiOccupantMode
                ? "Optional: comma-separated names (blank defaults to 'To be determined')"
                : "Full name, or tap 'To be determined'");

        HBox.setHgrow(occupantField, Priority.ALWAYS);
        Button tbdBtn = UiControls.secondaryButton("To be determined", () -> occupantField.setText("To be determined"));
        tbdBtn.setMinWidth(Region.USE_PREF_SIZE);

        HBox occRow = new HBox(10, occupantField, tbdBtn);
        occRow.setAlignment(Pos.CENTER_LEFT);

        if (onOccupantChange != null) {
            occupantField.textProperty().addListener((obs, o, n) -> onOccupantChange.accept(n));
        }

        Label occTitle = new Label(multiOccupantMode ? "Occupant Names (optional)" : "Occupant Name (required)");
        occTitle.getStyleClass().add("field-label");
        Label occHelp = UiControls.wrapLabel(multiOccupantMode
                ? "Leave blank or separate names with commas. Any empty slot defaults to 'To be determined'."
                : "Buying in advance? Tap 'To be determined'.", "help");
        occupantErr.getStyleClass().add("field-error");
        occupantErr.setWrapText(true);
        occupantErr.setMinHeight(Region.USE_PREF_SIZE);
        occupantErr.setVisible(false);
        occupantErr.setManaged(false);

        root = UiControls.card(
                heading,
                subtitle,
                UiControls.fieldGroup("Buyer Name (required)", buyerField, buyerErr, "Person placing the order."),
                UiControls.fieldGroup("Contact Number (required)", contactField, contactErr, "11 digits starting with 09 (spaces allowed)."),
                new VBox(5, occTitle, occRow, occHelp, occupantErr)
        );
        root.setMinWidth(0);
        root.setMaxWidth(760);
    }

    public VBox view() {
        return root;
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

    public void clearFields() {
        buyerField.clear();
        contactField.clear();
        occupantField.clear();
        clearErrors();
    }

    public void clearErrors() {
        UiControls.setFieldError(buyerField, buyerErr, null);
        UiControls.setFieldError(contactField, contactErr, null);
        UiControls.setFieldError(occupantField, occupantErr, null);
    }

    public void setOccupantError(String message) {
        UiControls.setFieldError(occupantField, occupantErr, message);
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
        return valid;
    }
}
