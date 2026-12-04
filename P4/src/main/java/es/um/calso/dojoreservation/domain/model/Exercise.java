package es.um.calso.dojoreservation.domain.model;

public interface Exercise {

    int durationMinutes();

    default boolean hasPositiveDuration() {
        return durationMinutes() > 0;
    }

    default boolean isIntensityAllowedFor(TrainingLevel level) {
        return true;
    }

    default boolean isBalanced() {
        return true;
    }

    default boolean areWeaponsAvailableIn(Dojo dojo) {
        return true;
    }
}
