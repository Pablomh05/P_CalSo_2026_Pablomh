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
    public boolean isBalanced() {
        int total = durationMinutes();
        if (total <= 0 || technical.durationMinutes() <= 0 || physical.durationMinutes() <= 0) {
            return false;
        }
        return isWithinFortyToSixtyPercent(technical.durationMinutes(), total)
                && isWithinFortyToSixtyPercent(physical.durationMinutes(), total);
    }

    private boolean isWithinFortyToSixtyPercent(int partMinutes, int totalMinutes) {
        return partMinutes * 100 >= totalMinutes * 40 && partMinutes * 100 <= totalMinutes * 60;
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
