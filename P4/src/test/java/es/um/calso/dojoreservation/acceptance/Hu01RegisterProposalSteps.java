package es.um.calso.dojoreservation.acceptance;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class Hu01RegisterProposalSteps {

    private final DojoRepository dojoRepository = new InMemoryDojoRepository();
    private String selectedDojoId;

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
        throw new PendingException("Caso de uso de registro pendiente de implementar con TDD");
    }

    @Then("the proposal is accepted")
    public void theProposalIsAccepted() {
        throw new PendingException("Comprobación de aceptación pendiente");
    }

    @Then("proposal {string} can be retrieved with {int} minutes for dojo {string} and session {string}")
    public void proposalCanBeRetrieved(String proposalId, int durationMinutes, String dojoId, String sessionId) {
        throw new PendingException("Comprobación de recuperación pendiente");
    }
}
