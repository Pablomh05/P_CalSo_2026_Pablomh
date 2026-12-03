package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;

public enum PhysicalIntensity {
    LOW,
    MEDIUM,
    HIGH;

    public boolean isAllowedFor(TrainingLevel level) {
        Objects.requireNonNull(level, "Training level is required");
        return switch (level) {
            case BEGINNER -> this == LOW;
            case INTERMEDIATE -> this == LOW || this == MEDIUM;
            case ADVANCED -> true;
        };
    }
}
