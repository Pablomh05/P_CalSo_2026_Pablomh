package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.Set;

import org.junit.jupiter.api.Test;

class ExerciseTest {

    @Test
    void testGivenAllTrainingLevelsWhenCheckingPhysicalIntensityThenMatchesAllowedMatrix() {
        assertTrue(PhysicalIntensity.LOW.isAllowedFor(TrainingLevel.BEGINNER));
        assertFalse(PhysicalIntensity.MEDIUM.isAllowedFor(TrainingLevel.BEGINNER));
        assertFalse(PhysicalIntensity.HIGH.isAllowedFor(TrainingLevel.BEGINNER));

        assertTrue(PhysicalIntensity.LOW.isAllowedFor(TrainingLevel.INTERMEDIATE));
        assertTrue(PhysicalIntensity.MEDIUM.isAllowedFor(TrainingLevel.INTERMEDIATE));
        assertFalse(PhysicalIntensity.HIGH.isAllowedFor(TrainingLevel.INTERMEDIATE));

        assertTrue(PhysicalIntensity.LOW.isAllowedFor(TrainingLevel.ADVANCED));
        assertTrue(PhysicalIntensity.MEDIUM.isAllowedFor(TrainingLevel.ADVANCED));
        assertTrue(PhysicalIntensity.HIGH.isAllowedFor(TrainingLevel.ADVANCED));
    }

    @Test
    void testGivenTechnicalExerciseWhenValidatingWeaponsThenChecksAvailabilityAndRejectsNullEntries() {
        assertThrows(NullPointerException.class, () -> new TechnicalExercise(20, null));
        Set<Weapon> weaponsWithNull = Collections.singleton(null);
        assertThrows(IllegalArgumentException.class, () -> new TechnicalExercise(20, weaponsWithNull));

        Dojo dojo = new Dojo("DOJO-01", "Dojo Central", Money.euros("40"),
                Set.of(new Weapon("BO"), new Weapon("KATANA")));

        TechnicalExercise valid = new TechnicalExercise(20, Set.of(new Weapon("BO")));
        TechnicalExercise unavailable = new TechnicalExercise(20, Set.of(new Weapon("NUNCHAKU")));

        assertTrue(valid.hasPositiveDuration());
        assertTrue(valid.areWeaponsAvailableIn(dojo));
        assertFalse(unavailable.areWeaponsAvailableIn(dojo));
        assertTrue(valid.isIntensityAllowedFor(TrainingLevel.BEGINNER));
        assertTrue(valid.isBalanced());
    }

    @Test
    void testGivenPhysicalExerciseWhenValidatingRulesThenChecksIntensityAndPassesWeaponsAndBalance() {
        assertThrows(NullPointerException.class, () -> new PhysicalExercise(20, null));

        Dojo dojo = new Dojo("DOJO-01", "Dojo Central", Money.euros("40"), Set.of());
        PhysicalExercise exercise = new PhysicalExercise(20, PhysicalIntensity.LOW);

        assertTrue(exercise.hasPositiveDuration());
        assertTrue(exercise.isIntensityAllowedFor(TrainingLevel.BEGINNER));
        assertTrue(exercise.areWeaponsAvailableIn(dojo));
        assertTrue(exercise.isBalanced());
    }
}
