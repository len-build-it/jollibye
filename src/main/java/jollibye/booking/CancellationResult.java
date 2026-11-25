package jollibye.booking;

import jollibye.domain.Booking;

public record CancellationResult(
        Booking booking,
        String sectionId,
        String freedPlotId,
        boolean waitlistWaiting
) {
}
