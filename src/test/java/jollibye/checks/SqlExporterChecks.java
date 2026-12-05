package jollibye.checks;

import jollibye.domain.ActivityAction;
import jollibye.domain.ActivityEntry;
import jollibye.domain.RecordType;
import jollibye.persistence.SqlExporter;
import jollibye.persistence.TextFileDataStore;
import jollibye.store.CemeteryState;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

public final class SqlExporterChecks implements Check {
    @Override
    public String name() {
        return "SqlExporterChecks";
    }

    @Override
    public void run() throws Exception {
        Path dir = Files.createTempDirectory("jollibye-sql-");
        CemeteryState state = new CemeteryState();
        new TextFileDataStore(dir.resolve("data")).load(state);
        state.pushActivity(new ActivityEntry(state.nextActivityId(), ActivityAction.ADD,
                "Added Lola's booking", LocalDateTime.of(2026, 12, 5, 9, 0), RecordType.BOOKING, "", "after"));

        Path out = dir.resolve("export.sql");
        SqlExporter exporter = new SqlExporter(out);
        exporter.export(state);
        String first = Files.readString(out);
        exporter.export(state);
        String second = Files.readString(out);

        require(first.equals(second), "same data must export identical SQL");
        require(first.contains("INSERT INTO activity_log"), "activity log must be exported");
        require(first.contains("'Added Lola''s booking'"), "single quotes must be escaped");
        require(!first.contains("row_number"), "row_number is reserved in MySQL 8; use row_no");
        require(first.contains("INSERT INTO plots (id, section_id, row_no,"), "plots must use row_no");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
