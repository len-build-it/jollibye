package jollibye.waitlist;

import jollibye.domain.WaitlistEntry;

public record WaitlistJoinResult(WaitlistEntry entry, int positionInLine) {
}
