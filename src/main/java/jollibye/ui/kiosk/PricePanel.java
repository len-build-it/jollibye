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
 * Persistent Jollibee-style Order Tray with section thumbnail, crisp itemized lines,
 * and a stacked non-truncating Grand Total display.
 */
public final class PricePanel {
    private final VBox container;
    private final StackPane thumbHost = new StackPane();
    private final Label headerLabel = new Label("Your Order Tray");
    private final Label plotSummaryLabel = new Label();
    private final VBox linesBox = new VBox(8);
    private final Label totalValueLabel = new Label();
    private String lastSectionId = "";

    public PricePanel() {
        headerLabel.getStyleClass().add("h3");
        plotSummaryLabel.getStyleClass().addAll("small", "muted");
        plotSummaryLabel.setWrapText(true);
        plotSummaryLabel.setMinHeight(Region.USE_PREF_SIZE);

        VBox titleCol = new VBox(2, headerLabel, plotSummaryLabel);
        titleCol.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleCol, Priority.ALWAYS);

        HBox headerRow = new HBox(12, thumbHost, titleCol);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label totalCaption = new Label("Estimated Total");
        totalCaption.getStyleClass().addAll("small", "muted");
        totalValueLabel.getStyleClass().addAll("h2", "price-red");
        totalValueLabel.setMinWidth(Region.USE_PREF_SIZE);

        VBox totalBlock = new VBox(2, totalCaption, totalValueLabel);
        totalBlock.setAlignment(Pos.CENTER_LEFT);

        container = UiControls.card(headerRow, new Separator(), linesBox, new Separator(), totalBlock);
        container.setPrefWidth(336);
        container.setMinWidth(308);
        container.setMaxWidth(360);
    }

    public VBox view() {
        return container;
    }

    public Money update(Section section, String plotSummary, int plotCount, Headstone headstone, List<AddOn> addOns) {
        if (section != null && !section.id().equals(lastSectionId)) {
            lastSectionId = section.id();
            Node art = ProductCatalogUi.sectionVisual(section.id(), 64, 48, 10);
            thumbHost.getChildren().setAll(art);
        }
        plotSummaryLabel.setText(plotSummary);
        linesBox.getChildren().clear();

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
        }
        if (addOns != null && !addOns.isEmpty()) {
            for (AddOn addOn : addOns) {
                addLine("+ " + addOn.displayName() + (plotCount > 1 ? " x" + plotCount : ""),
                        addOn.price().multiply(plotCount).format(), false);
            }
        } else {
            Label none = UiControls.wrapLabel("No add-ons selected yet.", "caption");
            linesBox.getChildren().add(none);
        }

        Money perPlotTotal = headstone == null
                ? perPlotBase
                : Catalog.calculateBookingTotal(section.basePrice(), headstone, addOns, discount);
        Money grandTotal = perPlotTotal.multiply(plotCount);
        totalValueLabel.setText(grandTotal.format());
        return grandTotal;
    }

    private void addLine(String name, String price, boolean highlightSavings) {
        Label left = UiControls.wrapLabel(name, "small");
        HBox.setHgrow(left, Priority.ALWAYS);
        Label right = new Label(price);
        right.getStyleClass().add("small");
        right.setMinWidth(Region.USE_PREF_SIZE);
        right.setStyle(highlightSavings
                ? "-fx-font-weight: bold; -fx-text-fill: -jb-success;"
                : "-fx-font-weight: bold; -fx-text-fill: -jb-ink;");
        HBox row = new HBox(10, left, right);
        row.setAlignment(Pos.TOP_LEFT);
        linesBox.getChildren().add(row);
    }
}
