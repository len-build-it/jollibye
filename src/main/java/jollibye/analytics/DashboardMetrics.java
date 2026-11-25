package jollibye.analytics;

import jollibye.domain.Money;

import java.util.List;

public record DashboardMetrics(
        Money totalRevenue,
        int totalPlots,
        int availablePlots,
        int reservedPlots,
        int occupiedPlots,
        int pendingCount,
        int waitlistCount,
        int totalBookings,
        List<SectionMetric> sectionMetrics,
        List<AddOnMetric> addOnPopularity,
        List<String> dailyRevenueLabels,
        List<Money> dailyRevenueValues,
        int customerRetentionPercent,
        int zeroComplaintsCount
) {
}
