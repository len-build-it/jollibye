package jollibye.checks;

import jollibye.persistence.AppHome;

import java.nio.file.Files;
import java.nio.file.Path;

public final class AppHomeChecks implements Check {
    @Override
    public String name() {
        return "AppHomeChecks";
    }

    @Override
    public void run() throws Exception {
        Path install = Files.createTempDirectory("jollibye-home-");
        Path jar = Files.createFile(install.resolve("jollibye.jar"));
        Path cwd = Path.of("C:", "Windows", "System32");
        Path fallback = install.resolve("fallback");
        try {
            Assert.assertTrue(AppHome.choose(null, jar, cwd, fallback).equals(install),
                    "A JAR run must use the JAR's folder, not the working directory");
            Assert.assertTrue(AppHome.choose(install.resolve("Jollibye.exe").toString(), null, cwd, fallback).equals(install),
                    "A Jollibye.exe run must use the exe's folder");
            Assert.assertTrue(AppHome.choose(null, install, cwd, fallback).equals(cwd),
                    "A run from compiled classes keeps the working directory");
            Assert.assertTrue(AppHome.choose(null, install.resolve("missing").resolve("x.jar"), cwd, fallback).equals(cwd),
                    "An unknown code source keeps the working directory");
            Path unwritable = install.resolve("does-not-exist");
            Assert.assertTrue(AppHome.choose(unwritable.resolve("Jollibye.exe").toString(), null, cwd, fallback).equals(fallback),
                    "An install folder that cannot be written falls back to the home folder");
        } finally {
            Files.deleteIfExists(jar);
            Files.deleteIfExists(install);
        }
    }
}
