package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;

public record CombinedExercise(TechnicalExercise technical, PhysicalExercise physical) implements Exercise {

    public CombinedExercise {
        Objects.requireNonNull(technical, "Technical component is required");
        Objects.requireNonNull(physical, "Physical component is required");
    }

    @Override
    public int durationMinutes() {
        return technical.durationMinutes() + physical.durationMinutes();
    }

    @Override
    public boolean areWeaponsAvailableIn(Dojo dojo) {
        return technical.areWeaponsAvailableIn(dojo);
    }

    @Override
    public boolean isIntensityAllowedFor(TrainingLevel level) {
        return physical.isIntensityAllowedFor(level);
    }
}
