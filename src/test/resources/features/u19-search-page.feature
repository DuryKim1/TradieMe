Feature: U19 - As Inaya, I want to be able to make my renovation record public so that I can share my progress with other.
  Scenario: U1 - On the renovation record details page, I can set a renovation record to public
    Given I have created a renovation record with public status set to "false"
    When I toggle a switch labeled Public and Private to highlight "Public"
    Then the public status of the renovation record will be set to "true"

  Scenario: U2 - On the renovation record details page, I can set a renovation record to private
    Given I have created a renovation record with public status set to "true"
    When I toggle a switch labeled Public and Private to highlight "Private"
    Then the public status of the renovation record will be set to "false"

  Scenario: U3 - I am anywhere on the system and I press the 'Browse Renovations' button
    Given I am logged in
    When I press the Browse Renovations button
    Then I see a list of public renovation records sorted by more recently created ones in descending order.