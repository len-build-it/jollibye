package jollibye.ui.staff;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Catalog;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.domain.ValidationException;
import jollibye.domain.WaitlistEntry;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * S17 & S25: Reusable Staff Booking Form for Add, Update, and Waitlist "Offer freed plot" prefill (D-15).
 */
public final class StaffBookingForm {
    private StaffBookingForm() {
    }

    public static Node forNew(Navigator nav, Runnable onDone) {
        return build(nav, null, null, null, onDone);
    }

    public static Node forEdit(Navigator nav, Booking existing, Runnable onDone) {
        return build(nav, existing, null, null, onDone);
    }

    public static Node forWaitlistOffer(Navigator nav, WaitlistEntry entry, String freedPlotId, Runnable onDone) {
        return build(nav, null, entry, freedPlotId, onDone);
    }

    private static Node build(
            Navigator nav, Booking existing, WaitlistEntry prefillWaitlist, String prefillPlotId, Runnable onDone
    ) {
        boolean isEdit = existing != null;
        String headingText = isEdit
                ? "Update Booking " + existing.id()
                : (prefillWaitlist != null
                ? "Offer Freed Plot " + prefillPlotId + " to " + prefillWaitlist.customerName()
                : "Add New Booking");

        Label heading = new Label(headingText);
        heading.getStyleClass().add("h2");

        ComboBox<String> plotBox = new ComboBox<>();
        plotBox.setMaxWidth(Double.MAX_VALUE);
        if (isEdit) {
            plotBox.getItems().add(existing.plotId());
            plotBox.setValue(existing.plotId());
            plotBox.setDisable(true);
        } else {
            for (Plot p : nav.services().state().plots()) {
                if (p.status() == PlotStatus.AVAILABLE && nav.services().state().findActiveBookingForPlot(p.id()) == null) {
                    plotBox.getItems().add(p.id());
                }
            }
            if (prefillPlotId != null && plotBox.getItems().contains(prefillPlotId)) {
                plotBox.setValue(prefillPlotId);
            } else if (!plotBox.getItems().isEmpty()) {
                plotBox.setValue(plotBox.getItems().get(0));
            }
        }
        Label plotErr = new Label();

        TextField buyerField = new TextField();
        Label buyerErr = new Label();
        TextField contactField = new TextField();
        UiControls.applyPhoneFormatter(contactField);
        Label contactErr = new Label();
        TextField occupantField = new TextField();
        Label occupantErr = new Label();

        ComboBox<Headstone> headstoneBox = new ComboBox<>();
        headstoneBox.getItems().addAll(Catalog.headstones());
        headstoneBox.setValue(Headstone.GRANITE);
        Label hsErr = new Label();

        ComboBox<BookingStatus> statusBox = new ComboBox<>();
        if (isEdit) {
            statusBox.getItems().add(existing.status());
            for (BookingStatus candidate : BookingStatus.values()) {
                if (existing.status().canTransitionTo(candidate)) {
                    statusBox.getItems().add(candidate);
                }
            }
            statusBox.setValue(existing.status());
        } else if (prefillWaitlist != null) {
            statusBox.getItems().add(BookingStatus.PENDING);
            statusBox.setValue(BookingStatus.PENDING);
        } else {
            statusBox.getItems().addAll(BookingStatus.PENDING, BookingStatus.APPROVED, BookingStatus.OCCUPIED);
            statusBox.setValue(BookingStatus.PENDING);
        }
        Label statusErr = new Label();

        TextArea epitaphArea = new TextArea();
        epitaphArea.setPrefHeight(90);
        Label epitaphErr = new Label();

        FlowPane addOnPane = new FlowPane(16, 10);
        Map<AddOn, CheckBox> addOnChecks = new LinkedHashMap<>();
        for (AddOn addOn : Catalog.addOns()) {
            CheckBox cb = new CheckBox(addOn.displayName() + " (" + addOn.price().format() + ")");
            addOnChecks.put(addOn, cb);
            addOnPane.getChildren().add(cb);
        }

        if (isEdit) {
            buyerField.setText(existing.buyerName());
            contactField.setText(existing.contactNumber());
            occupantField.setText(existing.occupantName());
            headstoneBox.setValue(existing.headstone());
            epitaphArea.setText(existing.epitaph());
            for (AddOn a : existing.addOns()) {
                CheckBox cb = addOnChecks.get(a);
                if (cb != null) {
                    cb.setSelected(true);
                }
            }
        } else if (prefillWaitlist != null) {
            buyerField.setText(prefillWaitlist.customerName());
            contactField.setText(prefillWaitlist.contactNumber());
            occupantField.setText("To be determined");
        }

        Label totalLabel = new Label();
        totalLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: 800; -fx-text-fill: -jb-red;");

        Runnable refreshTotal = () -> {
            String pid = plotBox.getValue();
            Plot plot = pid == null ? null : nav.services().state().findPlot(pid);
            Section sec = plot == null ? null : nav.services().state().findSection(plot.sectionId());
            if (sec != null && headstoneBox.getValue() != null) {
                List<AddOn> chosen = selectedAddOns(addOnChecks);
                Money calc = Catalog.calculateBookingTotal(sec.basePrice(), headstoneBox.getValue(), chosen, false);
                totalLabel.setText("Calculated Total: " + calc.format());
            } else {
                totalLabel.setText("Calculated Total: -");
            }
        };
        plotBox.setOnAction(e -> refreshTotal.run());
        headstoneBox.setOnAction(e -> refreshTotal.run());
        for (CheckBox cb : addOnChecks.values()) {
            cb.setOnAction(e -> refreshTotal.run());
        }
        refreshTotal.run();

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> {
            buyerField.clear();
            contactField.clear();
            occupantField.clear();
            epitaphArea.clear();
            headstoneBox.setValue(Headstone.GRANITE);
            for (CheckBox cb : addOnChecks.values()) {
                cb.setSelected(false);
            }
            UiControls.setFieldError(buyerField, buyerErr, null);
            UiControls.setFieldError(contactField, contactErr, null);
            UiControls.setFieldError(occupantField, occupantErr, null);
            UiControls.setFieldError(epitaphArea, epitaphErr, null);
            UiControls.setFieldError(plotBox, plotErr, null);
            UiControls.setFieldError(statusBox, statusErr, null);
            refreshTotal.run();
        });

