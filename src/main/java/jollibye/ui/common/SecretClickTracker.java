package jollibye.ui.common;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Pure click-window tracker for D-03: 5 clicks within 3 seconds triggers staff login.
 */
public final class SecretClickTracker {
    public static final int REQUIRED_CLICKS = 5;
    public static final long WINDOW_NANOS = 3_000_000_000L;

    private final Deque<Long> timestamps = new ArrayDeque<>();

    public boolean recordClick(long nowNanos) {
        timestamps.addLast(nowNanos);
        while (!timestamps.isEmpty() && nowNanos - timestamps.peekFirst() > WINDOW_NANOS) {
            timestamps.removeFirst();
        }
        if (timestamps.size() >= REQUIRED_CLICKS) {
            timestamps.clear();
            return true;
        }
        return false;
    }

    public void reset() {
        timestamps.clear();
    }
}
