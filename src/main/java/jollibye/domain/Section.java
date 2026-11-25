package jollibye.domain;

import java.util.Objects;

public record Section(String id, String name, Money basePrice) {
    public Section {
        id = Validator.requireText("sectionId", id);
        name = Validator.requireText("sectionName", name);
        Objects.requireNonNull(basePrice, "basePrice must not be null");
    }
}