        Button saveBtn = UiControls.primaryButton(isEdit ? "Save Changes" : "Save Booking", () -> {
            UiControls.setFieldError(buyerField, buyerErr, null);
            UiControls.setFieldError(contactField, contactErr, null);
            UiControls.setFieldError(occupantField, occupantErr, null);
            UiControls.setFieldError(epitaphArea, epitaphErr, null);
            UiControls.setFieldError(plotBox, plotErr, null);
            UiControls.setFieldError(statusBox, statusErr, null);
            try {
                List<AddOn> chosen = selectedAddOns(addOnChecks);
                Booking saved;
                if (isEdit) {
                    saved = nav.services().records().updateBooking(
                            existing.id(), buyerField.getText(), contactField.getText(), occupantField.getText(),
                            headstoneBox.getValue(), epitaphArea.getText(), chosen, statusBox.getValue());
                } else {
                    saved = nav.services().records().addBooking(
                            plotBox.getValue(), buyerField.getText(), contactField.getText(), occupantField.getText(),
                            headstoneBox.getValue(), epitaphArea.getText(), chosen, statusBox.getValue());
                }
                onDone.run();
                nav.notifier().showSuccess(Copy.bookingSavedBanner(saved.id()));
            } catch (ValidationException ex) {
                switch (ex.field()) {
                    case "plotId" -> UiControls.setFieldError(plotBox, plotErr, ex.getMessage());
                    case "buyerName" -> UiControls.setFieldError(buyerField, buyerErr, ex.getMessage());
                    case "contactNumber" -> UiControls.setFieldError(contactField, contactErr, ex.getMessage());
                    case "occupantName" -> UiControls.setFieldError(occupantField, occupantErr, ex.getMessage());
                    case "headstone" -> UiControls.setFieldError(headstoneBox, hsErr, ex.getMessage());
                    case "epitaph" -> UiControls.setFieldError(epitaphArea, epitaphErr, ex.getMessage());
                    case "status" -> UiControls.setFieldError(statusBox, statusErr, ex.getMessage());
                    default -> nav.notifier().showError("Validation Error", ex.getMessage());
                }
            } catch (PersistenceException ex) {
                nav.notifier().showError("Save Failed", ex.getMessage());
            }
        });

        Button cancelBtn = UiControls.secondaryButton("Back to Bookings", onDone);
        FlowPane actions = new FlowPane(12, 10, cancelBtn, clearBtn, totalLabel, saveBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        GridPane fieldsGrid = new GridPane();
        fieldsGrid.setHgap(16);
        fieldsGrid.setVgap(12);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        fieldsGrid.getColumnConstraints().addAll(c1, c2);

        statusBox.setMaxWidth(Double.MAX_VALUE);
        headstoneBox.setMaxWidth(Double.MAX_VALUE);
        fieldsGrid.add(UiControls.fieldGroup("Plot", plotBox, plotErr, null), 0, 0);
        fieldsGrid.add(UiControls.fieldGroup("Status", statusBox, statusErr, null), 1, 0);
        fieldsGrid.add(UiControls.fieldGroup("Buyer Name", buyerField, buyerErr, null), 0, 1);
        fieldsGrid.add(UiControls.fieldGroup("Contact Number (09XXXXXXXXX)", contactField, contactErr, null), 1, 1);
        fieldsGrid.add(UiControls.fieldGroup("Occupant Name", occupantField, occupantErr, null), 0, 2);
        fieldsGrid.add(UiControls.fieldGroup("Headstone Material", headstoneBox, hsErr, null), 1, 2);

        Label addOnsLabel = new Label("Add-Ons");
        addOnsLabel.getStyleClass().add("field-label");

        VBox formCard = UiControls.staffCard(
                heading, fieldsGrid,
                UiControls.fieldGroup("Epitaph (optional, max 120 chars)", epitaphArea, epitaphErr, null),
                new VBox(6, addOnsLabel, addOnPane),
                actions
        );
        VBox wrap = new VBox(formCard);
        wrap.setPadding(new Insets(20, 24, 28, 24));

        return UiControls.cleanScroll(wrap);
    }

    private static List<AddOn> selectedAddOns(Map<AddOn, CheckBox> map) {
        List<AddOn> list = new ArrayList<>();
        for (Map.Entry<AddOn, CheckBox> e : map.entrySet()) {
            if (e.getValue().isSelected()) {
                list.add(e.getKey());
            }
        }
        return list;
    }
}
