package es.um.calso.dojoreservation.domain.port;

public interface AiProposalProvider {

    AiProposalDraft fetchProposal(String dojoId, String sessionId);
}
