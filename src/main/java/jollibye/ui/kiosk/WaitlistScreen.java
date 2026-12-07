package jollibye.ui.kiosk;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jollibye.domain.Section;
import jollibye.domain.ValidationException;
import jollibye.store.PersistenceException;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Images;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;
import jollibye.waitlist.WaitlistJoinResult;

import java.util.List;

/**
 * S10: Sold-out section waitlist join form and ticket confirmation screen (REQ-064, D-16).
 */
public final class WaitlistScreen {
    private WaitlistScreen() {
    }

    public static Parent build(Navigator nav, String preselectedSectionId) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("kiosk");
        root.setTop(UiControls.kioskTopBar("Join Waitlist", nav::back, nav::goHome, nav::recordLogoClick));

        List<Section> soldOut = nav.services().waitlist().soldOutSections();
        if (soldOut.isEmpty()) {
            VBox empty = UiControls.card(UiControls.emptyState(
                    "Good news - no section is sold out!",
                    "Every neighborhood currently has open plots. Browse the Plot Menu Board to book one right away."));
            Button browse = UiControls.primaryButton("Go to Plot Menu", nav::goPlotMenu);
            empty.getChildren().add(browse);
            empty.setAlignment(Pos.CENTER);
            empty.setMaxWidth(720);
            VBox center = new VBox(empty);
            center.setAlignment(Pos.CENTER);
            center.setPadding(new Insets(24));
            root.setCenter(UiControls.cleanScroll(center));
            return root;
        }

        ComboBox<Section> sectionBox = new ComboBox<>();
        sectionBox.getItems().addAll(soldOut);
        sectionBox.setMaxWidth(Double.MAX_VALUE);
        sectionBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Section s) {
                return s == null ? "" : s.name() + " (" + s.id() + ") - Sold Out";
            }

            @Override
            public Section fromString(String s) {
                return null;
            }
        });
        Section initial = soldOut.get(0);
        if (preselectedSectionId != null) {
            for (Section s : soldOut) {
                if (s.id().equals(preselectedSectionId)) {
                    initial = s;
                    break;
                }
            }
        }
        sectionBox.setValue(initial);

        VBox previewHost = new VBox();
        Runnable refreshPreview = () -> {
            Section s = sectionBox.getValue();
            if (s != null) {
                previewHost.getChildren().setAll(ProductCatalogUi.sectionVisual(s.id(), 640, 130, 14));
            }
        };
        sectionBox.setOnAction(e -> refreshPreview.run());
        refreshPreview.run();

        TextField nameField = new TextField();
        nameField.setPromptText("Full name");
        Label nameErr = new Label();

        TextField phoneField = new TextField();
        phoneField.setPromptText("0917 123 4567");
        UiControls.applyPhoneFormatter(phoneField);
        Label phoneErr = new Label();

        Label subtitle = UiControls.wrapLabel(Copy.WAITLIST_SUBTITLE, "body", "muted");

        Button clearBtn = UiControls.secondaryButton("Clear Fields", () -> {
            nameField.clear();
            phoneField.clear();
            UiControls.setFieldError(nameField, nameErr, null);
            UiControls.setFieldError(phoneField, phoneErr, null);
        });

        Button joinBtn = UiControls.primaryButton("Join Waitlist Queue", () -> {
            UiControls.setFieldError(nameField, nameErr, null);
            UiControls.setFieldError(phoneField, phoneErr, null);
            Section sec = sectionBox.getValue();
            try {
                WaitlistJoinResult res = nav.services().waitlist().join(
                        sec.id(), nameField.getText(), phoneField.getText());
                nav.notifier().showSuccess(Copy.waitlistJoinedBanner(res.entry().id(), res.positionInLine()));
                root.setCenter(UiControls.cleanScroll(confirmationCard(nav, sec, res)));
            } catch (ValidationException ex) {
                if ("customerName".equals(ex.field())) {
                    UiControls.setFieldError(nameField, nameErr, ex.getMessage());
                } else if ("contactNumber".equals(ex.field())) {
                    UiControls.setFieldError(phoneField, phoneErr, ex.getMessage());
                } else {
                    nav.notifier().showError("Could Not Join Waitlist", ex.getMessage());
                }
            } catch (PersistenceException ex) {
                nav.notifier().showError("Save Error", ex.getMessage());
            }
        });

        HBox actions = new HBox(16, clearBtn, UiControls.spacer(), joinBtn);
        VBox card = UiControls.card(
                previewHost,
                subtitle,
                UiControls.fieldGroup("Sold-Out Section", sectionBox, new Label(), null),
                UiControls.fieldGroup("Your Name", nameField, nameErr, null),
                UiControls.fieldGroup("Contact Number", phoneField, phoneErr, "11 digits starting with 09 (spaces allowed)."),
                actions
        );
        card.setMaxWidth(700);

        VBox center = new VBox(card);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(22, 36, 32, 36));
        root.setCenter(UiControls.cleanScroll(center));
        return root;
    }

    private static VBox confirmationCard(Navigator nav, Section section, WaitlistJoinResult result) {
        ImageView mascot = Images.view(Images.BYEBEE_CELEBRATE, 140);
        Label heading = new Label("You are in line!");
        heading.getStyleClass().add("h1");
        Label ticket = new Label(result.entry().id());
        ticket.getStyleClass().add("order-number");
        Label pos = UiControls.wrapLabel("Place in line: #" + result.positionInLine() + " for " + section.name(), "h3");
        pos.setAlignment(Pos.CENTER);
        Label contact = UiControls.wrapLabel("We will reach out to " + result.entry().customerName()
                + " at " + result.entry().contactNumber() + " as soon as a plot frees up.", "body", "muted");
        contact.setAlignment(Pos.CENTER);
        Button homeBtn = UiControls.primaryButton("Back to Home", nav::goHome);

        VBox card = UiControls.card(mascot, heading, ticket, pos, contact, homeBtn);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(760);
        VBox wrap = new VBox(card);
        wrap.setAlignment(Pos.TOP_CENTER);
        wrap.setPadding(new Insets(24, 36, 32, 36));
        return wrap;
    }
}
