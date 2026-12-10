@SMAR-7

Feature: SMAR-7 Switch between profiles
  As a SmartPantry user
  I want to switch the active profile from the dashboard
  So that the app uses the right diet and restrictions for each person

  Background:
    Given I start the application with no profiles in the "http://localhost:5173/" url

  Scenario: Switch the active profile and keep it after a reload
    When I create the profile "Ana" with the "omnivore" diet
    And I open the new profile form
    And I create the profile "Rui" with the "vegetarian" diet
    Then the dashboard shows the "Rui" profile with the "Vegetarian" diet
    And the profile selector offers exactly 2 profiles
    And the profile selector lists "Ana"
    And the profile selector lists "Rui"
    When I select the "Ana" profile
    Then the dashboard shows the "Ana" profile with the "Omnivore" diet
    And the "Ana" profile is selected
    When I reload the dashboard
    Then the dashboard shows the "Ana" profile with the "Omnivore" diet
    And the "Ana" profile is selected
    And I close the browser

  Scenario: The switched profile is the active profile in the settings
    When I create the profile "Ana" with the "omnivore" diet
    And I open the new profile form
    And I create the profile "Rui" with the "vegetarian" diet
    And I select the "Ana" profile
    And I open the settings page
    Then the settings list marks "Ana" as the active profile
    And the settings list shows the profile "Ana" with the "Omnivore" diet
    And the settings list shows the profile "Rui" with the "Vegetarian" diet
    When I go back to the dashboard from the settings
    Then the dashboard shows the "Ana" profile with the "Omnivore" diet
    And I close the browser

  Scenario: A new profile created from the settings becomes active
    When I create the profile "Ana" with the "omnivore" diet
    And I open the new profile form
    Then the new profile form is empty
    When I create the profile "Rui" with the "vegan" diet
    Then the dashboard shows the "Rui" profile with the "Vegan" diet
    And the profile selector offers exactly 2 profiles
    And the "Rui" profile is selected
    And I close the browser

  Scenario: Editing the active profile keeps it active
    When I create the profile "Ana" with the "omnivore" diet
    And I open the edit profile form
    Then the edit profile form is filled with "Ana" and the "omnivore" diet
    When I change the profile name to "Ana Silva" and save
    Then I am back on the settings page
    And the settings list marks "Ana Silva" as the active profile
    When I go back to the dashboard from the settings
    Then the dashboard shows the "Ana Silva" profile with the "Omnivore" diet
    And the profile selector offers exactly 1 profile
    And the profile selector lists "Ana Silva"
    And I close the browser

  Scenario: Editing another profile does not change the active profile
    When I create the profile "Ana" with the "omnivore" diet
    And I open the new profile form
    And I create the profile "Rui" with the "vegetarian" diet
    When I open the settings page
    And I open the edit profile form for "Ana"
    Then the edit profile form is filled with "Ana" and the "omnivore" diet
    When I change the profile name to "Ana Silva" and save
    Then I am back on the settings page
    And the settings list marks "Rui" as the active profile
    And the settings list shows the profile "Ana Silva" with the "Omnivore" diet
    When I go back to the dashboard from the settings
    Then the dashboard shows the "Rui" profile with the "Vegetarian" diet
    And I close the browser

  Scenario: The recipe suggestions follow the active profile
    When I create the profile "Ana" with the "omnivore" diet
    And I open the new profile form
    And I create the profile "Rui" with the "vegetarian" diet
    When I select the "Ana" profile
    And I open the recipe suggestions
    Then the recipe suggestions are tailored to the "Ana" profile with the "Omnivore" diet
    When I go to the dashboard
    And I select the "Rui" profile
    And I open the recipe suggestions
    Then the recipe suggestions are tailored to the "Rui" profile with the "Vegetarian" diet
    And I close the browser
