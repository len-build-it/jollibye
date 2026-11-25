package jollibye.auth;

import jollibye.domain.ValidationException;
import jollibye.domain.Validator;
import jollibye.store.CemeteryState;
import jollibye.store.DataStore;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

public final class AuthService {
    private static final String DEMO_USERNAME = "admin";
    private static final String DEMO_PASSWORD_SHA256 = "4d9ecd4bf3a91600ef598b4a9654bedc505ab8e5d1eb75cf91ffec1105f7cc9c";

    private final Clock clock;
    private StaffSession currentSession;

    public AuthService(CemeteryState state, DataStore store, Clock clock) {
        Objects.requireNonNull(state, "state must not be null");
        Objects.requireNonNull(store, "store must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public StaffSession login(String username, String password) {
        String cleanUser = Validator.requireText("username", username);
        if (password == null || password.isEmpty()) {
            throw new ValidationException("password", "Password is required.");
        }
        String hash = sha256Hex(password);
        boolean userOk = DEMO_USERNAME.equals(cleanUser);
        boolean passOk = MessageDigest.isEqual(
                hash.getBytes(StandardCharsets.UTF_8),
                DEMO_PASSWORD_SHA256.getBytes(StandardCharsets.UTF_8)
        );
        if (!userOk || !passOk) {
            throw new ValidationException("credentials", "Invalid staff username or password.");
        }
        currentSession = new StaffSession(cleanUser, LocalDateTime.now(clock));
        return currentSession;
    }

    public void logout() {
        currentSession = null;
    }

    public StaffSession currentSession() {
        return currentSession;
    }

    public boolean isLoggedIn() {
        return currentSession != null;
    }

    public StaffSession requireSession() {
        if (currentSession == null) {
            throw new ValidationException("session", "Staff login is required to access this screen.");
        }
        return currentSession;
    }

    public static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
