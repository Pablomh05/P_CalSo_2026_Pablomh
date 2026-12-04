package es.um.calso.dojoreservation.domain.port;

import java.util.Objects;
import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.RejectionReason;

public record AiProposalFetchResult(Optional<AiProposalDraft> draft, Optional<RejectionReason> failureReason) {

    public static AiProposalFetchResult success(AiProposalDraft draft) {
        Objects.requireNonNull(draft, "AI proposal draft is required");
        return new AiProposalFetchResult(Optional.of(draft), Optional.empty());
    }

    public static AiProposalFetchResult failure(RejectionReason reason) {
        Objects.requireNonNull(reason, "Failure reason is required");
        return new AiProposalFetchResult(Optional.empty(), Optional.of(reason));
    }
}
