package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.Money;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.PhysicalIntensity;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingLevel;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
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
    void testGivenNullExercisesListWhenRegisterThenRejectedWithExercisesRequiredAndNotStored() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-NULL", 45, null);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXERCISES_REQUIRED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-NULL").isEmpty());
    }

    @Test
    void testGivenNonPositiveDurationAndEmptyExercisesWhenRegisterThenInvalidDurationTakesPriority() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-PRIO-DUR", 0, List.of());

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INVALID_PROPOSAL_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-PRIO-DUR").isEmpty());
    }

    @Test
    void testGivenExceedingDurationAndEmptyExercisesWhenRegisterThenExceedsAvailableDurationTakesPriority() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-PRIO-MAX", 75, List.of());

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-PRIO-MAX").isEmpty());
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

    @Test
    void testGivenDisallowedIntensityForBeginnerSessionWhenRegisterThenRejectedAndNotStored() {
        RegistrationResult highResult = useCase.register("DOJO-01", "SES-001", "PROP-FIS-005", 45,
                List.of(new PhysicalExercise(45, PhysicalIntensity.HIGH)));

        assertFalse(highResult.accepted());
        assertEquals(Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED), highResult.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-FIS-005").isEmpty());

        RegistrationResult mediumResult = useCase.register("DOJO-01", "SES-001", "PROP-FIS-MED", 45,
                List.of(new PhysicalExercise(45, PhysicalIntensity.MEDIUM)));

        assertFalse(mediumResult.accepted());
        assertEquals(Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED), mediumResult.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-FIS-MED").isEmpty());
    }

    @Test
    void testGivenIntermediateSessionWhenRegisterThenMediumAcceptedAndHighRejected() {
        DojoRepository customDojos = new InMemoryDojoRepository(List.of(
                new Dojo("DOJO-INT", "Dojo Medio", Money.euros("40"),
                        Set.of(new Weapon("BO")),
                        Set.of(new TrainingSession("SES-INT", 60, TrainingLevel.INTERMEDIATE)))));
        TrainingProposalRepository customProposals = new InMemoryTrainingProposalRepository();
        RegisterTrainingProposalUseCase customUseCase =
                new RegisterTrainingProposalUseCase(customDojos, customProposals);

        RegistrationResult mediumResult = customUseCase.register("DOJO-INT", "SES-INT", "PROP-INT-OK", 45,
                List.of(new PhysicalExercise(45, PhysicalIntensity.MEDIUM)));
        assertTrue(mediumResult.accepted());

        RegistrationResult highResult = customUseCase.register("DOJO-INT", "SES-INT", "PROP-INT-HIGH", 45,
                List.of(new PhysicalExercise(45, PhysicalIntensity.HIGH)));
        assertFalse(highResult.accepted());
        assertEquals(Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED), highResult.rejectionReason());
        assertTrue(customProposals.findById("PROP-INT-HIGH").isEmpty());
    }

    @Test
    void testGivenAdvancedSessionWhenRegisterWithHighIntensityThenAccepted() {
        DojoRepository customDojos = new InMemoryDojoRepository(List.of(
                new Dojo("DOJO-ADV", "Dojo Avanzado", Money.euros("40"),
                        Set.of(new Weapon("BO")),
                        Set.of(new TrainingSession("SES-ADV", 60, TrainingLevel.ADVANCED)))));
        TrainingProposalRepository customProposals = new InMemoryTrainingProposalRepository();
        RegisterTrainingProposalUseCase customUseCase =
                new RegisterTrainingProposalUseCase(customDojos, customProposals);

        RegistrationResult highResult = customUseCase.register("DOJO-ADV", "SES-ADV", "PROP-ADV-OK", 45,
                List.of(new PhysicalExercise(45, PhysicalIntensity.HIGH)));
        assertTrue(highResult.accepted());
        assertTrue(customProposals.findById("PROP-ADV-OK").isPresent());
    }

    @Test
    void testGivenUnavailableRequiredWeaponWhenRegisterThenRejectedAndNotStored() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-TEC-004", 45,
                List.of(new TechnicalExercise(45, Set.of(new Weapon("NUNCHAKU")))));

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.REQUIRED_WEAPON_UNAVAILABLE), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-TEC-004").isEmpty());
    }

    @Test
    void testGivenMultipleWeaponsWithOneUnavailableWhenRegisterThenRejectedAndNotStored() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-TEC-MULTI", 45,
                List.of(new TechnicalExercise(45, Set.of(new Weapon("BO"), new Weapon("SAI")))));

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.REQUIRED_WEAPON_UNAVAILABLE), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-TEC-MULTI").isEmpty());
    }

    @Test
    void testGivenTechnicalExerciseWithNoWeaponsRequiredWhenRegisterThenAccepted() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-TEC-EMPTY", 45,
                List.of(new TechnicalExercise(45, Set.of())));

        assertTrue(result.accepted());
        assertTrue(proposalRepository.findById("PROP-TEC-EMPTY").isPresent());
    }

    @Test
    void testGivenBothDisallowedIntensityAndUnavailableWeaponWhenRegisterThenIntensityTakesPriority() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(25, Set.of(new Weapon("NUNCHAKU"))),
                new PhysicalExercise(20, PhysicalIntensity.HIGH)
        );

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-PRIO-01", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-PRIO-01").isEmpty());
    }
}
