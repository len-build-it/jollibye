package jollibye.checks;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ArchitectureChecks implements Check {
    private static final int MAX_LINES_WARN = 300;

    @Override
    public String name() {
        return "ArchitectureChecks";
    }

    @Override
    public void run() throws Exception {
        selfCheck();
        List<String> violations = new ArrayList<>();
        Path mainRoot = Path.of("src", "main", "java");
        if (Files.exists(mainRoot)) {
            for (Path file : listJavaFiles(mainRoot)) {
                String source = Files.readString(file, StandardCharsets.UTF_8);
                violations.addAll(SourceScanner.scanSource(file.toString(), source));
            }
        }
        warnLargeFiles(Path.of("src", "main", "java"));
        warnLargeFiles(Path.of("src", "test", "java"));
        if (!violations.isEmpty()) {
            throw new AssertionError("Architecture violations:\n  " + String.join("\n  ", violations));
        }
    }

    private static List<Path> listJavaFiles(Path root) throws IOException {
        List<Path> files = new ArrayList<>();
        try (var stream = Files.walk(root)) {
            stream.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(files::add);
        }
        return files;
    }

    private static void warnLargeFiles(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        for (Path file : listJavaFiles(root)) {
            long count = Files.readAllLines(file, StandardCharsets.UTF_8).size();
            if (count > MAX_LINES_WARN) {
                System.out.println("[WARN] " + file + " has " + count + " lines (soft limit " + MAX_LINES_WARN + ")");
            }
        }
    }

    private static void selfCheck() {
        String clean = "package jollibye.domain;\npublic class Sample { int x; }\n";
        Assert.assertTrue(SourceScanner.scanSource("Sample.java", clean).isEmpty(), "Clean source must pass");

        String fxInDomain = "package jollibye.domain;\nimport javafx.scene.Node;\npublic class Bad {}\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", fxInDomain).isEmpty(), "Must flag javafx in domain");

        String ioInUi = "package jollibye.ui.kiosk;\nimport java.nio.file.Files;\npublic class Bad {}\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", ioInUi).isEmpty(), "Must flag java.nio.file in ui");

        String persistInUi = "package jollibye.ui.staff;\nimport jollibye.persistence.TextFileDataStore;\npublic class Bad {}\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", persistInUi).isEmpty(), "Must flag persistence in ui");

        String domainInAlgo = "package jollibye.algorithms;\nimport jollibye.domain.Plot;\npublic class Bad {}\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", domainInAlgo).isEmpty(), "Must flag jollibye import in algorithms");

        String bannedSort = "package jollibye.records;\nimport java.util.Collections;\npublic class Bad { void f() { Collections.sort(null); } }\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", bannedSort).isEmpty(), "Must flag Collections.sort");

        String bannedThread = "package jollibye.booking;\npublic class Bad { void f() { new Thread(); } }\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", bannedThread).isEmpty(), "Must flag new Thread");

        String bannedNet = "package jollibye.persistence;\nimport java.net.URL;\npublic class Bad {}\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", bannedNet).isEmpty(), "Must flag java.net");

        String twoTypes = "package jollibye.domain;\npublic class One {}\nclass Two {}\n";
        Assert.assertFalse(SourceScanner.scanSource("Two.java", twoTypes).isEmpty(), "Must flag multiple top-level types");

        Assert.assertFalse(SourceScanner.scanSource("src/main/java/module-info.java", "module jollibye {}").isEmpty(), "Must flag module-info.java");

        String importApp = "package jollibye.ui.common;\nimport jollibye.App;\npublic class Bad {}\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", importApp).isEmpty(), "Must flag importing jollibye.App");

        String listSortInAlgo = "package jollibye.algorithms;\nimport java.util.List;\npublic class Bad { void f(List<String> x) { x.sort(null); } }\n";
        Assert.assertFalse(SourceScanner.scanSource("Bad.java", listSortInAlgo).isEmpty(), "Must flag list.sort in algorithms");
    }
}
