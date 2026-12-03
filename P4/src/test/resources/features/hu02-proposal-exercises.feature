Feature: Register a detailed training proposal with technical and physical exercises

  Scenario: BDD-05a - Register a valid proposal with technical and physical exercises
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    When the sensei registers detailed proposal "PROP-MIX-005A" of 45 minutes for session "SES-001" with exercises:
      | type      | duration | weapons | intensity |
      | TECHNICAL | 25       | BO      |           |
      | PHYSICAL  | 20       |         | LOW       |
    Then the proposal is accepted
    And detailed proposal "PROP-MIX-005A" can be retrieved with 45 minutes and 2 exercises for dojo "DOJO-01" and session "SES-001"
