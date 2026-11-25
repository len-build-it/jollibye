package jollibye.checks;

import jollibye.auth.AuthService;
import jollibye.auth.StaffSession;
import jollibye.domain.ValidationException;
import jollibye.store.CemeteryState;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

public final class AuthServiceChecks implements Check {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T02:55:00Z"), ZoneOffset.ofHours(8));

    @Override
    public String name() {
        return "AuthServiceChecks";
    }

    @Override
    public void run() {
        InMemoryDataStore store = new InMemoryDataStore();
        CemeteryState state = new CemeteryState();
        store.load(state);
        AuthService auth = new AuthService(state, store, FIXED_CLOCK);

        Assert.assertFalse(auth.isLoggedIn(), "Initially logged out");
        Assert.assertThrows(ValidationException.class, auth::requireSession, "Unauthenticated session check throws");

        Assert.assertThrows(ValidationException.class, () -> auth.login("admin", "wrong"), "Wrong password throws");
        Assert.assertThrows(ValidationException.class, () -> auth.login("nobody", "byebee2026"), "Wrong username throws");
        Assert.assertThrows(ValidationException.class, () -> auth.login("", "byebee2026"), "Blank username throws");
        Assert.assertThrows(ValidationException.class, () -> auth.login("admin", ""), "Blank password throws");
        Assert.assertFalse(auth.isLoggedIn(), "Still logged out after failures");

        StaffSession session = auth.login("admin", "byebee2026");
        Assert.assertNotNull(session, "Valid login returns session");
        Assert.assertTrue(auth.isLoggedIn(), "Now logged in");
        Assert.assertEquals("admin", auth.requireSession().username(), "Session username matches");

        auth.logout();
        Assert.assertFalse(auth.isLoggedIn(), "Logged out after logout()");
        Assert.assertNull(auth.currentSession(), "Session cleared");
    }
}
