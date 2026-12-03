package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.PhysicalIntensity;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;

class RegisterDetailedTrainingProposalUseCaseTest {

    private DojoRepository dojoRepository;
    private TrainingProposalRepository proposalRepository;
    private RegisterTrainingProposalUseCase useCase;

    @BeforeEach
    void setUp() {
        dojoRepository = new InMemoryDojoRepository();
        proposalRepository = new InMemoryTrainingProposalRepository();
        useCase = new RegisterTrainingProposalUseCase(dojoRepository, proposalRepository);
    }

    @Test
    void testGivenValidTechnicalAndPhysicalExercisesWhenRegisterThenAcceptedAndRetrievable() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(25, Set.of(new Weapon("BO"))),
                new PhysicalExercise(20, PhysicalIntensity.LOW)
        );

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005A", 45, exercises);

        assertTrue(result.accepted());
        assertTrue(result.rejectionReason().isEmpty());

        Optional<TrainingProposal> retrieved = proposalRepository.findById("PROP-MIX-005A");
        assertTrue(retrieved.isPresent());
        TrainingProposal proposal = retrieved.orElseThrow();
        assertEquals("PROP-MIX-005A", proposal.id());
        assertEquals("DOJO-01", proposal.dojoId());
        assertEquals("SES-001", proposal.sessionId());
        assertEquals(45, proposal.durationMinutes());
        assertEquals(exercises, proposal.exercises());
    }

    @Test
    void testGivenEmptyExercisesListWhenRegisterThenRejectedWithExercisesRequiredAndNotStored() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005C", 45, List.of());

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXERCISES_REQUIRED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-005C").isEmpty());
    }

    @Test
    void testGivenZeroDurationExerciseWhenRegisterThenRejectedWithInvalidExerciseDurationAndNotStored() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(0, Set.of(new Weapon("BO"))),
                new PhysicalExercise(45, PhysicalIntensity.LOW)
        );

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005D", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INVALID_EXERCISE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-005D").isEmpty());
    }

    @Test
    void testGivenNegativeDurationExerciseWhenRegisterThenRejectedWithInvalidExerciseDurationAndNotStored() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(-5, Set.of(new Weapon("BO"))),
                new PhysicalExercise(50, PhysicalIntensity.LOW)
        );

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-NEG", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INVALID_EXERCISE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-NEG").isEmpty());
    }

    @Test
    void testGivenExercisesSumLessThanDeclaredDurationWhenRegisterThenRejectedWithMismatchAndNotStored() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(25, Set.of(new Weapon("BO"))),
                new PhysicalExercise(20, PhysicalIntensity.LOW)
        );

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005B", 50, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-005B").isEmpty());
    }

    @Test
    void testGivenExercisesSumGreaterThanDeclaredDurationWhenRegisterThenRejectedWithMismatchAndNotStored() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(25, Set.of(new Weapon("BO"))),
                new PhysicalExercise(25, PhysicalIntensity.LOW)
        );

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-OVER", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-OVER").isEmpty());
    }
}
