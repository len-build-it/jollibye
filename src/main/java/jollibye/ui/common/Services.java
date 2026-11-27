package jollibye.ui.common;

import jollibye.activity.ActivityService;
import jollibye.analytics.AnalyticsService;
import jollibye.auth.AuthService;
import jollibye.booking.ApprovalService;
import jollibye.booking.BookingService;
import jollibye.persistence.SqlExporter;
import jollibye.records.RecordsService;
import jollibye.store.CemeteryState;
import jollibye.store.LoadReport;
import jollibye.waitlist.WaitlistService;

public record Services(
        CemeteryState state,
        BookingService booking,
        ApprovalService approval,
        RecordsService records,
        WaitlistService waitlist,
        ActivityService activity,
        AnalyticsService analytics,
        AuthService auth,
        LoadReport loadReport,
        SqlExporter sqlExporter,
        Runnable saveOnExit
) {
}
