@CompletedJobsTab

Feature: U10008a - As a tradie, I want my completed jobs to show on my profile
  Scenario: AC2
    Given I have sent a quote to a renovators posted job
    When the renovator accepts my quote
    And the renovator sets the job to completed
    Then the completed job is added to my profile