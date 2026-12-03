package es.um.calso.dojoreservation.application;

import java.util.Objects;
import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.RejectionReason;

public record RegistrationResult(boolean accepted, Optional<RejectionReason> rejectionReason) {

    public static RegistrationResult accept() {
        return new RegistrationResult(true, Optional.empty());
    }

    public static RegistrationResult reject(RejectionReason reason) {
        Objects.requireNonNull(reason, "Rejection reason is required");
        return new RegistrationResult(false, Optional.of(reason));
    }
}
