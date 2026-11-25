package jollibye.persistence;

import jollibye.domain.ActivityEntry;
import jollibye.domain.Booking;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.domain.WaitlistEntry;
import jollibye.store.CemeteryState;
import jollibye.store.DataStore;
import jollibye.store.LoadReport;
import jollibye.store.PersistenceException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class TextFileDataStore implements DataStore {
    public static final String SECTIONS_FILE = "sections.txt";
    public static final String PLOTS_FILE = "plots.txt";
    public static final String BOOKINGS_FILE = "bookings.txt";
    public static final String WAITLIST_FILE = "waitlist.txt";
    public static final String ACTIVITY_FILE = "activity.txt";

    private final Path dataDir;

    public TextFileDataStore(Path dataDir) {
        this.dataDir = dataDir;
    }

    public Path dataDir() {
        return dataDir;
    }

    @Override
    public LoadReport load(CemeteryState state) {
        LoadReport report = new LoadReport();

        List<Section> sections = readOrSeed(SECTIONS_FILE, SectionCodec.HEADER, SectionCodec::decode, SeedData::sections, report);
        List<Plot> plots = readOrSeed(PLOTS_FILE, PlotCodec.HEADER, PlotCodec::decode, SeedData::plots, report);
        List<Booking> rawBookings = readOrSeed(BOOKINGS_FILE, BookingCodec.HEADER, BookingCodec::decode, SeedData::bookings, report);
        List<WaitlistEntry> waitlist = readOrSeed(WAITLIST_FILE, WaitlistCodec.HEADER, WaitlistCodec::decode, SeedData::waitlistEntries, report);
        List<ActivityEntry> activity = readOrSeed(ACTIVITY_FILE, ActivityCodec.HEADER, ActivityCodec::decode, SeedData::activityEntries, report);

        Map<String, Plot> plotsById = new HashMap<>();
        for (Plot plot : plots) {
            plotsById.put(plot.id(), plot);
        }

        List<Booking> validBookings = new ArrayList<>();
        for (Booking booking : rawBookings) {
            Plot plot = plotsById.get(booking.plotId());
            if (plot == null) {
                report.addWarning("Skipped booking " + booking.id() + ": points to missing plot " + booking.plotId() + ".");
                continue;
            }
            validBookings.add(booking);
            if (booking.status().isActive()) {
                PlotStatus expected = booking.status().correspondingPlotStatus();
                if (plot.status() != expected) {
                    report.addWarning("Plot status mismatch on " + plot.id() + ": plot is " + plot.status()
                            + " but active booking " + booking.id() + " is " + booking.status()
                            + " (kept plot as saved).");
                }
            }
        }

        state.reset(sections, plots, validBookings, waitlist, activity);
        return report;
    }

    @Override
    public void save(CemeteryState state) {
        try {
            Files.createDirectories(dataDir);
            writeRecords(SECTIONS_FILE, SectionCodec.HEADER, state.sections(), SectionCodec::encode);
            writeRecords(PLOTS_FILE, PlotCodec.HEADER, state.plots(), PlotCodec::encode);
            writeRecords(BOOKINGS_FILE, BookingCodec.HEADER, state.bookings(), BookingCodec::encode);
            writeRecords(WAITLIST_FILE, WaitlistCodec.HEADER, state.waitlistEntries(), WaitlistCodec::encode);
            // Write activity log last so a crash between files never loses primary data
            writeRecords(ACTIVITY_FILE, ActivityCodec.HEADER, state.activityNewestFirst(), ActivityCodec::encode);
        } catch (IOException ex) {
            throw new PersistenceException("Could not save data files to " + dataDir + ": " + ex.getMessage(), ex);
        }
    }

    private <T> List<T> readOrSeed(
            String fileName,
            String expectedHeader,
            Function<String, T> decoder,
            java.util.function.Supplier<List<T>> seedSupplier,
            LoadReport report
    ) {
        Path file = dataDir.resolve(fileName);
        if (!Files.exists(file)) {
            report.addSeededFile(fileName);
            return new ArrayList<>(seedSupplier.get());
        }
        List<T> records = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            if (lines.isEmpty()) {
                report.addWarning(fileName + " is empty (missing header " + expectedHeader + ").");
                return records;
            }
            int startIndex = 0;
            String first = lines.get(0).trim();
            if (first.equals(expectedHeader)) {
                startIndex = 1;
            } else {
                report.addWarning(fileName + ": expected format header '" + expectedHeader + "' on line 1.");
                if (first.startsWith("#")) {
                    startIndex = 1;
                }
            }
            for (int i = startIndex; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                try {
                    records.add(decoder.apply(line));
                } catch (RuntimeException ex) {
                    report.addWarning(fileName + " line " + (i + 1) + " skipped: " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            report.addWarning("Failed to read " + fileName + ": " + ex.getMessage());
        }
        return records;
    }

    private <T> void writeRecords(String fileName, String header, List<T> records, Function<T, String> encoder) throws IOException {
        List<String> lines = new ArrayList<>(records.size() + 1);
        lines.add(header);
        for (T record : records) {
            lines.add(encoder.apply(record));
        }
        Path target = dataDir.resolve(fileName);
        Path tmp = dataDir.resolve(fileName + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
