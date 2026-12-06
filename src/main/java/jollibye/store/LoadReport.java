package jollibye.store;

import java.util.ArrayList;
import java.util.List;

public final class LoadReport {
    private final List<String> warnings = new ArrayList<>();

    public void addWarning(String message) {
        if (message != null && !message.isBlank()) {
            warnings.add(message);
        }
    }

    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    public String summary() {
        return String.join("\n", warnings);
    }
}
