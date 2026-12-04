package es.um.calso.dojoreservation.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import es.um.calso.dojoreservation.application.RegisterTrainingProposalUseCase;
import es.um.calso.dojoreservation.application.RegistrationResult;
import es.um.calso.dojoreservation.application.RequestAiTrainingProposalUseCase;
import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.ai.AiRawResponseClient;
import es.um.calso.dojoreservation.infrastructure.ai.JsonAiProposalProvider;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class Hu03AiProposalSteps {

    private final DojoRepository dojoRepository = new InMemoryDojoRepository();
    private final TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
    private final RegisterTrainingProposalUseCase registerUseCase =
            new RegisterTrainingProposalUseCase(dojoRepository, proposalRepository);

    private String selectedDojoId;
    private String rawJsonResponse;
    private RegistrationResult lastResult;

    @Given("the sensei selects scheduled session {string} of dojo {string}")
    public void theSenseiSelectsScheduledSessionOfDojo(String sessionId, String dojoId) {
        Dojo dojo = dojoRepository.findById(dojoId)
                .orElseThrow(() -> new IllegalStateException("Dojo not found: " + dojoId));
        dojo.findSessionById(sessionId)
                .orElseThrow(() -> new IllegalStateException("Session not found: " + sessionId));
        selectedDojoId = dojo.id();
    }

    @Given("the AI provider returns the JSON response:")
    public void theAiProviderReturnsTheJsonResponse(String docString) {
        rawJsonResponse = docString;
    }

    @When("the sensei requests an AI proposal for session {string}")
    public void theSenseiRequestsAnAiProposalForSession(String sessionId) {
        AiRawResponseClient stubClient = (dojoId, requestedSessionId) -> rawJsonResponse;
        AiProposalProvider provider = new JsonAiProposalProvider(stubClient);
        RequestAiTrainingProposalUseCase useCase = new RequestAiTrainingProposalUseCase(provider, registerUseCase);
        lastResult = useCase.request(selectedDojoId, sessionId);
    }

    @Then("the AI proposal is accepted")
    public void theAiProposalIsAccepted() {
        assertTrue(lastResult.accepted());
        assertTrue(lastResult.rejectionReason().isEmpty());
    }

    @Then("AI proposal {string} can be retrieved with {int} minutes and {int} exercise(s) for dojo {string} and session {string}")
    public void aiProposalCanBeRetrieved(String proposalId, int durationMinutes, int expectedExerciseCount,
                                         String dojoId, String sessionId) {
        Optional<TrainingProposal> retrieved = proposalRepository.findById(proposalId);
        assertTrue(retrieved.isPresent(), "Expected AI proposal to be stored: " + proposalId);

        TrainingProposal proposal = retrieved.orElseThrow();
        assertEquals(proposalId, proposal.id());
        assertEquals(durationMinutes, proposal.durationMinutes());
        assertEquals(dojoId, proposal.dojoId());
        assertEquals(sessionId, proposal.sessionId());
        assertEquals(expectedExerciseCount, proposal.exercises().size());
    }

    @Then("the AI proposal is rejected with reason {string}")
    public void theAiProposalIsRejectedWithReason(String reasonName) {
        assertFalse(lastResult.accepted());
        assertEquals(Optional.of(RejectionReason.valueOf(reasonName)), lastResult.rejectionReason());
    }

    @Then("AI proposal {string} is not stored")
    public void aiProposalIsNotStored(String proposalId) {
        assertTrue(proposalRepository.findById(proposalId).isEmpty(),
                "Expected rejected AI proposal not to be stored: " + proposalId);
    }

    @Then("no AI proposals are stored for session {string}")
    public void noAiProposalsAreStoredForSession(String sessionId) {
        assertTrue(proposalRepository.findBySession(selectedDojoId, sessionId).isEmpty(),
                "Expected no AI proposals to be stored for session: " + sessionId);
    }
}
