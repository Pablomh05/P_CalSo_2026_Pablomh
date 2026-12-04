package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import org.junit.jupiter.api.Test;

class CombinedExerciseTest {

    private static final Weapon BO = new Weapon("BO");

    @Test
    void testCombinedExerciseComposesTechnicalAndPhysicalAndSumsDurations() {
        TechnicalExercise technical = new TechnicalExercise(15, Set.of(BO));
        PhysicalExercise physical = new PhysicalExercise(15, PhysicalIntensity.LOW);

        CombinedExercise combined = new CombinedExercise(technical, physical);

        assertInstanceOf(Exercise.class, combined);
        assertEquals(30, combined.durationMinutes());
        assertEquals(technical, combined.technical());
        assertEquals(physical, combined.physical());
    }

    @Test
    void testCombinedExerciseRejectsNullComponents() {
        TechnicalExercise technical = new TechnicalExercise(15, Set.of(BO));
        PhysicalExercise physical = new PhysicalExercise(15, PhysicalIntensity.LOW);

        assertThrows(NullPointerException.class, () -> new CombinedExercise(null, physical));
        assertThrows(NullPointerException.class, () -> new CombinedExercise(technical, null));
    }
}
