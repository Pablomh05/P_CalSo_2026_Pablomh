package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;
import java.util.Set;

public record TechnicalExercise(int durationMinutes, Set<Weapon> requiredWeapons) implements Exercise {

    public TechnicalExercise {
        Objects.requireNonNull(requiredWeapons, "Required weapons set is required");
        if (requiredWeapons.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Null weapon in required weapons");
        }
        requiredWeapons = Set.copyOf(requiredWeapons);
    }

    @Override
    public boolean areWeaponsAvailableIn(Dojo dojo) {
        Objects.requireNonNull(dojo, "Dojo is required");
        return dojo.hasAllWeapons(requiredWeapons);
    }
}
