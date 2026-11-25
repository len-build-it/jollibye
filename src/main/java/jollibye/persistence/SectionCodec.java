package jollibye.persistence;

import jollibye.domain.Money;
import jollibye.domain.Section;
import jollibye.store.RecordSnapshot;

public final class SectionCodec {
    public static final String HEADER = "#jollibye-sections v1";

    private SectionCodec() {
    }

    public static String encode(Section section) {
        return String.join(RecordSnapshot.FILE_SEP,
                section.id(),
                section.name(),
                Long.toString(section.basePrice().centavos())
        );
    }

    public static Section decode(String line) {
        String[] parts = RecordSnapshot.splitExact(line, RecordSnapshot.FILE_SEP, 3);
        return new Section(parts[0], parts[1], Money.ofCentavos(Long.parseLong(parts[2])));
    }
}
