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
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalDraft;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;

public class JsonAiProposalProvider implements AiProposalProvider {

    private static final String FIELD_DURATION_MINUTES = "durationMinutes";

    private final AiRawResponseClient rawResponseClient;
    private final ObjectMapper objectMapper;

    public JsonAiProposalProvider(AiRawResponseClient rawResponseClient) {
        this.rawResponseClient = Objects.requireNonNull(rawResponseClient, "AI raw response client is required");
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public AiProposalDraft fetchProposal(String dojoId, String sessionId) {
        String rawJson = rawResponseClient.fetchRawProposal(dojoId, sessionId);
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            String proposalId = root.get("proposalId").asText();
            int durationMinutes = root.get(FIELD_DURATION_MINUTES).asInt();
            List<Exercise> exercises = parseExercises(root.get("exercises"));
            return new AiProposalDraft(proposalId, durationMinutes, exercises);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to parse AI response JSON", e);
        }
    }

    private List<Exercise> parseExercises(JsonNode exercisesNode) {
        List<Exercise> exercises = new ArrayList<>();
        for (JsonNode exerciseNode : exercisesNode) {
            exercises.add(parseExercise(exerciseNode));
        }
        return exercises;
    }

    private Exercise parseExercise(JsonNode exerciseNode) {
        String type = exerciseNode.get("type").asText();
        int durationMinutes = exerciseNode.get(FIELD_DURATION_MINUTES).asInt();
        return switch (type) {
            case "TECHNICAL" -> new TechnicalExercise(durationMinutes, parseWeapons(exerciseNode.get("requiredWeapons")));
            case "PHYSICAL" -> new PhysicalExercise(durationMinutes,
                    PhysicalIntensity.valueOf(exerciseNode.get("intensity").asText()));
            default -> throw new IllegalArgumentException("Unsupported AI exercise type: " + type);
        };
    }

    private Set<Weapon> parseWeapons(JsonNode weaponsNode) {
        Set<Weapon> weapons = new HashSet<>();
        for (JsonNode weaponNode : weaponsNode) {
            weapons.add(new Weapon(weaponNode.asText()));
        }
        return weapons;
    }
}
