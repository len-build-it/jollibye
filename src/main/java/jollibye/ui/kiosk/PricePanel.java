package jollibye.ui.kiosk;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jollibye.domain.AddOn;
import jollibye.domain.Catalog;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.Section;
import jollibye.ui.common.UiControls;

import java.util.List;

/**
 * Reusable live order summary and running total panel for S05/S06 and S07 (ARCHITECTURE r5 modularity).
 */
public final class PricePanel {
    private final VBox container;
    private final Label headerLabel = new Label("Order Summary");
    private final Label plotSummaryLabel = new Label();
    private final VBox linesBox = new VBox(10);
    private final Label totalValueLabel = new Label();

    public PricePanel() {
        headerLabel.getStyleClass().add("h3");
        plotSummaryLabel.getStyleClass().addAll("small", "muted");
        plotSummaryLabel.setWrapText(true);

        Label totalCaption = new Label("Total");
        totalCaption.getStyleClass().add("h3");
        totalValueLabel.getStyleClass().add("h2");
        totalValueLabel.setStyle("-fx-text-fill: -jb-red;");

        HBox totalRow = new HBox(12, totalCaption, UiControls.spacer(), totalValueLabel);
        totalRow.setAlignment(Pos.CENTER_LEFT);

        container = UiControls.card(headerLabel, plotSummaryLabel, new Separator(), linesBox, new Separator(), totalRow);
        container.setPrefWidth(420);
        container.setMinWidth(380);
    }

    public VBox view() {
        return container;
    }

    public Money update(Section section, String plotSummary, int plotCount, Headstone headstone, List<AddOn> addOns) {
        plotSummaryLabel.setText(plotSummary);
        linesBox.getChildren().clear();

        boolean discount = plotCount >= Catalog.FAMILY_DISCOUNT_MIN_PLOTS;
        Money perPlotBase = discount
                ? section.basePrice().discountPercent(Catalog.FAMILY_DISCOUNT_PERCENT)
                : section.basePrice();

        addLine(section.name() + " x" + plotCount, section.basePrice().multiply(plotCount).format());
        if (discount) {
            Money savings = Money.ofCentavos(
                    section.basePrice().multiply(plotCount).centavos() - perPlotBase.multiply(plotCount).centavos());
            addLine("Family Deal 10% Base Discount", "-" + savings.format());
        }
        if (headstone != null) {
            addLine("Headstone: " + headstone.displayName() + " x" + plotCount,
                    headstone.price().multiply(plotCount).format());
        }
        if (addOns != null) {
            for (AddOn addOn : addOns) {
                addLine(addOn.displayName() + " x" + plotCount, addOn.price().multiply(plotCount).format());
            }
        }

        Money perPlotTotal = headstone == null
                ? perPlotBase
                : Catalog.calculateBookingTotal(section.basePrice(), headstone, addOns, discount);
        Money grandTotal = perPlotTotal.multiply(plotCount);
        totalValueLabel.setText(grandTotal.format());
        return grandTotal;
    }

    private void addLine(String name, String price) {
        Label left = new Label(name);
        left.getStyleClass().add("small");
        left.setWrapText(true);
        Label right = new Label(price);
        right.getStyleClass().add("small");
        right.setStyle("-fx-font-weight: bold;");
        HBox row = new HBox(12, left, UiControls.spacer(), right);
        row.setAlignment(Pos.CENTER_LEFT);
        linesBox.getChildren().add(row);
    }
}
