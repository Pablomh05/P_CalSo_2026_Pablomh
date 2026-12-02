package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;

class RegisterTrainingProposalUseCaseTest {

    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegister45MinuteProposalThenAccepted() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        RegisterTrainingProposalUseCase useCase = new RegisterTrainingProposalUseCase(dojoRepository);

        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        assertTrue(accepted);
    }
}
