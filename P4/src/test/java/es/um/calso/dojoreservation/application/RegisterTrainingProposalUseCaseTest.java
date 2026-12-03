package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;

class RegisterTrainingProposalUseCaseTest {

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
    void testGivenScheduledSessionOf60MinutesWhenRegister45MinuteProposalThenAccepted() {
        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        assertTrue(accepted);
    }

    @Test
    void testGivenAcceptedProposalWhenRetrievedByIdThenPreservesDojoSessionAndDuration() {
        useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        Optional<TrainingProposal> retrieved = proposalRepository.findById("PROP-001");

        assertTrue(retrieved.isPresent());
        TrainingProposal proposal = retrieved.orElseThrow();
        assertEquals("PROP-001", proposal.id());
        assertEquals("DOJO-01", proposal.dojoId());
        assertEquals("SES-001", proposal.sessionId());
        assertEquals(45, proposal.durationMinutes());
    }

    @Test
    void testGivenZeroDurationProposalWhenRegisterThenRejectedAndNotStored() {
        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-003", 0);

        assertFalse(accepted);
        assertTrue(proposalRepository.findById("PROP-003").isEmpty());
    }

    @Test
    void testGiven75MinuteProposalWhenRegisterWithOutcomeThenRejectedForExceedingDurationAndNotStored() {
        RegistrationResult result = useCase.registerWithOutcome("DOJO-01", "SES-001", "PROP-002", 75);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-002").isEmpty());
    }

    @Test
    void testGiven61MinuteProposalWhenRegisterWithOutcomeThenRejectedForExceedingDurationAndNotStored() {
        RegistrationResult result = useCase.registerWithOutcome("DOJO-01", "SES-001", "PROP-007", 61);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-007").isEmpty());
    }

    @Test
    void testGivenZeroDurationProposalWhenRegisterWithOutcomeThenRejectedForInvalidDurationAndNotStored() {
        RegistrationResult result = useCase.registerWithOutcome("DOJO-01", "SES-001", "PROP-003", 0);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INVALID_PROPOSAL_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-003").isEmpty());
    }
}
