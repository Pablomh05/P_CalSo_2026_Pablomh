package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;
import java.util.Set;

public record TechnicalExercise(int durationMinutes, Set<Weapon> requiredWeapons) implements Exercise {

    public TechnicalExercise {
        requiredWeapons = Set.copyOf(Objects.requireNonNull(requiredWeapons, "Required weapons set is required"));
    }
}
