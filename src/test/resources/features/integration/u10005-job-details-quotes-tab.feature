@JobDetailsTab

Feature: U10005 - As Sarah, I want to view the quotes for a job I posted so that I can accept a quote which I like
  Scenario: AC1
    Given I am on the details page of a job I've posted
    When I click on the quotes tab
    Then I can see all the quotes which have been offered