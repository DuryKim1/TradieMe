Feature: U10002
  Scenario Outline: AC1 - Filter jobs by search string
    Given I am on the Available Jobs page
    When I enter "<searchString>" in the search bar and click filter results
    Then I am shown only posted jobs whose name or description include "<searchString>"

    Examples:
      | searchString |
      | job          |
      |              |
      | 😀           |
      | ob           |
      | job1         |
