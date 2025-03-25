Feature: U8 – Reset password
  Scenario: AC1 - I can see the lost password form when clicking on a link
    Given I am on the login page
    When I click the "Forgot your password?" link
    Then I see a form asking me for my email address

  Scenario: AC2 - Email cannot be empty or contain invalid characters
      Given I am on the lost password form
      And I enter an empty or malformed email address
      When I click the "Submit" button
      Then An error message tells me “Email address must be in the form ‘jane@doe.nz’”.

  Scenario: AC3 - Valid inputs for emails should show a confirmation message
    Given I am on the lost password form
    And I enter a valid email that is not known to the system
    When I click the "Submit" button
    Then A confirmation message tells me “An email was sent to the address if it was recognised”

  Scenario: AC4 - Email is sent to the email address when it recognises it in the system
    Given I am on the lost password form
    And I enter an email that is known to the system
    When I click the "Submit" button
    Then A confirmation message tells me "An email was sent to the address if it was recognised"
    And An email is sent to the email address with a link containing a unique reset token to update the password of the profile associated with that email

    Scenario: AC5 - When different passwords are entered, error message appears and password is not updated
      Given I am on the reset password form
      And I enter two different passwords in “new password” and “retype password” fields
      When I hit the save button
      Then an error message tells me “The passwords do not match”
      And the password is not updated