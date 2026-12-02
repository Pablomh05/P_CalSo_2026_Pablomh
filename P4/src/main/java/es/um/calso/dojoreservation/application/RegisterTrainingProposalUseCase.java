package es.um.calso.dojoreservation.application;

import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;

public class RegisterTrainingProposalUseCase {

    private final DojoRepository dojoRepository;
    private final TrainingProposalRepository proposalRepository;

    public RegisterTrainingProposalUseCase(DojoRepository dojoRepository,
                                           TrainingProposalRepository proposalRepository) {
        this.dojoRepository = Objects.requireNonNull(dojoRepository, "Dojo repository is required");
        this.proposalRepository = Objects.requireNonNull(proposalRepository, "Proposal repository is required");
    }

    public boolean register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        Dojo dojo = dojoRepository.findById(dojoId)
                .orElseThrow(() -> new IllegalArgumentException("Dojo not found: " + dojoId));
        TrainingSession session = dojo.findSessionById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        if (durationMinutes <= 0 || durationMinutes > session.maximumDurationMinutes()) {
            return false;
        }

        TrainingProposal proposal = new TrainingProposal(proposalId, dojo.id(), session.id(), durationMinutes);
        proposalRepository.save(proposal);
        return true;
    }
}
