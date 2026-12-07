package jollibye.records;

public record TimedResult<T>(T value, String algorithmName, long durationNanos) {
    public String formattedDuration() {
        double micros = durationNanos / 1_000.0;
        if (micros < 1_000.0) {
            return String.format("%.1f \u00B5s", micros);
        }
        return String.format("%.2f ms", micros / 1_000.0);
    }
}
