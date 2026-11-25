package jollibye.checks;

import jollibye.analytics.AnalyticsService;
import jollibye.analytics.DashboardMetrics;
import jollibye.domain.Money;
import jollibye.store.CemeteryState;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

public final class AnalyticsServiceChecks implements Check {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T02:50:00Z"), ZoneOffset.ofHours(8));

    @Override
    public String name() {
        return "AnalyticsServiceChecks";
    }

    @Override
    public void run() {
        InMemoryDataStore store = new InMemoryDataStore();
        CemeteryState state = new CemeteryState();
        store.load(state);
        AnalyticsService service = new AnalyticsService(state, store, FIXED_CLOCK);

        DashboardMetrics metrics = service.compute();
        Assert.assertTrue(metrics.totalRevenue().compareTo(Money.ZERO) > 0, "Revenue from Approved/Occupied > 0");
        Assert.assertEquals(176, metrics.totalPlots(), "Total plots 176");
        Assert.assertEquals(176, metrics.availablePlots() + metrics.reservedPlots() + metrics.occupiedPlots(), "Status counts sum to 176");
        Assert.assertEquals(3, metrics.pendingCount(), "3 pending bookings");
        Assert.assertEquals(2, metrics.waitlistCount(), "2 waitlist entries");
        Assert.assertEquals(5, metrics.sectionMetrics().size(), "5 section metrics");
        Assert.assertEquals(5, metrics.addOnPopularity().size(), "5 add-on metrics");
        Assert.assertFalse(metrics.dailyRevenueLabels().isEmpty(), "Daily revenue series populated");
        Assert.assertEquals(100, metrics.customerRetentionPercent(), "100% retention joke metric");
        Assert.assertEquals(0, metrics.zeroComplaintsCount(), "0 complaints joke metric");
    }
}
