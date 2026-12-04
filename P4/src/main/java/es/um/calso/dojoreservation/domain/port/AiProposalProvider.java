package es.um.calso.dojoreservation.domain.port;

public interface AiProposalProvider {

    AiProposalFetchResult fetchProposal(String dojoId, String sessionId);
}
