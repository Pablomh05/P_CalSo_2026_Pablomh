package es.um.calso.dojoreservation.infrastructure.ai;

@FunctionalInterface
public interface AiRawResponseClient {

    String fetchRawProposal(String dojoId, String sessionId);
}
