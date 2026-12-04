package es.um.calso.dojoreservation.domain.port;

import java.util.List;
import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.Exercise;

public record AiProposalDraft(String proposalId, int durationMinutes, List<Exercise> exercises) {

    public AiProposalDraft {
        Objects.requireNonNull(exercises, "Exercises list is required");
        exercises = List.copyOf(exercises);
    }
}
