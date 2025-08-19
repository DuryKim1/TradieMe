@Homepage

Feature: U29 - As Sarah, I want to see a home page with relevant information about aspects of Home Helper I interact with.
  Scenario: Recently viewed jobs show on my homepage widget.
    Given I am viewing a jobs details
    When I go to the homepage
    Then I can see a list of recently viewed jobs containing the job I viewed last