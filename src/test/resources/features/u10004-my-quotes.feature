Feature: U10004 - As a tradie, I want to see all of the quotes that I have submitted to jobs posted by renovators so that I can keep track of which ones have been approved by renovators
  Scenario: AC1 - I can see a list of quotes I have sent
    Given I am on the My Quotes Page
    When I have created a quote for a job
    Then I can see a list that contains my sent quote

  Scenario: AC5 - I can see a list of quotes I have received
    Given I am on the My Quotes Page
    When Another user creates a quote for a job I own
    Then I can see a list that contains that received quote

  Scenario: AC7 - I am able to reject quotes
    Given I am on the My Quotes Page
    When Another user creates a quote for a job I own
    Then I can reject their quote

  Scenario: AC11 - The quote sender is sent an email the quote was rejected
    Given I am on the My Quotes Page
    When Another user creates a quote for a job I own
    And I reject their quote
    Then They are sent an email