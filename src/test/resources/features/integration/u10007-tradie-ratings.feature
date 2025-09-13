@TradieRatings

Feature: U10007 - As Sarah, I want to be able to leave a rating so that I can give feedback on how helpful a tradie was at completing my renovation job
  Scenario: AC3.1
    Given I submit a rating of 5 to a tradie that has no ratings
    When I go to the tradie's profile page
    Then The average rating on their profile page is 5