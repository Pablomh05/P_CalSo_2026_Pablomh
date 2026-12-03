Feature: Request and evaluate AI-suggested training proposals

  Scenario: BDD-06 - Accept a valid AI proposal with technical and physical exercises
    Given the sensei selects scheduled session "SES-001" of dojo "DOJO-01"
    And the AI provider returns the JSON response:
      """
      {
        "proposalId": "PROP-IA-001",
        "durationMinutes": 45,
        "exercises": [
          {"type": "TECHNICAL", "description": "Basic BO movements", "durationMinutes": 25, "requiredWeapons": ["BO"]},
          {"type": "PHYSICAL", "description": "Low-intensity mobility", "durationMinutes": 20, "intensity": "LOW"}
        ]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the AI proposal is accepted
    And AI proposal "PROP-IA-001" can be retrieved with 45 minutes and 2 exercises for dojo "DOJO-01" and session "SES-001"
