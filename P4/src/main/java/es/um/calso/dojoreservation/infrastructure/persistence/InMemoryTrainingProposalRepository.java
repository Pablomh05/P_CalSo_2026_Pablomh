package es.um.calso.dojoreservation.infrastructure.persistence;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;

public class InMemoryTrainingProposalRepository implements TrainingProposalRepository {

    private final Map<String, TrainingProposal> proposals = new HashMap<>();

    @Override
    public void save(TrainingProposal proposal) {
        Objects.requireNonNull(proposal, "Training proposal is required");
        proposals.put(proposal.id(), proposal);
    }

    @Override
    public Optional<TrainingProposal> findById(String proposalId) {
        if (proposalId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(proposals.get(proposalId));
    }

    @Override
    public List<TrainingProposal> findBySession(String dojoId, String sessionId) {
        return proposals.values().stream()
                .filter(proposal -> proposal.dojoId().equals(dojoId) && proposal.sessionId().equals(sessionId))
                .toList();
    }
}
