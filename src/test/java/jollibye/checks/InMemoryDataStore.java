package jollibye.checks;

import jollibye.domain.ActivityEntry;
import jollibye.domain.Booking;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.domain.WaitlistEntry;
import jollibye.persistence.SeedData;
import jollibye.store.CemeteryState;
import jollibye.store.DataStore;
import jollibye.store.LoadReport;
import jollibye.store.PersistenceException;

import java.util.ArrayList;
import java.util.List;

public final class InMemoryDataStore implements DataStore {
    private List<Section> sections;
    private List<Plot> plots;
    private List<Booking> bookings;
    private List<WaitlistEntry> waitlist;
    private List<ActivityEntry> activity;
    private boolean failNextSave;
    private int saveCount;

    public InMemoryDataStore() {
        this.sections = new ArrayList<>(SeedData.sections());
        this.plots = copyPlots(SeedData.plots());
        this.bookings = new ArrayList<>(SeedData.bookings());
        this.waitlist = new ArrayList<>(SeedData.waitlistEntries());
        this.activity = new ArrayList<>(SeedData.activityEntries());
    }

    public void setFailNextSave(boolean failNextSave) {
        this.failNextSave = failNextSave;
    }

    public int saveCount() {
        return saveCount;
    }

    @Override
    public LoadReport load(CemeteryState state) {
        state.reset(
                new ArrayList<>(sections),
                copyPlots(plots),
                new ArrayList<>(bookings),
                new ArrayList<>(waitlist),
                new ArrayList<>(activity)
        );
        return new LoadReport();
    }

    @Override
    public void save(CemeteryState state) {
        if (failNextSave) {
            failNextSave = false;
            throw new PersistenceException("Simulated save failure.", null);
        }
        sections = new ArrayList<>(state.sections());
        plots = copyPlots(state.plots());
        bookings = new ArrayList<>(state.bookings());
        waitlist = new ArrayList<>(state.waitlistEntries());
        activity = new ArrayList<>(state.activityNewestFirst());
        saveCount++;
    }

    private static List<Plot> copyPlots(List<Plot> source) {
        List<Plot> copies = new ArrayList<>(source.size());
        for (Plot p : source) {
            copies.add(p.copy());
        }
        return copies;
    }
}
