package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.PhysicalIntensity;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.ai.AiRawResponseClient;
import es.um.calso.dojoreservation.infrastructure.ai.JsonAiProposalProvider;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;

class RequestAiTrainingProposalUseCaseTest {

    private static final String DOJO_ID = "DOJO-01";
    private static final String SESSION_ID = "SES-001";

    private static final String VALID_AI_JSON = """
            {
              "proposalId": "PROP-IA-001",
              "durationMinutes": 45,
              "exercises": [
                {"type": "TECHNICAL", "description": "Basic BO movements", "durationMinutes": 25, "requiredWeapons": ["BO"]},
                {"type": "PHYSICAL", "description": "Low-intensity mobility", "durationMinutes": 20, "intensity": "LOW"}
              ]
            }
            """;

    private static final String EXCEEDING_DURATION_AND_HIGH_INTENSITY_JSON = """
            {
              "proposalId": "PROP-IA-002",
              "durationMinutes": 75,
              "exercises": [
                {"type": "PHYSICAL", "description": "High-intensity conditioning", "durationMinutes": 75, "intensity": "HIGH"}
              ]
            }
            """;

    private DojoRepository dojoRepository;
    private TrainingProposalRepository proposalRepository;
    private RegisterTrainingProposalUseCase registerUseCase;

    @BeforeEach
    void setUp() {
        dojoRepository = new InMemoryDojoRepository();
        proposalRepository = new InMemoryTrainingProposalRepository();
        registerUseCase = new RegisterTrainingProposalUseCase(dojoRepository, proposalRepository);
    }

    @Test
    void testGivenValidAiProposalJsonWhenRequestedForSessionThenAcceptedAndStoredWithSelectedDojoAndSession() {
        AiRawResponseClient stubClient = (dojoId, sessionId) -> VALID_AI_JSON;
        AiProposalProvider provider = new JsonAiProposalProvider(stubClient);
        RequestAiTrainingProposalUseCase useCase = new RequestAiTrainingProposalUseCase(provider, registerUseCase);

        RegistrationResult result = useCase.request(DOJO_ID, SESSION_ID);

        assertTrue(result.accepted());
        assertTrue(result.rejectionReason().isEmpty());

        Optional<TrainingProposal> retrieved = proposalRepository.findById("PROP-IA-001");
        assertTrue(retrieved.isPresent());
        TrainingProposal proposal = retrieved.orElseThrow();
        assertEquals("PROP-IA-001", proposal.id());
        assertEquals(DOJO_ID, proposal.dojoId());
        assertEquals(SESSION_ID, proposal.sessionId());
        assertEquals(45, proposal.durationMinutes());
        assertEquals(List.of(
                new TechnicalExercise(25, Set.of(new Weapon("BO"))),
                new PhysicalExercise(20, PhysicalIntensity.LOW)
        ), proposal.exercises());
    }

    @Test
    void testGivenAiProposalExceedingDurationWithInvalidIntensityWhenRequestedThenRejectedForDurationAndNotStored() {
        AiRawResponseClient stubClient = (dojoId, sessionId) -> EXCEEDING_DURATION_AND_HIGH_INTENSITY_JSON;
        AiProposalProvider provider = new JsonAiProposalProvider(stubClient);
        RequestAiTrainingProposalUseCase useCase = new RequestAiTrainingProposalUseCase(provider, registerUseCase);

        RegistrationResult result = useCase.request(DOJO_ID, SESSION_ID);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-IA-002").isEmpty());
    }
}
