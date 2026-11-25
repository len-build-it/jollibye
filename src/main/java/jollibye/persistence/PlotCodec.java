package jollibye.persistence;

import jollibye.domain.Plot;
import jollibye.store.RecordSnapshot;

public final class PlotCodec {
    public static final String HEADER = "#jollibye-plots v1";

    private PlotCodec() {
    }

    public static String encode(Plot plot) {
        return RecordSnapshot.encodePlot(plot, RecordSnapshot.FILE_SEP);
    }

    public static Plot decode(String line) {
        return RecordSnapshot.decodePlot(line, RecordSnapshot.FILE_SEP);
    }
}
