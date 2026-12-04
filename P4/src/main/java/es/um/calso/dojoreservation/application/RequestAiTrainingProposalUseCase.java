package es.um.calso.dojoreservation.application;

import java.util.Objects;

import es.um.calso.dojoreservation.domain.port.AiProposalDraft;
import es.um.calso.dojoreservation.domain.port.AiProposalFetchResult;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;

public class RequestAiTrainingProposalUseCase {

    private final AiProposalProvider aiProposalProvider;
    private final RegisterTrainingProposalUseCase registerTrainingProposalUseCase;

    public RequestAiTrainingProposalUseCase(AiProposalProvider aiProposalProvider,
                                            RegisterTrainingProposalUseCase registerTrainingProposalUseCase) {
        this.aiProposalProvider = Objects.requireNonNull(aiProposalProvider, "AI proposal provider is required");
        this.registerTrainingProposalUseCase =
                Objects.requireNonNull(registerTrainingProposalUseCase, "Register training proposal use case is required");
    }

    public RegistrationResult request(String dojoId, String sessionId) {
        AiProposalFetchResult fetchResult = aiProposalProvider.fetchProposal(dojoId, sessionId);
        if (fetchResult.failureReason().isPresent()) {
            return RegistrationResult.reject(fetchResult.failureReason().orElseThrow());
        }
        AiProposalDraft draft = fetchResult.draft().orElseThrow();
        return registerTrainingProposalUseCase.register(
                dojoId,
                sessionId,
                draft.proposalId(),
                draft.durationMinutes(),
                draft.exercises()
        );
    }
}
