package jollibye.store;

import java.util.ArrayList;
import java.util.List;

public final class LoadReport {
    private final List<String> warnings = new ArrayList<>();
    private final List<String> seededFiles = new ArrayList<>();

    public void addWarning(String message) {
        if (message != null && !message.isBlank()) {
            warnings.add(message);
        }
    }

    public void addSeededFile(String fileName) {
        if (fileName != null && !fileName.isBlank()) {
            seededFiles.add(fileName);
        }
    }

    public List<String> warnings() {
        return List.copyOf(warnings);
    }

    public List<String> seededFiles() {
        return List.copyOf(seededFiles);
    }

    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    public String summary() {
        return String.join("\n", warnings);
    }
}
