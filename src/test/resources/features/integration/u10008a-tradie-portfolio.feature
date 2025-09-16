@TradiePortfolio

Feature: U10008a - As a tradie, I want renovators to go to my profile page
  Scenario: AC1
    Given I have sent a quote to a renovators posted job
    When the renovator clicks on the link to my profile
    Then the renovator can see my profile

  Scenario: AC2
    Given I have sent a quote to a renovators posted job
    When the renovator accepts my quote
    And the renovator sets the job to completed
    Then the completed job is added to my completed jobs tab