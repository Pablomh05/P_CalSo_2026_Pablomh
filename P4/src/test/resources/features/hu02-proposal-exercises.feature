Feature: Register a detailed training proposal with technical and physical exercises

  Scenario: BDD-05a - Register a valid proposal with technical and physical exercises
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    When the sensei registers detailed proposal "PROP-MIX-005A" of 45 minutes for session "SES-001" with exercises:
      | type      | duration | weapons | intensity |
      | TECHNICAL | 25       | BO      |           |
      | PHYSICAL  | 20       |         | LOW       |
    Then the proposal is accepted
    And detailed proposal "PROP-MIX-005A" can be retrieved with 45 minutes and 2 exercises for dojo "DOJO-01" and session "SES-001"

  Scenario: BDD-05c - Reject a detailed proposal with an empty exercise list
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    When the sensei registers detailed proposal "PROP-MIX-005C" of 45 minutes for session "SES-001" with no exercises
    Then the proposal is rejected with reason "EXERCISES_REQUIRED"
    And proposal "PROP-MIX-005C" is not stored

  Scenario: BDD-05d - Reject a detailed proposal when an exercise has zero duration
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    When the sensei registers detailed proposal "PROP-MIX-005D" of 45 minutes for session "SES-001" with exercises:
      | type      | duration | weapons | intensity |
      | TECHNICAL | 0        | BO      |           |
      | PHYSICAL  | 45       |         | LOW       |
    Then the proposal is rejected with reason "INVALID_EXERCISE_DURATION"
    And proposal "PROP-MIX-005D" is not stored

  Scenario: BDD-05b - Reject a detailed proposal when exercise durations do not match declared duration
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    When the sensei registers detailed proposal "PROP-MIX-005B" of 50 minutes for session "SES-001" with exercises:
      | type      | duration | weapons | intensity |
      | TECHNICAL | 25       | BO      |           |
      | PHYSICAL  | 20       |         | LOW       |
    Then the proposal is rejected with reason "EXERCISE_DURATION_MISMATCH"
    And proposal "PROP-MIX-005B" is not stored

  Scenario: BDD-05 - Reject a detailed proposal when physical intensity is not allowed for the session level
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    When the sensei registers detailed proposal "PROP-FIS-005" of 45 minutes for session "SES-001" with exercises:
      | type     | duration | weapons | intensity |
      | PHYSICAL | 45       |         | HIGH      |
    Then the proposal is rejected with reason "INTENSITY_NOT_ALLOWED"
    And proposal "PROP-FIS-005" is not stored

  Scenario: BDD-04 - Reject a detailed proposal when a required weapon is unavailable in the dojo
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    When the sensei registers detailed proposal "PROP-TEC-004" of 45 minutes for session "SES-001" with exercises:
      | type      | duration | weapons  | intensity |
      | TECHNICAL | 45       | NUNCHAKU |           |
    Then the proposal is rejected with reason "REQUIRED_WEAPON_UNAVAILABLE"
    And proposal "PROP-TEC-004" is not stored
