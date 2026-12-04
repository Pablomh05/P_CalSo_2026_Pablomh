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

  Scenario: BDD-07 - Reject an AI proposal that exceeds available session duration
    Given the sensei selects scheduled session "SES-001" of dojo "DOJO-01"
    And the AI provider returns the JSON response:
      """
      {
        "proposalId": "PROP-IA-002",
        "durationMinutes": 75,
        "exercises": [
          {"type": "PHYSICAL", "description": "High-intensity conditioning", "durationMinutes": 75, "intensity": "HIGH"}
        ]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the AI proposal is rejected with reason "PROPOSAL_EXCEEDS_AVAILABLE_DURATION"
    And AI proposal "PROP-IA-002" is not stored

  Scenario: BDD-08 - Reject a malformed JSON response from the AI provider
    Given the sensei selects scheduled session "SES-001" of dojo "DOJO-01"
    And the AI provider returns the JSON response:
      """
      {
        "proposalId": "PROP-IA-010",
        "durationMinutes": 30,
        {
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 15,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 15,
            "intensity": "LOW"
          }
        }
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the AI proposal is rejected with reason "EXTERNAL_RESPONSE_INVALID"
    And no AI proposals are stored for session "SES-001"

  Scenario: BDD-09 - Reject when the AI provider returns an access error response
    Given the sensei selects scheduled session "SES-001" of dojo "DOJO-01"
    And the AI provider returns the JSON response:
      """
      {"error": "Invalid access"}
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the AI proposal is rejected with reason "AI_SERVICE_UNAVAILABLE"
    And no AI proposals are stored for session "SES-001"

  Scenario: BDD-10 - Accept a valid AI proposal with a combined exercise
    Given the sensei selects scheduled session "SES-001" of dojo "DOJO-01"
    And the AI provider returns the JSON response:
      """
      {
        "proposalId": "PROP-IA-010",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 15,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 15,
            "intensity": "LOW"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the AI proposal is accepted
    And AI proposal "PROP-IA-010" can be retrieved with 30 minutes and 1 exercise for dojo "DOJO-01" and session "SES-001"

  Scenario: BDD-11 - Reject a combined AI proposal when technical weapon is unavailable
    Given the sensei selects scheduled session "SES-001" of dojo "DOJO-01"
    And the AI provider returns the JSON response:
      """
      {
        "proposalId": "PROP-IA-011",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "Nunchaku basics",
            "durationMinutes": 15,
            "requiredWeapons": ["NUNCHAKU"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 15,
            "intensity": "LOW"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the AI proposal is rejected with reason "REQUIRED_WEAPON_UNAVAILABLE"
    And AI proposal "PROP-IA-011" is not stored

  Scenario: BDD-12 - Reject a combined AI proposal when physical intensity is not allowed
    Given the sensei selects scheduled session "SES-001" of dojo "DOJO-01"
    And the AI provider returns the JSON response:
      """
      {
        "proposalId": "PROP-IA-012",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "High-intensity mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 15,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Explosive sprints",
            "durationMinutes": 15,
            "intensity": "HIGH"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the AI proposal is rejected with reason "INTENSITY_NOT_ALLOWED"
    And AI proposal "PROP-IA-012" is not stored

  Scenario: BDD-13d - Reject a combined AI proposal when technical and physical durations are unbalanced
    Given the sensei selects scheduled session "SES-001" of dojo "DOJO-01"
    And the AI provider returns the JSON response:
      """
      {
        "proposalId": "PROP-IA-013",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "Unbalanced mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "Extended BO kata",
            "durationMinutes": 24,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Brief mobility",
            "durationMinutes": 6,
            "intensity": "LOW"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the AI proposal is rejected with reason "UNBALANCED_COMBINED_EXERCISE"
    And AI proposal "PROP-IA-013" is not stored
