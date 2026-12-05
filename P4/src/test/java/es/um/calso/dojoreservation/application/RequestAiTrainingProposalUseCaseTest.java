package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.CombinedExercise;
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
    private static final Weapon BO = new Weapon("BO");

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

    private static final String MALFORMED_BDD08_JSON = """
            {
              "proposalId": "PROP-IA-010",
              "durationMinutes": 30,
              {
                "type": "COMBINED",
                "description": "Basic mixed training",
                "durationMinutes": 30,
                "technical": {
                  "description": "BO basics",
                  "durationMinutes": 15,
                  "requiredWeapons": ["BO"]
                },
                "physical": {
                  "description": "Mobility",
                  "durationMinutes": 15,
                  "intensity": "LOW"
                }
              }
            }
            """;

    private static final String MISSING_DESCRIPTION_JSON = """
            {
              "proposalId": "PROP-IA-008",
              "durationMinutes": 20,
              "exercises": [
                {"type": "PHYSICAL", "durationMinutes": 20, "intensity": "LOW"}
              ]
            }
            """;

    private static final String ACCESS_ERROR_BDD09_JSON = """
            {"error": "Invalid access"}
            """;

    private static final String VALID_COMBINED_BDD10_JSON = """
            {
              "proposalId": "PROP-IA-010",
              "durationMinutes": 30,
              "exercises": [{
                "type": "COMBINED",
                "description": "Basic mixed training",
                "durationMinutes": 30,
                "technical": {
                  "description": "BO basics",
                  "durationMinutes": 15,
                  "requiredWeapons": ["BO"]
                },
                "physical": {
                  "description": "Mobility",
                  "durationMinutes": 15,
                  "intensity": "LOW"
                }
              }]
            }
            """;

    private static final String COMBINED_UNAVAILABLE_WEAPON_BDD11_JSON = """
            {
              "proposalId": "PROP-IA-011",
              "durationMinutes": 30,
              "exercises": [{
                "type": "COMBINED",
                "description": "Basic mixed training",
                "durationMinutes": 30,
                "technical": {
                  "description": "Nunchaku basics",
                  "durationMinutes": 15,
                  "requiredWeapons": ["NUNCHAKU"]
                },
                "physical": {
                  "description": "Mobility",
                  "durationMinutes": 15,
                  "intensity": "LOW"
                }
              }]
            }
            """;

    private static final String COMBINED_DISALLOWED_INTENSITY_BDD12_JSON = """
            {
              "proposalId": "PROP-IA-012",
              "durationMinutes": 30,
              "exercises": [{
                "type": "COMBINED",
                "description": "High-intensity mixed training",
                "durationMinutes": 30,
                "technical": {
                  "description": "BO basics",
                  "durationMinutes": 15,
                  "requiredWeapons": ["BO"]
                },
                "physical": {
                  "description": "Explosive sprints",
                  "durationMinutes": 15,
                  "intensity": "HIGH"
                }
              }]
            }
            """;

    private static final String COMBINED_UNBALANCED_BDD13D_JSON = """
            {
              "proposalId": "PROP-IA-013",
              "durationMinutes": 30,
              "exercises": [{
                "type": "COMBINED",
                "description": "Unbalanced mixed training",
                "durationMinutes": 30,
                "technical": {
                  "description": "BO basics",
                  "durationMinutes": 11,
                  "requiredWeapons": ["BO"]
                },
                "physical": {
                  "description": "Extended mobility",
                  "durationMinutes": 19,
                  "intensity": "LOW"
                }
              }]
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

    private RegistrationResult requestWithRawJson(String rawJson) {
        AiProposalProvider provider = new JsonAiProposalProvider((dojoId, sessionId) -> rawJson);
        RequestAiTrainingProposalUseCase useCase = new RequestAiTrainingProposalUseCase(provider, registerUseCase);
        return useCase.request(DOJO_ID, SESSION_ID);
    }

    @Test
    void testGivenValidAiProposalJsonWhenRequestedForSessionThenAcceptedAndStoredWithSelectedDojoAndSession() {
        RegistrationResult result = requestWithRawJson(VALID_AI_JSON);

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
                new TechnicalExercise(25, Set.of(BO)),
                new PhysicalExercise(20, PhysicalIntensity.LOW)
        ), proposal.exercises());
    }

    @Test
    void testGivenAiProposalExceedingDurationWithInvalidIntensityWhenRequestedThenRejectedForDurationAndNotStored() {
        RegistrationResult result = requestWithRawJson(EXCEEDING_DURATION_AND_HIGH_INTENSITY_JSON);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-IA-002").isEmpty());
    }

    @Test
    void testGivenMalformedAiJsonWhenRequestedThenRejectedAsExternalResponseInvalidAndNothingStoredForSession() {
        RegistrationResult result = requestWithRawJson(MALFORMED_BDD08_JSON);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), result.rejectionReason());
        assertTrue(proposalRepository.findBySession(DOJO_ID, SESSION_ID).isEmpty());
    }

    @Test
    void testGivenMalformedAiJsonWhenRequestedThenNeverInvokesRepositorySave() {
        TrainingProposalRepository repositoryMock = mock(TrainingProposalRepository.class);
        RegisterTrainingProposalUseCase registerWithMock =
                new RegisterTrainingProposalUseCase(dojoRepository, repositoryMock);
        AiProposalProvider provider = new JsonAiProposalProvider((dojoId, sessionId) -> MALFORMED_BDD08_JSON);
        RequestAiTrainingProposalUseCase useCase = new RequestAiTrainingProposalUseCase(provider, registerWithMock);

        RegistrationResult result = useCase.request(DOJO_ID, SESSION_ID);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), result.rejectionReason());
        verify(repositoryMock, never()).save(any());
    }

    @Test
    void testGivenAiJsonMissingRequiredDescriptionWhenRequestedThenRejectedAsExternalResponseInvalid() {
        RegistrationResult result = requestWithRawJson(MISSING_DESCRIPTION_JSON);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), result.rejectionReason());
        assertTrue(proposalRepository.findBySession(DOJO_ID, SESSION_ID).isEmpty());
    }

    @Test
    void testGivenProviderAccessErrorJsonWhenRequestedThenRejectedAsAiServiceUnavailableAndNothingStoredForSession() {
        RegistrationResult result = requestWithRawJson(ACCESS_ERROR_BDD09_JSON);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.AI_SERVICE_UNAVAILABLE), result.rejectionReason());
        assertTrue(proposalRepository.findBySession(DOJO_ID, SESSION_ID).isEmpty());
    }

    @Test
    void testGivenAiClientThrowsExceptionWhenRequestedThenRejectedAsAiServiceUnavailableAndNeverSavesProposal() {
        TrainingProposalRepository repositoryMock = mock(TrainingProposalRepository.class);
        RegisterTrainingProposalUseCase registerWithMock =
                new RegisterTrainingProposalUseCase(dojoRepository, repositoryMock);
        AiRawResponseClient failingClient = (dojoId, sessionId) -> {
            throw new IllegalStateException("AI endpoint unreachable");
        };
        AiProposalProvider provider = new JsonAiProposalProvider(failingClient);
        RequestAiTrainingProposalUseCase useCase = new RequestAiTrainingProposalUseCase(provider, registerWithMock);

        RegistrationResult result = useCase.request(DOJO_ID, SESSION_ID);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.AI_SERVICE_UNAVAILABLE), result.rejectionReason());
        verify(repositoryMock, never()).save(any());
    }

    @Test
    void testGivenValidCombinedAiProposalJsonWhenRequestedThenAcceptedAndStoredWithCombinedExercise() {
        RegistrationResult result = requestWithRawJson(VALID_COMBINED_BDD10_JSON);

        assertTrue(result.accepted());
        assertTrue(result.rejectionReason().isEmpty());

        Optional<TrainingProposal> retrieved = proposalRepository.findById("PROP-IA-010");
        assertTrue(retrieved.isPresent());
        TrainingProposal proposal = retrieved.orElseThrow();
        assertEquals(DOJO_ID, proposal.dojoId());
        assertEquals(SESSION_ID, proposal.sessionId());
        assertEquals(30, proposal.durationMinutes());
        assertEquals(List.of(
                new CombinedExercise(
                        new TechnicalExercise(15, Set.of(BO)),
                        new PhysicalExercise(15, PhysicalIntensity.LOW)
                )
        ), proposal.exercises());
    }

    @Test
    void testGivenCombinedAiProposalWithUnavailableWeaponWhenRequestedThenRejectedAndNotStored() {
        RegistrationResult result = requestWithRawJson(COMBINED_UNAVAILABLE_WEAPON_BDD11_JSON);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.REQUIRED_WEAPON_UNAVAILABLE), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-IA-011").isEmpty());
    }

    @Test
    void testGivenCombinedAiProposalWithDisallowedIntensityWhenRequestedThenRejectedAndNotStored() {
        RegistrationResult result = requestWithRawJson(COMBINED_DISALLOWED_INTENSITY_BDD12_JSON);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-IA-012").isEmpty());
    }

    private String combinedProposalJson(String proposalId, int technicalMinutes, int physicalMinutes,
                                        String weapon, String intensity) {
        return """
                {
                  "proposalId": "%s",
                  "durationMinutes": 30,
                  "exercises": [{
                    "type": "COMBINED",
                    "description": "Mixed training",
                    "durationMinutes": 30,
                    "technical": {
                      "description": "Technical block",
                      "durationMinutes": %d,
                      "requiredWeapons": ["%s"]
                    },
                    "physical": {
                      "description": "Physical block",
                      "durationMinutes": %d,
                      "intensity": "%s"
                    }
                  }]
                }
                """.formatted(proposalId, technicalMinutes, weapon, physicalMinutes, intensity);
    }

    private TrainingProposal requestAndRetrieveAcceptedCombined(String proposalId, int technicalMinutes,
                                                                int physicalMinutes) {
        RegistrationResult result = requestWithRawJson(
                combinedProposalJson(proposalId, technicalMinutes, physicalMinutes, "BO", "LOW"));
        assertTrue(result.accepted());
        assertTrue(result.rejectionReason().isEmpty());
        return proposalRepository.findById(proposalId).orElseThrow();
    }

    @Test
    void testGivenUnbalancedCombinedAiProposalWhenRequestedThenRejectedAndNotStored() {
        RegistrationResult result = requestWithRawJson(COMBINED_UNBALANCED_BDD13D_JSON);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.COMBINED_EXERCISE_UNBALANCED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-IA-013").isEmpty());
    }

    @Test
    void testGivenCombinedAiProposalsAtBalanceLimitsWhenRequestedThenAcceptedAndStoredWithSelectedSession() {
        TrainingProposal lowerLimit = requestAndRetrieveAcceptedCombined("PROP-IA-013B", 12, 18);
        assertEquals(DOJO_ID, lowerLimit.dojoId());
        assertEquals(SESSION_ID, lowerLimit.sessionId());
        assertEquals(30, lowerLimit.durationMinutes());

        TrainingProposal upperLimit = requestAndRetrieveAcceptedCombined("PROP-IA-013C", 18, 12);
        assertEquals(DOJO_ID, upperLimit.dojoId());
        assertEquals(SESSION_ID, upperLimit.sessionId());
        assertEquals(30, upperLimit.durationMinutes());
    }

    @Test
    void testGivenCombinedAiProposalExceedingTechnicalBalanceWhenRequestedThenRejectedAndNotStored() {
        RegistrationResult result = requestWithRawJson(
                combinedProposalJson("PROP-IA-013E", 19, 11, "BO", "LOW"));

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.COMBINED_EXERCISE_UNBALANCED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-IA-013E").isEmpty());
    }

    @Test
    void testGivenUnbalancedCombinedWithDisallowedIntensityAndMissingWeaponWhenRequestedThenPrioritizesBalance() {
        RegistrationResult result = requestWithRawJson(
                combinedProposalJson("PROP-IA-PRIO", 11, 19, "NUNCHAKU", "HIGH"));

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.COMBINED_EXERCISE_UNBALANCED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-IA-PRIO").isEmpty());
    }
}
