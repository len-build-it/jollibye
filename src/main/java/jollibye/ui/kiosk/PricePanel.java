package jollibye.ui.kiosk;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Catalog;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.Section;
import jollibye.ui.common.ProductCatalogUi;
import jollibye.ui.common.UiControls;

import java.util.List;

/**
 * Persistent Order Tray with section thumbnail, crisp itemized lines with right-aligned prices,
 * and a stacked non-truncating Estimated Total display.
 */
public final class PricePanel {
    private final VBox container;
    private final StackPane thumbHost = new StackPane();
    private final Label headerLabel = new Label("Your Order Tray");
    private final Label plotSummaryLabel = new Label();
    private final VBox linesBox = new VBox(8);
    private final Label totalValueLabel = new Label();
    private String lastSectionId = "";
    private boolean compactMode;

    public PricePanel() {
        headerLabel.setStyle("-fx-font-size: 21px; -fx-font-weight: 800; -fx-text-fill: -jb-ink;");
        plotSummaryLabel.getStyleClass().addAll("small", "muted");
        plotSummaryLabel.setWrapText(true);
        plotSummaryLabel.setMinHeight(Region.USE_PREF_SIZE);

        VBox titleCol = new VBox(2, headerLabel, plotSummaryLabel);
        titleCol.setAlignment(Pos.CENTER_LEFT);
        titleCol.setMinWidth(0);
        HBox.setHgrow(titleCol, Priority.ALWAYS);

        HBox headerRow = new HBox(12, thumbHost, titleCol);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label totalCaption = new Label("Estimated total");
        totalCaption.getStyleClass().addAll("small", "muted");
        totalValueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: 800; -fx-text-fill: -jb-red;");
        totalValueLabel.setMinWidth(Region.USE_PREF_SIZE);

        VBox totalBlock = new VBox(2, totalCaption, totalValueLabel);
        totalBlock.setAlignment(Pos.CENTER_LEFT);

        container = new VBox(12, headerRow, new Separator(), linesBox, new Separator(), totalBlock);
        container.getStyleClass().add("card");
        container.setStyle("-fx-padding: 20px;");
        container.setMinWidth(0);
        container.setMaxWidth(Double.MAX_VALUE);
    }

    public VBox view() {
        return container;
    }

    public void setCompact(boolean compact) {
        this.compactMode = compact;
        container.setSpacing(compact ? 8 : 12);
        container.setStyle(compact ? "-fx-padding: 16px;" : "-fx-padding: 22px;");
        totalValueLabel.setStyle("-fx-font-size: " + (compact ? "28px" : "34px")
                + "; -fx-font-weight: 800; -fx-text-fill: -jb-red;");
        linesBox.setSpacing(compact ? 6 : 9);
    }

    public Money update(Section section, String plotSummary, int plotCount, Headstone headstone, List<AddOn> addOns) {
        return update(section, plotSummary, plotCount, headstone, addOns, null);
    }

    public Money update(
            Section section, String plotSummary, int plotCount, Headstone headstone, List<AddOn> addOns, String pendingNote
    ) {
        if (section != null && !section.id().equals(lastSectionId)) {
            lastSectionId = section.id();
            Node art = ProductCatalogUi.sectionVisual(section.id(), 70, 54, 10);
            thumbHost.getChildren().setAll(art);
        }
        plotSummaryLabel.setText(plotSummary);
        linesBox.getChildren().clear();

        if (plotCount <= 0) {
            linesBox.getChildren().add(UiControls.wrapLabel("No plots selected", "small", "muted"));
            totalValueLabel.setText(Money.ZERO.format());
            return Money.ZERO;
        }

        boolean discount = plotCount >= Catalog.FAMILY_DISCOUNT_MIN_PLOTS;
        Money perPlotBase = discount
                ? section.basePrice().discountPercent(Catalog.FAMILY_DISCOUNT_PERCENT)
                : section.basePrice();

        addLine(section.name() + " x" + plotCount, section.basePrice().multiply(plotCount).format(), false);
        if (discount) {
            Money savings = Money.ofCentavos(
                    section.basePrice().multiply(plotCount).centavos() - perPlotBase.multiply(plotCount).centavos());
            addLine("Family Deal (10% off base)", "-" + savings.format(), true);
        }
        if (headstone != null) {
            addLine("Headstone: " + headstone.displayName() + (plotCount > 1 ? " x" + plotCount : ""),
                    headstone.price().multiply(plotCount).format(), false);
            if (addOns != null && !addOns.isEmpty()) {
                for (AddOn addOn : addOns) {
                    addLine("+ " + addOn.displayName() + (plotCount > 1 ? " x" + plotCount : ""),
                            addOn.price().multiply(plotCount).format(), false);
                }
            }
        } else if (pendingNote != null && !pendingNote.isBlank()) {
            Label note = UiControls.wrapLabel(pendingNote, "small", "muted");
            linesBox.getChildren().add(note);
        }

        Money perPlotTotal = headstone == null
                ? perPlotBase
                : Catalog.calculateBookingTotal(section.basePrice(), headstone, addOns, discount);
        Money grandTotal = perPlotTotal.multiply(plotCount);
        totalValueLabel.setText(grandTotal.format());
        return grandTotal;
    }

    private void addLine(String name, String price, boolean highlightSavings) {
        String fontCss = "-fx-font-size: " + (compactMode ? "14px;" : "16px;");
        Label left = UiControls.wrapLabel(name);
        left.setStyle(fontCss + " -fx-text-fill: -jb-ink;");
        left.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(left, Priority.ALWAYS);

        Label right = new Label(price);
        right.setMinWidth(Region.USE_PREF_SIZE);
        right.setAlignment(Pos.TOP_RIGHT);
        right.setStyle(fontCss + " -fx-font-weight: 700; -fx-text-fill: "
                + (highlightSavings ? "-jb-success;" : "-jb-ink;"));

        HBox row = new HBox(10, left, right);
        row.setAlignment(Pos.TOP_LEFT);
        linesBox.getChildren().add(row);
    }
}
