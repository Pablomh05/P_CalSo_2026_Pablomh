package es.um.calso.dojoreservation.infrastructure.ai;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.PhysicalIntensity;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalDraft;
import es.um.calso.dojoreservation.domain.port.AiProposalFetchResult;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;

public class JsonAiProposalProvider implements AiProposalProvider {

    private static final String FIELD_DURATION_MINUTES = "durationMinutes";
    private static final String FIELD_DESCRIPTION = "description";

    private final AiRawResponseClient rawResponseClient;
    private final ObjectMapper objectMapper;

    public JsonAiProposalProvider(AiRawResponseClient rawResponseClient) {
        this.rawResponseClient = Objects.requireNonNull(rawResponseClient, "AI raw response client is required");
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public AiProposalFetchResult fetchProposal(String dojoId, String sessionId) {
        String rawJson;
        try {
            rawJson = rawResponseClient.fetchRawProposal(dojoId, sessionId);
        } catch (RuntimeException e) {
            return AiProposalFetchResult.failure(RejectionReason.AI_SERVICE_UNAVAILABLE);
        }
        if (rawJson == null || rawJson.isBlank()) {
            return AiProposalFetchResult.failure(RejectionReason.EXTERNAL_RESPONSE_INVALID);
        }
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            if (root == null || !root.isObject()) {
                return AiProposalFetchResult.failure(RejectionReason.EXTERNAL_RESPONSE_INVALID);
            }
            if (root.hasNonNull("error")) {
                return AiProposalFetchResult.failure(RejectionReason.AI_SERVICE_UNAVAILABLE);
            }
            String proposalId = requireNonBlankText(root, "proposalId");
            int durationMinutes = requireInt(root, FIELD_DURATION_MINUTES);
            List<Exercise> exercises = parseExercises(root.get("exercises"));
            return AiProposalFetchResult.success(new AiProposalDraft(proposalId, durationMinutes, exercises));
        } catch (JsonProcessingException | IllegalArgumentException e) {
            return AiProposalFetchResult.failure(RejectionReason.EXTERNAL_RESPONSE_INVALID);
        }
    }

    private List<Exercise> parseExercises(JsonNode exercisesNode) {
        if (exercisesNode == null || !exercisesNode.isArray()) {
            throw new IllegalArgumentException("Exercises array is required");
        }
        List<Exercise> exercises = new ArrayList<>();
        for (JsonNode exerciseNode : exercisesNode) {
            exercises.add(parseExercise(exerciseNode));
        }
        return exercises;
    }

    private Exercise parseExercise(JsonNode exerciseNode) {
        if (exerciseNode == null || !exerciseNode.isObject()) {
            throw new IllegalArgumentException("Exercise object is required");
        }
        String type = requireNonBlankText(exerciseNode, "type");
        requireNonBlankText(exerciseNode, FIELD_DESCRIPTION);
        int durationMinutes = requireInt(exerciseNode, FIELD_DURATION_MINUTES);
        return switch (type) {
            case "TECHNICAL" -> new TechnicalExercise(durationMinutes, parseWeapons(exerciseNode.get("requiredWeapons")));
            case "PHYSICAL" -> new PhysicalExercise(durationMinutes,
                    PhysicalIntensity.valueOf(requireNonBlankText(exerciseNode, "intensity")));
            default -> throw new IllegalArgumentException("Unsupported AI exercise type: " + type);
        };
    }

    private Set<Weapon> parseWeapons(JsonNode weaponsNode) {
        if (weaponsNode == null || !weaponsNode.isArray()) {
            throw new IllegalArgumentException("Required weapons array is required");
        }
        Set<Weapon> weapons = new HashSet<>();
        for (JsonNode weaponNode : weaponsNode) {
            if (weaponNode == null || !weaponNode.isTextual() || weaponNode.asText().isBlank()) {
                throw new IllegalArgumentException("Weapon name must be non-blank text");
            }
            weapons.add(new Weapon(weaponNode.asText()));
        }
        return weapons;
    }

    private String requireNonBlankText(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        if (field == null || !field.isTextual() || field.asText().isBlank()) {
            throw new IllegalArgumentException("Missing or invalid text field: " + fieldName);
        }
        return field.asText();
    }

    private int requireInt(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        if (field == null || !field.isIntegralNumber()) {
            throw new IllegalArgumentException("Missing or invalid integer field: " + fieldName);
        }
        return field.asInt();
    }
}
