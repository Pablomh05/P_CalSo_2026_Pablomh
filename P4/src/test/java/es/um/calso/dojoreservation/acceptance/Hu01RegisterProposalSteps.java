package es.um.calso.dojoreservation.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import es.um.calso.dojoreservation.application.RegisterTrainingProposalUseCase;
import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class Hu01RegisterProposalSteps {

    private final DojoRepository dojoRepository = new InMemoryDojoRepository();
    private final TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
    private final RegisterTrainingProposalUseCase useCase =
            new RegisterTrainingProposalUseCase(dojoRepository, proposalRepository);

    private String selectedDojoId;
    private boolean accepted;

    @Given("dojo {string} has the scheduled session {string}")
    public void dojoHasTheScheduledSession(String dojoId, String sessionId) {
        Dojo dojo = dojoRepository.findById(dojoId)
                .orElseThrow(() -> new IllegalStateException("Dojo not found: " + dojoId));
        dojo.findSessionById(sessionId)
                .orElseThrow(() -> new IllegalStateException("Session not found: " + sessionId));
        selectedDojoId = dojo.id();
    }

    @When("the sensei registers proposal {string} of {int} minutes for session {string}")
    public void theSenseiRegistersProposalForSession(String proposalId, int durationMinutes, String sessionId) {
        accepted = useCase.register(selectedDojoId, sessionId, proposalId, durationMinutes);
    }

    @Then("the proposal is accepted")
    public void theProposalIsAccepted() {
        assertTrue(accepted);
    }

    @Then("proposal {string} can be retrieved with {int} minutes for dojo {string} and session {string}")
    public void proposalCanBeRetrieved(String proposalId, int durationMinutes, String dojoId, String sessionId) {
        Optional<TrainingProposal> retrieved = proposalRepository.findById(proposalId);
        assertTrue(retrieved.isPresent(), "Expected proposal to be stored: " + proposalId);

        TrainingProposal proposal = retrieved.orElseThrow();
        assertEquals(proposalId, proposal.id());
        assertEquals(durationMinutes, proposal.durationMinutes());
        assertEquals(dojoId, proposal.dojoId());
        assertEquals(sessionId, proposal.sessionId());
    }
}
