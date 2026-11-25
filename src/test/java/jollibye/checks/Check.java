package jollibye.checks;

public interface Check {
    String name();

    void run() throws Exception;
}
