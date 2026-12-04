package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;

public record CombinedExercise(TechnicalExercise technical, PhysicalExercise physical) implements Exercise {

    private static final int MIN_COMPONENT_PERCENT = 40;
    private static final int MAX_COMPONENT_PERCENT = 60;
    private static final int PERCENT_BASE = 100;

    public CombinedExercise {
        Objects.requireNonNull(technical, "Technical component is required");
        Objects.requireNonNull(physical, "Physical component is required");
    }

    @Override
    public int durationMinutes() {
        return technical.durationMinutes() + physical.durationMinutes();
    }

    @Override
    public boolean hasPositiveDuration() {
        return technical.hasPositiveDuration() && physical.hasPositiveDuration();
    }

    @Override
    public boolean isBalanced() {
        if (!hasPositiveDuration()) {
            return false;
        }
        int technicalShare = technical.durationMinutes() * PERCENT_BASE;
        int total = durationMinutes();
        return technicalShare >= total * MIN_COMPONENT_PERCENT
                && technicalShare <= total * MAX_COMPONENT_PERCENT;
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
