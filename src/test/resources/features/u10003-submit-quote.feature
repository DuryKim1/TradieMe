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