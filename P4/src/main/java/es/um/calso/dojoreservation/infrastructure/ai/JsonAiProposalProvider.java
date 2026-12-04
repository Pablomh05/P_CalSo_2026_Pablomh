package es.um.calso.dojoreservation.infrastructure.ai;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.um.calso.dojoreservation.domain.model.CombinedExercise;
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
        return parseRawResponse(rawJson);
    }

    private AiProposalFetchResult parseRawResponse(String rawJson) {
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
            return AiProposalFetchResult.success(parseProposalDraft(root));
        } catch (JsonProcessingException | IllegalArgumentException e) {
            return AiProposalFetchResult.failure(RejectionReason.EXTERNAL_RESPONSE_INVALID);
        }
    }

    private AiProposalDraft parseProposalDraft(JsonNode root) {
        String proposalId = requireNonBlankText(root, "proposalId");
        int durationMinutes = requireInt(root, FIELD_DURATION_MINUTES);
        List<Exercise> exercises = parseExercises(root.get("exercises"));
        return new AiProposalDraft(proposalId, durationMinutes, exercises);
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
        return switch (type) {
            case "TECHNICAL" -> parseTechnicalExercise(exerciseNode);
            case "PHYSICAL" -> parsePhysicalExercise(exerciseNode);
            case "COMBINED" -> parseCombinedExercise(exerciseNode);
            default -> throw new IllegalArgumentException("Unsupported AI exercise type: " + type);
        };
    }

    private TechnicalExercise parseTechnicalExercise(JsonNode node) {
        requireNonBlankText(node, FIELD_DESCRIPTION);
        int durationMinutes = requireInt(node, FIELD_DURATION_MINUTES);
        return new TechnicalExercise(durationMinutes, parseWeapons(node.get("requiredWeapons")));
    }

    private PhysicalExercise parsePhysicalExercise(JsonNode node) {
        requireNonBlankText(node, FIELD_DESCRIPTION);
        int durationMinutes = requireInt(node, FIELD_DURATION_MINUTES);
        return new PhysicalExercise(durationMinutes,
                PhysicalIntensity.valueOf(requireNonBlankText(node, "intensity")));
    }

    private CombinedExercise parseCombinedExercise(JsonNode node) {
        requireNonBlankText(node, FIELD_DESCRIPTION);
        int declaredDuration = requireInt(node, FIELD_DURATION_MINUTES);
        JsonNode technicalNode = requireObject(node, "technical");
        JsonNode physicalNode = requireObject(node, "physical");
        CombinedExercise combined = new CombinedExercise(
                parseTechnicalExercise(technicalNode),
                parsePhysicalExercise(physicalNode)
        );
        if (combined.durationMinutes() != declaredDuration) {
            throw new IllegalArgumentException("Combined exercise duration must equal sum of components");
        }
        return combined;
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

    private JsonNode requireObject(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        if (field == null || !field.isObject()) {
            throw new IllegalArgumentException("Missing or invalid object field: " + fieldName);
        }
        return field;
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
