package jollibye.ui.staff;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import jollibye.analytics.AddOnMetric;
import jollibye.analytics.DashboardMetrics;
import jollibye.analytics.SectionMetric;
import jollibye.ui.common.Copy;
import jollibye.ui.common.Navigator;
import jollibye.ui.common.UiControls;

/**
 * S13: Staff analytics dashboard with KPI cards, joke metrics, and pie, bar, and line charts (REQ-070, D-18).
 */
public final class DashboardView {
    private DashboardView() {
    }

    public static Node build(Navigator nav) {
        DashboardMetrics m = nav.services().analytics().compute();

        Label heading = new Label("Business Analytics Dashboard");
        heading.getStyleClass().add("h2");
        Label subtitle = new Label("Live numbers from current records. Revenue counts approved and occupied bookings.");
        subtitle.getStyleClass().add("caption");

        int used = m.reservedPlots() + m.occupiedPlots();
        java.util.List<VBox> kpiCards = java.util.List.of(
                kpiCard("Confirmed Revenue", m.totalRevenue().format(), "Approved & Occupied bookings", "-jb-red"),
                kpiCard("Plot Occupancy", used + " / " + m.totalPlots(),
                        m.availablePlots() + " open, " + m.reservedPlots() + " reserved, " + m.occupiedPlots() + " occupied", "-jb-sky-deep"),
                kpiCard("Pending Approvals", Integer.toString(m.pendingCount()), "Waiting in FIFO approval queue", "-jb-pending-text"),
                kpiCard("Waitlist Queue", Integer.toString(m.waitlistCount()), "Waiting for sold-out sections", "-jb-ink"),
                kpiCard(Copy.JOKE_RETENTION_LABEL, m.customerRetentionPercent() + "%", Copy.JOKE_RETENTION_NOTE, "-jb-success"),
                kpiCard(Copy.JOKE_COMPLAINTS_LABEL, Integer.toString(m.zeroComplaintsCount()), Copy.JOKE_COMPLAINTS_NOTE, "-jb-success")
        );

        GridPane kpis = new GridPane();
        kpis.setHgap(16);
        kpis.setVgap(16);
        kpis.setMaxWidth(Double.MAX_VALUE);
        int[] lastCols = {0};
        java.util.function.IntConsumer layoutKpis = cols -> {
            if (cols == lastCols[0]) {
                return;
            }
            lastCols[0] = cols;
            kpis.getChildren().clear();
            kpis.getColumnConstraints().clear();
            for (int c = 0; c < cols; c++) {
                ColumnConstraints cc = new ColumnConstraints();
                cc.setPercentWidth(100.0 / cols);
                cc.setHgrow(Priority.ALWAYS);
                cc.setFillWidth(true);
                kpis.getColumnConstraints().add(cc);
            }
            for (int i = 0; i < kpiCards.size(); i++) {
                kpis.add(kpiCards.get(i), i % cols, i / cols);
            }
        };
        layoutKpis.accept(3);

        VBox pieCard = UiControls.staffCard(sectionHeading("Occupancy Breakdown"), buildOccupancyPie(m));
        VBox barCard = UiControls.staffCard(sectionHeading("Sales by Section (Pesos)"), buildSectionBar(m));
        pieCard.setMinWidth(0);
        barCard.setMinWidth(0);
        HBox.setHgrow(pieCard, Priority.ALWAYS);
        HBox.setHgrow(barCard, Priority.ALWAYS);
        HBox chartRow1 = new HBox(16, pieCard, barCard);

        VBox lineCard = UiControls.staffCard(sectionHeading("Daily Confirmed Revenue Trend"), buildRevenueLine(m));
        VBox addOnCard = UiControls.staffCard(sectionHeading("Popular Add-On Upsells"), buildAddOnList(m));
        lineCard.setMinWidth(0);
        HBox.setHgrow(lineCard, Priority.ALWAYS);
        addOnCard.setPrefWidth(320);
        addOnCard.setMinWidth(280);
        HBox chartRow2 = new HBox(16, lineCard, addOnCard);

        VBox content = new VBox(18, new VBox(4, heading, subtitle), kpis, chartRow1, chartRow2, buildSqlExportCard(nav));
        content.setPadding(new Insets(20, 24, 28, 24));
        content.widthProperty().addListener((obs, o, w) -> {
            if (w.doubleValue() > 0) {
                layoutKpis.accept(w.doubleValue() >= 1300 ? 6 : 3);
            }
        });

        return UiControls.cleanScroll(content);
    }

