package es.um.calso.dojoreservation.domain.port;

import java.util.List;
import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;

public interface TrainingProposalRepository {

    void save(TrainingProposal proposal);

    Optional<TrainingProposal> findById(String proposalId);

    List<TrainingProposal> findBySession(String dojoId, String sessionId);
}
