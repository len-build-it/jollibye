package jollibye.domain;

import java.util.Objects;

public final class Plot {
    private final String id;
    private final String sectionId;
    private final int row;
    private final int position;
    private PlotStatus status;

    public Plot(String id, String sectionId, int row, int position, PlotStatus status) {
        this.id = Validator.requireText("plotId", id);
        this.sectionId = Validator.requireText("sectionId", sectionId);
        this.row = Validator.requirePositive("row", row);
        this.position = Validator.requirePositive("position", position);
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public static String formatId(String sectionId, int row, int position) {
        return sectionId + "-R" + row + "-" + String.format("%02d", position);
    }

    public String id() {
        return id;
    }

    public String sectionId() {
        return sectionId;
    }

    public int row() {
        return row;
    }

    public int position() {
        return position;
    }

    public PlotStatus status() {
        return status;
    }

    public void setStatus(PlotStatus status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public Plot copy() {
        return new Plot(id, sectionId, row, position, status);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Plot other
                && id.equals(other.id)
                && sectionId.equals(other.sectionId)
                && row == other.row
                && position == other.position
                && status == other.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sectionId, row, position, status);
    }

    @Override
    public String toString() {
        return id + " (" + status + ")";
    }
}
