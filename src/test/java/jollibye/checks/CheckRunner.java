package jollibye.checks;

import java.util.ArrayList;
import java.util.List;

public final class CheckRunner {
    private CheckRunner() {
    }

    public static void main(String[] args) {
        List<Check> checks = new ArrayList<>();
        checks.add(new ArchitectureChecks());
        checks.add(new AlgorithmChecks());
        checks.add(new DomainChecks());
        checks.add(new ValidatorChecks());
        checks.add(new FamilyBundleChecks());
        checks.add(new PersistenceChecks());
        checks.add(new SqlExporterChecks());
        checks.add(new AppHomeChecks());
        checks.add(new BookingServiceChecks());
        checks.add(new ApprovalServiceChecks());
        checks.add(new RecordsServiceChecks());
        checks.add(new WaitlistServiceChecks());
        checks.add(new ActivityServiceChecks());
        checks.add(new AnalyticsServiceChecks());
        checks.add(new AuthServiceChecks());
        checks.add(new RestartChecks());
        checks.add(new UiCommonChecks());

        int passed = 0;
        int failed = 0;
        for (Check check : checks) {
            try {
                check.run();
                System.out.println("[PASS] " + check.name());
                passed++;
            } catch (Throwable ex) {
                System.err.println("[FAIL] " + check.name() + ": " + ex.getMessage());
                ex.printStackTrace(System.err);
                failed++;
            }
        }
        System.out.println("Checks complete: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
