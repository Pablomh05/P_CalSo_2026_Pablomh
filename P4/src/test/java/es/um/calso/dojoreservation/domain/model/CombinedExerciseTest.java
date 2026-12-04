package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

class CombinedExerciseTest {

    private static final Weapon BO = new Weapon("BO");
    private static final Weapon NUNCHAKU = new Weapon("NUNCHAKU");

    @Test
    void testGivenTechnicalAndPhysicalComponentsWhenCombinedCreatedThenSumsDurationsAndImplementsExercise() {
        TechnicalExercise technical = new TechnicalExercise(15, Set.of(BO));
        PhysicalExercise physical = new PhysicalExercise(15, PhysicalIntensity.LOW);

        CombinedExercise combined = new CombinedExercise(technical, physical);

        assertInstanceOf(Exercise.class, combined);
        assertEquals(30, combined.durationMinutes());
        assertEquals(technical, combined.technical());
        assertEquals(physical, combined.physical());
    }

    @Test
    void testGivenNullComponentWhenCombinedCreatedThenThrowsNullPointerException() {
        TechnicalExercise technical = new TechnicalExercise(15, Set.of(BO));
        PhysicalExercise physical = new PhysicalExercise(15, PhysicalIntensity.LOW);

        assertThrows(NullPointerException.class, () -> new CombinedExercise(null, physical));
        assertThrows(NullPointerException.class, () -> new CombinedExercise(technical, null));
    }

    @Test
    void testGivenCombinedExerciseWhenCheckingWeaponsInDojoThenDelegatesToTechnicalComponent() {
        Dojo dojo = new Dojo("DOJO-01", "Dojo Central", Money.euros("40"),
                Set.of(BO, new Weapon("KATANA")));

        CombinedExercise available = new CombinedExercise(
                new TechnicalExercise(15, Set.of(BO)),
                new PhysicalExercise(15, PhysicalIntensity.LOW)
        );
        CombinedExercise unavailable = new CombinedExercise(
                new TechnicalExercise(15, Set.of(NUNCHAKU)),
                new PhysicalExercise(15, PhysicalIntensity.LOW)
        );

        assertTrue(available.areWeaponsAvailableIn(dojo));
        assertFalse(unavailable.areWeaponsAvailableIn(dojo));
    }

    @Test
    void testGivenCombinedExerciseWhenCheckingIntensityForLevelThenDelegatesToPhysicalComponent() {
        CombinedExercise lowIntensity = new CombinedExercise(
                new TechnicalExercise(15, Set.of(BO)),
                new PhysicalExercise(15, PhysicalIntensity.LOW)
        );
        CombinedExercise highIntensity = new CombinedExercise(
                new TechnicalExercise(15, Set.of(BO)),
                new PhysicalExercise(15, PhysicalIntensity.HIGH)
        );

        assertTrue(lowIntensity.isIntensityAllowedFor(TrainingLevel.BEGINNER));
        assertFalse(highIntensity.isIntensityAllowedFor(TrainingLevel.BEGINNER));
        assertFalse(highIntensity.isIntensityAllowedFor(TrainingLevel.INTERMEDIATE));
        assertTrue(highIntensity.isIntensityAllowedFor(TrainingLevel.ADVANCED));
    }

    @Test
    void testGivenCombinedExerciseDurationsWhenCheckingBalanceThenRespectsFortyToSixtyPercentBoundaries() {
        assertTrue(combined(15, 15).isBalanced());
        assertTrue(combined(12, 18).isBalanced());
        assertTrue(combined(18, 12).isBalanced());

        assertFalse(combined(11, 19).isBalanced());
        assertFalse(combined(19, 11).isBalanced());
        assertFalse(combined(39, 61).isBalanced());
        assertFalse(combined(61, 39).isBalanced());
        assertFalse(combined(24, 6).isBalanced());
        assertFalse(combined(0, 30).isBalanced());
    }

    @Test
    void testGivenCombinedExerciseWithZeroComponentWhenValidatingDurationThenRejectsAsInvalidExerciseDuration() {
        assertTrue(combined(15, 15).hasPositiveDuration());
        assertFalse(combined(0, 30).hasPositiveDuration());
        assertFalse(combined(30, 0).hasPositiveDuration());

        TrainingProposal proposalWithZeroComponent = new TrainingProposal(
                "PROP-ZERO-COMP", "DOJO-01", "SES-001", 30, List.of(combined(0, 30)));
        assertEquals(Optional.of(RejectionReason.INVALID_EXERCISE_DURATION),
                proposalWithZeroComponent.validateExerciseStructure());
    }

    private CombinedExercise combined(int technicalMinutes, int physicalMinutes) {
        return new CombinedExercise(
                new TechnicalExercise(technicalMinutes, Set.of(BO)),
                new PhysicalExercise(physicalMinutes, PhysicalIntensity.LOW)
        );
    }
}
