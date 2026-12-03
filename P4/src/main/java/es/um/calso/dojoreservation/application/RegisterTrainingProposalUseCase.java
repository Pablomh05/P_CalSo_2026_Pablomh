package es.um.calso.dojoreservation.application;

import java.util.List;
import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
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

    public RegistrationResult register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        Dojo dojo = dojoRepository.findById(dojoId)
                .orElseThrow(() -> new IllegalArgumentException("Dojo not found: " + dojoId));
        TrainingSession session = dojo.findSessionById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        if (durationMinutes <= 0) {
            return RegistrationResult.reject(RejectionReason.INVALID_PROPOSAL_DURATION);
        }

        TrainingProposal proposal = new TrainingProposal(proposalId, dojo.id(), session.id(), durationMinutes);
        if (!proposal.fitsIn(session)) {
            return RegistrationResult.reject(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION);
        }

        proposalRepository.save(proposal);
        return RegistrationResult.accept();
    }

    public RegistrationResult register(String dojoId, String sessionId, String proposalId, int durationMinutes,
                                       List<Exercise> exercises) {
        Dojo dojo = dojoRepository.findById(dojoId)
                .orElseThrow(() -> new IllegalArgumentException("Dojo not found: " + dojoId));
        TrainingSession session = dojo.findSessionById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        if (durationMinutes <= 0) {
            return RegistrationResult.reject(RejectionReason.INVALID_PROPOSAL_DURATION);
        }

        List<Exercise> exerciseList = exercises == null ? List.of() : exercises;
        TrainingProposal proposal = new TrainingProposal(proposalId, dojo.id(), session.id(), durationMinutes, exerciseList);
        if (!proposal.fitsIn(session)) {
            return RegistrationResult.reject(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION);
        }
        if (proposal.exercises().isEmpty()) {
            return RegistrationResult.reject(RejectionReason.EXERCISES_REQUIRED);
        }
        boolean hasInvalidExerciseDuration = proposal.exercises().stream()
                .anyMatch(exercise -> exercise.durationMinutes() <= 0);
        if (hasInvalidExerciseDuration) {
            return RegistrationResult.reject(RejectionReason.INVALID_EXERCISE_DURATION);
        }
        int totalExercisesDuration = proposal.exercises().stream()
                .mapToInt(Exercise::durationMinutes)
                .sum();
        if (totalExercisesDuration != proposal.durationMinutes()) {
            return RegistrationResult.reject(RejectionReason.EXERCISE_DURATION_MISMATCH);
        }

        proposalRepository.save(proposal);
        return RegistrationResult.accept();
    }
}
