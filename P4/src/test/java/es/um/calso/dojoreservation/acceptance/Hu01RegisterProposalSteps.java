package es.um.calso.dojoreservation.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import es.um.calso.dojoreservation.application.RegisterTrainingProposalUseCase;
import es.um.calso.dojoreservation.application.RegistrationResult;
import es.um.calso.dojoreservation.domain.model.Dojo;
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
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class Hu01RegisterProposalSteps {

    private final DojoRepository dojoRepository = new InMemoryDojoRepository();
    private final TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
    private final RegisterTrainingProposalUseCase useCase =
            new RegisterTrainingProposalUseCase(dojoRepository, proposalRepository);

    private String selectedDojoId;
    private RegistrationResult lastResult;
    private List<Exercise> lastSubmittedExercises = List.of();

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
        lastSubmittedExercises = List.of();
        lastResult = useCase.register(selectedDojoId, sessionId, proposalId, durationMinutes);
    }

    @When("the sensei registers detailed proposal {string} of {int} minutes for session {string} with exercises:")
    public void theSenseiRegistersDetailedProposalWithExercises(String proposalId, int durationMinutes,
                                                                String sessionId, DataTable dataTable) {
        List<Exercise> exercises = parseExercises(dataTable);
        lastSubmittedExercises = exercises;
        lastResult = useCase.register(selectedDojoId, sessionId, proposalId, durationMinutes, exercises);
    }

    @When("the sensei registers detailed proposal {string} of {int} minutes for session {string} with no exercises")
    public void theSenseiRegistersDetailedProposalWithNoExercises(String proposalId, int durationMinutes,
                                                                  String sessionId) {
        lastSubmittedExercises = List.of();
        lastResult = useCase.register(selectedDojoId, sessionId, proposalId, durationMinutes, List.of());
    }

    @Then("the proposal is accepted")
    public void theProposalIsAccepted() {
        assertTrue(lastResult.accepted());
        assertTrue(lastResult.rejectionReason().isEmpty());
    }

    @Then("the proposal is rejected with reason {string}")
    public void theProposalIsRejectedWithReason(String expectedReason) {
        assertFalse(lastResult.accepted());
        assertEquals(Optional.of(RejectionReason.valueOf(expectedReason)), lastResult.rejectionReason());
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

    @Then("detailed proposal {string} can be retrieved with {int} minutes and {int} exercises for dojo {string} and session {string}")
    public void detailedProposalCanBeRetrieved(String proposalId, int durationMinutes, int expectedExerciseCount,
                                               String dojoId, String sessionId) {
        Optional<TrainingProposal> retrieved = proposalRepository.findById(proposalId);
        assertTrue(retrieved.isPresent(), "Expected detailed proposal to be stored: " + proposalId);

        TrainingProposal proposal = retrieved.orElseThrow();
        assertEquals(proposalId, proposal.id());
        assertEquals(durationMinutes, proposal.durationMinutes());
        assertEquals(dojoId, proposal.dojoId());
        assertEquals(sessionId, proposal.sessionId());
        assertEquals(expectedExerciseCount, proposal.exercises().size());
        assertEquals(lastSubmittedExercises, proposal.exercises());
    }

    @Then("proposal {string} is not stored")
    public void proposalIsNotStored(String proposalId) {
        assertTrue(proposalRepository.findById(proposalId).isEmpty(),
                "Expected rejected proposal not to be stored: " + proposalId);
    }

    private List<Exercise> parseExercises(DataTable dataTable) {
        List<Exercise> exercises = new ArrayList<>();
        for (Map<String, String> row : dataTable.asMaps(String.class, String.class)) {
            String type = row.get("type").trim();
            int duration = Integer.parseInt(row.get("duration").trim());
            if ("TECHNICAL".equals(type)) {
                exercises.add(new TechnicalExercise(duration, parseWeapons(row.get("weapons"))));
            } else if ("PHYSICAL".equals(type)) {
                PhysicalIntensity intensity = PhysicalIntensity.valueOf(row.get("intensity").trim());
                exercises.add(new PhysicalExercise(duration, intensity));
            } else {
                throw new IllegalArgumentException("Unsupported exercise type: " + type);
            }
        }
        return exercises;
    }

    private Set<Weapon> parseWeapons(String weaponsCell) {
        if (weaponsCell == null || weaponsCell.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(weaponsCell.split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .map(Weapon::new)
                .collect(Collectors.toSet());
    }
}
