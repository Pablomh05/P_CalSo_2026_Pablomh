package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;

public record PhysicalExercise(int durationMinutes, PhysicalIntensity intensity) implements Exercise {

    public PhysicalExercise {
        Objects.requireNonNull(intensity, "Physical intensity is required");
    }

    @Override
    public boolean isIntensityAllowedFor(TrainingLevel level) {
        return intensity.isAllowedFor(level);
    }
}
