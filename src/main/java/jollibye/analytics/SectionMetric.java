package jollibye.analytics;

import jollibye.domain.Money;

public record SectionMetric(String sectionId, int bookingsCount, Money revenue) {
}
