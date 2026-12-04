package es.um.calso.dojoreservation.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.port.AiProposalFetchResult;

class JsonAiProposalProviderTest {

    private static final String DOJO_ID = "DOJO-01";
    private static final String SESSION_ID = "SES-001";

    private AiProposalFetchResult fetchWithRawResponse(String rawResponse) {
        return new JsonAiProposalProvider((dojoId, sessionId) -> rawResponse).fetchProposal(DOJO_ID, SESSION_ID);
    }

    @Test
    void testGivenNullOrBlankRawResponseWhenFetchingProposalThenReturnsExternalResponseInvalid() {
        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), fetchWithRawResponse(null).failureReason());
        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), fetchWithRawResponse("   ").failureReason());
    }

    @Test
    void testGivenNonObjectJsonRootWhenFetchingProposalThenReturnsExternalResponseInvalid() {
        AiProposalFetchResult result = fetchWithRawResponse("[1, 2, 3]");

        assertTrue(result.draft().isEmpty());
        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), result.failureReason());
    }

    @Test
    void testGivenUnsupportedExerciseTypeJsonWhenFetchingProposalThenReturnsExternalResponseInvalid() {
        String unsupportedTypeJson = """
                {
                  "proposalId": "PROP-IA-999",
                  "durationMinutes": 20,
                  "exercises": [
                    {"type": "CARDIO", "description": "Running", "durationMinutes": 20}
                  ]
                }
                """;

        AiProposalFetchResult result = fetchWithRawResponse(unsupportedTypeJson);

        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), result.failureReason());
    }

    @Test
    void testGivenCombinedDurationMismatchJsonWhenFetchingProposalThenReturnsExternalResponseInvalid() {
        String mismatchedCombinedJson = """
                {
                  "proposalId": "PROP-IA-010",
                  "durationMinutes": 30,
                  "exercises": [{
                    "type": "COMBINED",
                    "description": "Basic mixed training",
                    "durationMinutes": 30,
                    "technical": {
                      "description": "BO basics",
                      "durationMinutes": 10,
                      "requiredWeapons": ["BO"]
                    },
                    "physical": {
                      "description": "Mobility",
                      "durationMinutes": 15,
                      "intensity": "LOW"
                    }
                  }]
                }
                """;

        AiProposalFetchResult result = fetchWithRawResponse(mismatchedCombinedJson);

        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), result.failureReason());
    }

    @Test
    void testGivenCombinedMissingComponentJsonWhenFetchingProposalThenReturnsExternalResponseInvalid() {
        String missingPhysicalJson = """
                {
                  "proposalId": "PROP-IA-010",
                  "durationMinutes": 30,
                  "exercises": [{
                    "type": "COMBINED",
                    "description": "Incomplete combined",
                    "durationMinutes": 30,
                    "technical": {
                      "description": "BO basics",
                      "durationMinutes": 15,
                      "requiredWeapons": ["BO"]
                    }
                  }]
                }
                """;

        AiProposalFetchResult result = fetchWithRawResponse(missingPhysicalJson);

        assertEquals(Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID), result.failureReason());
    }
}
