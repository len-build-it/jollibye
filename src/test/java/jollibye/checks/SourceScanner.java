package jollibye.checks;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SourceScanner {
    private static final Set<String> FEATURES = Set.of(
            "jollibye.booking", "jollibye.waitlist", "jollibye.records",
            "jollibye.activity", "jollibye.analytics", "jollibye.auth"
    );
    private static final List<String> BANNED_TOKENS = List.of(
            "Collections.sort", "Arrays.sort", "Arrays.parallelSort",
            "Collections.binarySearch", "Arrays.binarySearch", ".sorted(",
            "SortedList", "FilteredList", "TreeMap", "TreeSet", "PriorityQueue",
            "java.util.Stack", "java.util.concurrent", "javafx.concurrent",
            "new Thread", "synchronized", "java.util.Timer", "javafx.fxml",
            "java.net", "List.sort"
    );
    private static final Pattern PKG_PATTERN = Pattern.compile("^\\s*package\\s+([a-zA-Z0-9_.]+)\\s*;");
    private static final Pattern IMP_PATTERN = Pattern.compile("^\\s*import\\s+(?:static\\s+)?([a-zA-Z0-9_.*]+)\\s*;");
    private static final Pattern TYPE_PATTERN = Pattern.compile("\\b(class|interface|enum|record)\\s+[A-Za-z_][A-Za-z0-9_]*\\b");
    private static final Pattern ALGO_DOT_SORT = Pattern.compile("(?<!MergeSort)(?<!InsertionSort)\\.sort\\s*\\(");

    private SourceScanner() {
    }

    public static List<String> scanSource(String fileName, String source) {
        List<String> errors = new ArrayList<>();
        String normalized = fileName.replace('\\', '/');
        if (normalized.endsWith("/module-info.java") || normalized.equals("module-info.java")) {
            errors.add(fileName + ":1: module-info.java is forbidden");
            return errors;
        }
        String stripped = stripCommentsAndStrings(source);
        String[] lines = stripped.split("\r?\n", -1);
        String pkg = findPackage(lines);
        int topLevelTypes = 0;
        int braceDepth = 0;

        for (int i = 0; i < lines.length; i++) {
            int lineNo = i + 1;
            String line = lines[i];
            Matcher imp = IMP_PATTERN.matcher(line);
            if (imp.find()) {
                String target = imp.group(1);
                String importErr = checkImport(pkg, target);
                if (importErr != null) {
                    errors.add(fileName + ":" + lineNo + ": " + importErr + " (" + target + ")");
                }
            }
            for (String token : BANNED_TOKENS) {
                if (line.contains(token)) {
                    errors.add(fileName + ":" + lineNo + ": banned usage '" + token + "'");
                }
            }
            if (pkg.equals("jollibye.algorithms") && ALGO_DOT_SORT.matcher(line).find()) {
                errors.add(fileName + ":" + lineNo + ": jollibye.algorithms must not call List.sort or built-in .sort(");
            }
            if (braceDepth == 0) {
                Matcher typeMatcher = TYPE_PATTERN.matcher(line);
                while (typeMatcher.find()) {
                    topLevelTypes++;
                }
            }
            for (int c = 0; c < line.length(); c++) {
                char ch = line.charAt(c);
                if (ch == '{') {
                    braceDepth++;
                } else if (ch == '}') {
                    braceDepth = Math.max(0, braceDepth - 1);
                }
            }
        }
        if (topLevelTypes > 1) {
            errors.add(fileName + ":1: declares " + topLevelTypes + " top-level types (max 1)");
        }
        return errors;
    }

    private static String findPackage(String[] lines) {
        for (String line : lines) {
            Matcher m = PKG_PATTERN.matcher(line);
            if (m.find()) {
                return m.group(1);
            }
        }
        return "";
    }

    private static String checkImport(String pkg, String imp) {
        if (imp.startsWith("java.net.") || imp.equals("java.net")) {
            return "forbidden network import";
        }
        // java.sql is allowed only inside jollibye.persistence (SqlExporter uses it)
        if ((imp.startsWith("java.sql.") || imp.equals("java.sql"))
                && !pkg.equals("jollibye.persistence")) {
            return "java.sql is only permitted in jollibye.persistence";
        }
        if (pkg.equals("jollibye")) {
            return null;
        }
        if (imp.equals("jollibye.App") || imp.equals("jollibye.Launcher")
                || imp.startsWith("jollibye.App.") || imp.startsWith("jollibye.Launcher.")) {
            return "no class may import jollibye.App or jollibye.Launcher";
        }
        boolean isJavaFx = imp.startsWith("javafx.");
        boolean isFileIo = imp.startsWith("java.io.") || imp.startsWith("java.nio.file.");
        boolean isJollibye = imp.startsWith("jollibye.");

        if (pkg.equals("jollibye.domain")) {
            if (isJavaFx || isFileIo) {
                return "domain must not import javafx or file I/O";
            }
            if (isJollibye && !imp.startsWith("jollibye.domain.")) {
                return "domain may only import jollibye.domain";
            }
            return null;
        }
        if (pkg.equals("jollibye.algorithms")) {
            if (isJavaFx || isFileIo || isJollibye) {
                return "algorithms must not import javafx, file I/O, or any jollibye package";
            }
            return null;
        }
        if (pkg.equals("jollibye.store")) {
            if (isJavaFx || isFileIo) {
                return "store must not import javafx or file I/O";
            }
            if (isJollibye && !inAnyPackage(imp, Set.of("jollibye.domain", "jollibye.algorithms", "jollibye.store"))) {
                return "store may only import domain, algorithms, or store";
            }
            return null;
        }
        if (FEATURES.contains(pkg)) {
            if (isJavaFx || isFileIo) {
                return "feature package must not import javafx or file I/O";
            }
            if (isJollibye && !inAnyPackage(imp, Set.of("jollibye.domain", "jollibye.algorithms", "jollibye.store"))
                    && !inAnyPackage(imp, FEATURES)) {
                return "feature package must not import persistence or ui";
            }
            return null;
        }
        if (pkg.equals("jollibye.persistence")) {
            if (isJavaFx) {
                return "persistence must not import javafx";
            }
            if (isJollibye && !inAnyPackage(imp, Set.of("jollibye.domain", "jollibye.algorithms", "jollibye.store", "jollibye.persistence"))) {
                return "persistence must not import features or ui";
            }
            return null;
        }
        if (pkg.equals("jollibye.ui") || pkg.startsWith("jollibye.ui.")) {
            if (isFileIo) {
                return "ui must not import file I/O";
            }
            if (isJollibye && imp.startsWith("jollibye.persistence.")) {
                return "ui must not import persistence";
            }
            return null;
        }
        return "unexpected package '" + pkg + "'";
    }

    private static boolean inAnyPackage(String imp, Set<String> pkgs) {
        for (String p : pkgs) {
            if (imp.startsWith(p + ".")) {
                return true;
            }
        }
        return false;
    }

    public static String stripCommentsAndStrings(String src) {
        StringBuilder out = new StringBuilder(src.length());
        int n = src.length();
        int i = 0;
        while (i < n) {
            char c = src.charAt(i);
            char next = (i + 1 < n) ? src.charAt(i + 1) : '\0';
            if (c == '/' && next == '/') {
                while (i < n && src.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && next == '*') {
                i += 2;
                while (i < n) {
                    if (src.charAt(i) == '\n') {
                        out.append('\n');
                    }
                    if (src.charAt(i) == '*' && i + 1 < n && src.charAt(i + 1) == '/') {
                        i += 2;
                        break;
                    }
                    i++;
                }
            } else if (c == '"') {
                out.append("\"\"");
                i++;
                while (i < n) {
                    char sc = src.charAt(i);
                    if (sc == '\\') {
                        i += 2;
                        continue;
                    }
                    if (sc == '\n') {
                        out.append('\n');
                    }
                    i++;
                    if (sc == '"') {
                        break;
                    }
                }
            } else if (c == '\'') {
                out.append("''");
                i++;
                while (i < n) {
                    char sc = src.charAt(i);
                    if (sc == '\\') {
                        i += 2;
                        continue;
                    }
                    i++;
                    if (sc == '\'') {
                        break;
                    }
                }
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }
}
