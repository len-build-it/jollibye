package jollibye.checks;

import jollibye.ui.common.Copy;
import jollibye.ui.common.SecretClickTracker;

public final class UiCommonChecks implements Check {
    @Override
    public String name() {
        return "UiCommonChecks";
    }

    @Override
    public void run() {
        // D-03: 5 clicks within 3 seconds triggers; spread out over >3s does not
        SecretClickTracker tracker = new SecretClickTracker();
        long t0 = 1_000_000_000L;
        Assert.assertFalse(tracker.recordClick(t0), "Click 1");
        Assert.assertFalse(tracker.recordClick(t0 + 400_000_000L), "Click 2");
        Assert.assertFalse(tracker.recordClick(t0 + 800_000_000L), "Click 3");
        Assert.assertFalse(tracker.recordClick(t0 + 1_200_000_000L), "Click 4");
        Assert.assertTrue(tracker.recordClick(t0 + 2_500_000_000L), "Click 5 within 3s triggers");
        // Resets after trigger
        Assert.assertFalse(tracker.recordClick(t0 + 2_600_000_000L), "Resets after trigger");

        SecretClickTracker slow = new SecretClickTracker();
        for (int i = 0; i < 5; i++) {
            Assert.assertFalse(slow.recordClick(t0 + i * 1_000_000_000L), "5 clicks across 4s must not trigger");
        }

        // D-08 & REQ-056 copy checks
        Assert.assertEquals("Bida ang himlay.", Copy.SLOGAN, "Slogan D-08");
        Assert.assertEquals("A service to die for.", Copy.TAGLINE, "Tagline D-08");
        Assert.assertTrue(Copy.DISCLAIMER_FULL.toLowerCase().contains("student"), "Full disclaimer states student parody");
        Assert.assertTrue(Copy.DISCLAIMER_SHORT.toLowerCase().contains("parody"), "Short disclaimer states parody");
    }
}
