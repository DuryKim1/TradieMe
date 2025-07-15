Feature: U2
  Scenario: AC1
    Given I connect to the system's main URL
    When I see the home page
    Then it includes a button labelled "Sign In"