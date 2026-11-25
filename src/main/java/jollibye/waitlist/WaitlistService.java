package jollibye.waitlist;

import jollibye.domain.ActivityAction;
import jollibye.domain.ActivityEntry;
import jollibye.domain.RecordType;
import jollibye.domain.Section;
import jollibye.domain.ValidationException;
import jollibye.domain.WaitlistEntry;
import jollibye.store.CemeteryState;
import jollibye.store.DataStore;
import jollibye.store.RecordSnapshot;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

public final class WaitlistService {
    private final CemeteryState state;
    private final DataStore store;
    private final Clock clock;

    public WaitlistService(CemeteryState state, DataStore store, Clock clock) {
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.store = Objects.requireNonNull(store, "store must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public WaitlistJoinResult join(String sectionId, String customerName, String contactNumber) {
        Section section = state.findSection(sectionId);
        if (section == null) {
            throw new ValidationException("sectionId", "Section " + sectionId + " was not found.");
        }
        if (!state.isSectionSoldOut(sectionId)) {
            throw new ValidationException("sectionId", "Section " + section.name() + " still has available plots.");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        WaitlistEntry entry = new WaitlistEntry(
                state.nextWaitlistId(),
                sectionId,
                customerName,
                contactNumber,
                now
        );

        state.waitlistEntries().add(entry);
        Queue<WaitlistEntry> queue = state.waitlistQueue(sectionId);
        queue.offer(entry);
        int position = queue.size();

        state.pushActivity(new ActivityEntry(
                state.nextActivityId(),
                ActivityAction.WAITLIST_JOIN,
                "Added " + entry.customerName() + " (" + entry.id() + ") to " + sectionId + " waitlist",
                now,
                RecordType.WAITLIST,
                "",
                RecordSnapshot.encodeWaitlist(entry, RecordSnapshot.SNAP_SEP)
        ));
        store.save(state);
        return new WaitlistJoinResult(entry, position);
    }

    public WaitlistEntry offerNext(String sectionId) {
        Queue<WaitlistEntry> queue = state.waitlistQueue(sectionId);
        WaitlistEntry next = queue.poll();
        if (next == null) {
            throw new ValidationException("waitlist", "No one is waiting in section " + sectionId + ".");
        }
        for (int i = 0; i < state.waitlistEntries().size(); i++) {
            if (state.waitlistEntries().get(i).id().equals(next.id())) {
                state.waitlistEntries().remove(i);
                break;
            }
        }

        state.pushActivity(new ActivityEntry(
                state.nextActivityId(),
                ActivityAction.WAITLIST_OFFER,
                "Offered freed plot in " + sectionId + " to " + next.customerName() + " (" + next.id() + ")",
                LocalDateTime.now(clock),
                RecordType.WAITLIST,
                RecordSnapshot.encodeWaitlist(next, RecordSnapshot.SNAP_SEP),
                ""
        ));
        store.save(state);
        return next;
    }

    public boolean hasWaiting(String sectionId) {
        return !state.waitlistQueue(sectionId).isEmpty();
    }

    public List<WaitlistEntry> queueForSection(String sectionId) {
        return List.copyOf(state.waitlistQueue(sectionId));
    }

    public List<Section> soldOutSections() {
        return state.sections().stream()
                .filter(s -> state.isSectionSoldOut(s.id()))
                .toList();
    }
}
