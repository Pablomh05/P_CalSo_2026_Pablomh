package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TrainingProposalTest {

    @Test
    void testCreatesValidProposalAndTrimsIdentifiers() {
        TrainingProposal proposal = new TrainingProposal(" PROP-001 ", " DOJO-01 ", " SES-001 ", 45);

        assertEquals("PROP-001", proposal.id());
        assertEquals("DOJO-01", proposal.dojoId());
        assertEquals("SES-001", proposal.sessionId());
        assertEquals(45, proposal.durationMinutes());
    }

    @Test
    void testRejectsNullOrBlankIdentifiers() {
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal(null, "DOJO-01", "SES-001", 30));
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal(" ", "DOJO-01", "SES-001", 30));
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal("PROP-001", " ", "SES-001", 30));
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal("PROP-001", "DOJO-01", "", 30));
    }

    @Test
    void testRejectsNonPositiveDuration() {
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal("PROP-003", "DOJO-01", "SES-001", 0));
        assertThrows(IllegalArgumentException.class, () -> new TrainingProposal("PROP-003", "DOJO-01", "SES-001", -10));
    }

    @Test
    void testFitsInSessionRespectsMaximumDurationBoundary() {
        TrainingSession session = new TrainingSession("SES-001", 60, TrainingLevel.BEGINNER);

        assertTrue(new TrainingProposal("PROP-006", "DOJO-01", "SES-001", 1).fitsIn(session));
        assertTrue(new TrainingProposal("PROP-005", "DOJO-01", "SES-001", 60).fitsIn(session));
        assertFalse(new TrainingProposal("PROP-007", "DOJO-01", "SES-001", 61).fitsIn(session));
    }
}
