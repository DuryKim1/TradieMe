Feature: U10003
   Scenario: AC1
    Given I am on the Available Jobs page
    When I go to the details page of a posted job
    Then I can see the Submit Quote button

   Scenario: AC2
     Given I am on a posted job details page
     When I click on the Submit Quote button
     Then I can see the Submit Quote form that has fields for price, estimated execution time, email, phone number, and description