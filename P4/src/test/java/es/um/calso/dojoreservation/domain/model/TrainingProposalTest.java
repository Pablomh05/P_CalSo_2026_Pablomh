package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

class TrainingProposalTest {

    @Test
    void testGivenIdentifiersWithWhitespaceWhenCreatingProposalThenTrimsIdentifiers() {
        TrainingProposal proposal = new TrainingProposal(" PROP-001 ", " DOJO-01 ", " SES-001 ", 45);

        assertEquals("PROP-001", proposal.id());
        assertEquals("DOJO-01", proposal.dojoId());
        assertEquals("SES-001", proposal.sessionId());
        assertEquals(45, proposal.durationMinutes());
    }

    @Test
    void testGivenNullOrBlankIdentifiersWhenCreatingProposalThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal(null, "DOJO-01", "SES-001", 30));
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal(" ", "DOJO-01", "SES-001", 30));
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal("PROP-001", " ", "SES-001", 30));
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal("PROP-001", "DOJO-01", "", 30));
    }

    @Test
    void testGivenNonPositiveDurationWhenCreatingProposalThenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal("PROP-003", "DOJO-01", "SES-001", 0));
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal("PROP-003", "DOJO-01", "SES-001", -10));
    }

    @Test
    void testGivenScheduledSessionWhenCheckingFitsInThenRespectsMaximumDurationBoundary() {
        TrainingSession session = new TrainingSession("SES-001", 60, TrainingLevel.BEGINNER);

        assertTrue(new TrainingProposal("PROP-006", "DOJO-01", "SES-001", 1).fitsIn(session));
        assertTrue(new TrainingProposal("PROP-005", "DOJO-01", "SES-001", 60).fitsIn(session));
        assertFalse(new TrainingProposal("PROP-007", "DOJO-01", "SES-001", 61).fitsIn(session));
    }

    @Test
    void testGivenMatchingPositiveExercisesWhenValidatingStructureThenReturnsNoRejection() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(25, Set.of(new Weapon("BO"))),
                new PhysicalExercise(20, PhysicalIntensity.LOW)
        );
        TrainingProposal proposal = new TrainingProposal("PROP-MIX-005A", "DOJO-01", "SES-001", 45, exercises);

        assertEquals(45, proposal.totalExerciseDuration());
        assertTrue(proposal.validateExerciseStructure().isEmpty());
    }

    @Test
    void testGivenInvalidExerciseStructuresWhenValidatingThenRejectsInPriorityOrder() {
        TrainingProposal emptyProposal = new TrainingProposal("PROP-EMPTY", "DOJO-01", "SES-001", 45, List.of());
        assertEquals(Optional.of(RejectionReason.EXERCISES_REQUIRED), emptyProposal.validateExerciseStructure());

        TrainingProposal zeroAndMismatchProposal = new TrainingProposal("PROP-ZERO-MISMATCH", "DOJO-01", "SES-001", 50,
                List.of(new TechnicalExercise(0, Set.of(new Weapon("BO"))),
                        new PhysicalExercise(20, PhysicalIntensity.LOW)));
        assertEquals(Optional.of(RejectionReason.INVALID_EXERCISE_DURATION),
                zeroAndMismatchProposal.validateExerciseStructure());

        TrainingProposal mismatchProposal = new TrainingProposal("PROP-MISMATCH", "DOJO-01", "SES-001", 50,
                List.of(new TechnicalExercise(25, Set.of(new Weapon("BO"))),
                        new PhysicalExercise(20, PhysicalIntensity.LOW)));
        assertEquals(Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH),
                mismatchProposal.validateExerciseStructure());
    }
}
