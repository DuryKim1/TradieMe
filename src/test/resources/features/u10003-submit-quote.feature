Feature: U10003
   Scenario: AC1
    Given I am on the Available Jobs page
    When I go to the details page of a posted job
    Then I can see the Submit Quote button

   Scenario: AC3
     Given I am on the Submit Quote form
     When I input valid values and I press Submit
     Then the system saves the quote
     And I am returned to the posted job details page

  Scenario: AC4
    Given I am on the Submit Quote form
    When I enter empty or invalid values for price and I press Submit
    Then I am shown the price error message

  Scenario: AC5
    Given I am on the Submit Quote form
    When I enter empty or invalid values for estimated execution time and I press Submit
    Then I am shown the estimated execution time error message

  Scenario: AC6
    Given I am on the Submit Quote form
    When I enter empty or invalid values for email and I press Submit
    Then I am shown the email error message

  Scenario: AC7
    Given I am on the Submit Quote form
    When I enter empty or invalid values for phone number and I press Submit
    Then I am shown the phone number error message

  Scenario: AC8
    Given I am on the Submit Quote form
    When I input valid values and I press Submit
    Then The system sends an email to the job owner

  Scenario: AC9
    Given I am on the Submit Quote form
    And I have already submitted a quote
    When I input valid values and I press Submit
    Then I am shown the already quoted error message