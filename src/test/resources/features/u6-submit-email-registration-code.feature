@U6
Feature: Submit email registration code

#  @AC1 This dont fit under "Submit email registration code"
#  Scenario: AC1: Blue sky scenario
#    Given I submit a fully valid registration form
#    When I click the “Register” button
#    Then a confirmation email is sent to my email address
#    And a unique signup code is included in the email
#    And the email contains a message “if you didn’t register, ignore this email, and your account will be deleted in 10 minutes.”
#    And I’m presented with a page asking for the signup code.

#  @AC2 This dont fit under "Submit email registration code"
#  Scenario: AC2: timeout of registration code
#    Given a signup code has been created for a new user
#    When 10 minutes have passed after the signup code was sent
#    Then the code and account are deleted

  @AC3
  Scenario: AC3: try to use a invalid code
    Given I received a signup code
    And the code has expired
    When  try to use the signup code
    Then an error message “Signup code invalid” is displayed

#  @AC4 This dont fit under "Submit email registration code"
#  Scenario: AC4: Cannot login without using code
#    Given I received a signup code
#    And I have not confirmed my registration yet
#    And my code has not expired
#    When I want to log in to the system for the first time
#    Then I must use the signup code

  @AC5
  Scenario: AC5: successful registration
    Given I have received a signup code
    And I navigate to the signup code page
    When I enter the signup code linked to my account
    Then the system validates the code successfully
    And I am redirected to the login page
    And I am told "your account has been activated, please log in"

  @AC6
  Scenario: AC6: submit invalid code
    Given I am on the signup code page
    When I enter an invalid/unknown signup code linked to my account
    Then an error message “Signup code invalid” is displayed
    And my registration is not confirmed.