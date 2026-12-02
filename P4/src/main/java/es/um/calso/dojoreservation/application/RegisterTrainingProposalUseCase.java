package es.um.calso.dojoreservation.application;

import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;

public class RegisterTrainingProposalUseCase {

    private final DojoRepository dojoRepository;

    public RegisterTrainingProposalUseCase(DojoRepository dojoRepository) {
        this.dojoRepository = Objects.requireNonNull(dojoRepository, "Dojo repository is required");
    }

    public boolean register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        Dojo dojo = dojoRepository.findById(dojoId)
                .orElseThrow(() -> new IllegalArgumentException("Dojo not found: " + dojoId));
        TrainingSession session = dojo.findSessionById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));
        return durationMinutes <= session.maximumDurationMinutes();
    }
}
