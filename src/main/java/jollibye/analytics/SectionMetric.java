package jollibye.analytics;

import jollibye.domain.Money;

public record SectionMetric(
        String sectionId,
        String sectionName,
        int totalPlots,
        int availablePlots,
        int reservedPlots,
        int occupiedPlots,
        int bookingsCount,
        Money revenue
) {
    public int usedPlots() {
        return reservedPlots + occupiedPlots;
    }
}
