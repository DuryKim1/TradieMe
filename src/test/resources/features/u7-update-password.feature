@U7
  Feature: Updating the user password

    @AC1
    Scenario: AC1 - Have text fields: "old password", "new password", "retype new password"
      Given I am on the profile page
      When I press the update password button
      Then I am greeted by a form with "old password", "new password", "retype new password" text fields.

    @AC2
    Scenario: AC2 - Entering wrong old password then give an error message
      Given I am on the update password form
      When I give an incorrect old password
      Then I will get an error message saying “Your old password is incorrect”
      And The password does not change

    @AC3
    Scenario: AC3 - Entering different new and retype passwords gives an error.
      Given I am on the update password form
      When I give different new password and retype new password values
      Then I will get an error message saying "The new passwords do not match"
      And The password does not change

    @AC4
    Scenario: AC4 - Entering a weak password gives an error message
      Given I am on the update password form
      When I enter a weak password
      Then I will get an error message saying "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character."
      And The password does not change

    @AC5
    Scenario: AC5 - Entering compliant password details
      Given I am on the update password form
      When I enter fully compliant password details
      Then I will get an email sent to verify my password has been updated
      And The password is updated

    @AC6
    Scenario: AC6 - Canceling a password update
      Given I am on the update password form
      When I press the cancel button
      Then I am sent to the user profile page