package jollibye.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Finds the folder that holds {@code data} and {@code backend}, so files never land in the
 * working directory (Windows starts a double-clicked JAR in C:\Windows\System32).
 * Order: the folder of Jollibye.exe, else the folder of the JAR, else the working directory
 * (IDE and script runs from compiled classes). An install folder that cannot be written,
 * such as one under Program Files, falls back to a Jollibye folder in the user's home.
 */
public final class AppHome {
    private AppHome() {
    }

    public static Path resolve(Class<?> anchor) {
        Path codeSource = null;
        try {
            codeSource = Path.of(anchor.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (Exception ignored) {
            // No readable code source: fall through to the working directory
        }
        return choose(System.getProperty("jpackage.app-path"), codeSource,
                Path.of("").toAbsolutePath(), Path.of(System.getProperty("user.home"), "Jollibye"));
    }

    public static Path choose(String exePath, Path codeSource, Path workingDir, Path homeFallback) {
        Path install = null;
        if (exePath != null && !exePath.isBlank()) {
            install = Path.of(exePath).toAbsolutePath().getParent();
        } else if (codeSource != null && Files.isRegularFile(codeSource)) {
            install = codeSource.toAbsolutePath().getParent();
        }
        if (install == null) {
            return workingDir;
        }
        return canWrite(install) ? install : homeFallback;
    }

    private static boolean canWrite(Path dir) {
        try {
            Path probe = Files.createTempFile(dir, ".jollibye-", ".tmp");
            Files.delete(probe);
            return true;
        } catch (IOException | SecurityException ex) {
            return false;
        }
    }
}