    private static VBox kpiCard(String title, String value, String note, String colorToken) {
        Label t = new Label(title);
        t.getStyleClass().add("caption");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 22px; -fx-font-weight: 800; -fx-text-fill: " + colorToken + ";");
        Label n = new Label(note);
        n.getStyleClass().add("caption");
        n.setWrapText(true);
        VBox card = UiControls.staffCard(t, v, n);
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Double.MAX_VALUE);
        card.setMinHeight(112);
        return card;
    }

    private static Label sectionHeading(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: -jb-ink;");
        return l;
    }

    private static PieChart buildOccupancyPie(DashboardMetrics m) {
        PieChart chart = new PieChart(FXCollections.observableArrayList(
                new PieChart.Data("Available (" + m.availablePlots() + ")", m.availablePlots()),
                new PieChart.Data("Reserved (" + m.reservedPlots() + ")", m.reservedPlots()),
                new PieChart.Data("Occupied (" + m.occupiedPlots() + ")", m.occupiedPlots())
        ));
        chart.setLabelsVisible(true);
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        chart.setPrefHeight(290);
        return chart;
    }

    private static BarChart<String, Number> buildSectionBar(DashboardMetrics m) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setTickLabelRotation(0);
        yAxis.setLabel("Pesos");
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(290);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (SectionMetric sm : m.sectionMetrics()) {
            long pesos = sm.revenue().centavos() / 100L;
            String label = sm.sectionId() + " (" + sm.bookingsCount() + ")";
            series.getData().add(new XYChart.Data<>(label, pesos));
        }
        chart.getData().add(series);
        return chart;
    }

    private static LineChart<String, Number> buildRevenueLine(DashboardMetrics m) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Pesos");
        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(270);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (int i = 0; i < m.dailyRevenueLabels().size(); i++) {
            long pesos = m.dailyRevenueValues().get(i).centavos() / 100L;
            String dateLabel = m.dailyRevenueLabels().get(i);
            String shortDate = dateLabel.length() >= 10 ? dateLabel.substring(5) : dateLabel;
            series.getData().add(new XYChart.Data<>(shortDate, pesos));
        }
        chart.getData().add(series);
        return chart;
    }

    private static VBox buildAddOnList(DashboardMetrics m) {
        VBox box = new VBox(10);
        for (AddOnMetric item : m.addOnPopularity()) {
            Label name = new Label(item.addOn().displayName() + " (" + item.addOn().description() + ")");
            name.setWrapText(true);
            Label count = UiControls.badge(item.count() + " orders", "badge-sample");
            HBox row = new HBox(10, name, UiControls.spacer(), count);
            row.setAlignment(Pos.CENTER_LEFT);
            box.getChildren().add(row);
        }
        return box;
    }

    private static VBox buildSqlExportCard(Navigator nav) {
        Label heading = sectionHeading("SQL Database Export");
        Label pathLabel = UiControls.wrapLabel("backend/jollibye_data.sql", "caption");
        Label statusLabel = UiControls.wrapLabel(
                "backend/jollibye_data.sql is refreshed when the app starts and closes, or with the button below. "
                + "Open it in any SQL client or text editor to inspect live INSERT statements "
                + "matching the schema in backend/schema.sql.",
                "caption", "muted");
        Button exportBtn = UiControls.secondaryButton("Re-export SQL Now", () -> {
            nav.services().exportSql().run();
            nav.notifier().showSuccess("SQL exported to backend/jollibye_data.sql");
        });
        return UiControls.staffCard(heading, pathLabel, statusLabel, exportBtn);
    }
}
