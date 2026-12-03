package es.um.calso.dojoreservation.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record TrainingProposal(String id, String dojoId, String sessionId, int durationMinutes,
                               List<Exercise> exercises) {

    public TrainingProposal {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Proposal id is required");
        }
        if (dojoId == null || dojoId.isBlank()) {
            throw new IllegalArgumentException("Dojo id is required");
        }
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session id is required");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Proposal duration must be positive");
        }
        id = id.trim();
        dojoId = dojoId.trim();
        sessionId = sessionId.trim();
        exercises = List.copyOf(Objects.requireNonNull(exercises, "Exercises list is required"));
    }

    public TrainingProposal(String id, String dojoId, String sessionId, int durationMinutes) {
        this(id, dojoId, sessionId, durationMinutes, List.of());
    }

    public boolean fitsIn(TrainingSession session) {
        Objects.requireNonNull(session, "Training session is required");
        return durationMinutes <= session.maximumDurationMinutes();
    }

    public int totalExerciseDuration() {
        return exercises.stream()
                .mapToInt(Exercise::durationMinutes)
                .sum();
    }

    public Optional<RejectionReason> validateExerciseStructure() {
        if (exercises.isEmpty()) {
            return Optional.of(RejectionReason.EXERCISES_REQUIRED);
        }
        boolean hasInvalidDuration = exercises.stream()
                .anyMatch(exercise -> exercise.durationMinutes() <= 0);
        if (hasInvalidDuration) {
            return Optional.of(RejectionReason.INVALID_EXERCISE_DURATION);
        }
        if (totalExerciseDuration() != durationMinutes) {
            return Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH);
        }
        return Optional.empty();
    }

    public boolean hasAllowedIntensityFor(TrainingSession session) {
        Objects.requireNonNull(session, "Training session is required");
        return exercises.stream()
                .allMatch(exercise -> exercise.isIntensityAllowedFor(session.level()));
    }

    public boolean hasRequiredWeaponsAvailableIn(Dojo dojo) {
        Objects.requireNonNull(dojo, "Dojo is required");
        return exercises.stream()
                .allMatch(exercise -> exercise.areWeaponsAvailableIn(dojo));
    }
}
