package jollibye.auth;

import java.time.LocalDateTime;

public record StaffSession(String username, LocalDateTime loggedInAt) {
}
