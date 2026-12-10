@SMAR-62

Feature: SMAR-62 Skip the pantry update after a meal
  As a SmartPantry user
  I want to finish a meal without deducting the ingredients from my pantry
  So that my stock stays untouched when the meal did not consume pantry items

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url
    And the pantry has 100 units of "carrot"
    And the recipe catalogue has a Carrot Soup recipe
    When I tap the Search recipes button
    And I open the first recipe from the search results
    And I tap the Start cooking button
    And I advance to the last step of the cooking guide
    And I tap the Finish meal button in the cooking guide
    Then the consumed quantities dialog is shown

  Scenario: Skip the pantry update and keep the stock untouched
    When I skip the pantry update
    Then I see the meal complete screen
    And the meal completion screen says the pantry was not updated
    And the meal completion screen does not list removed pantry items
    When I go to the dashboard
    Then the pantry shows "carrot" with "100 Unit(s)"
    And I close the browser

  Scenario: Cancel still returns to the cooking guide and keeps the stock untouched
    When I cancel the consumed quantities
    Then I am still on the cooking step
    When I go to the dashboard
    Then the pantry shows "carrot" with "100 Unit(s)"
    And I close the browser

  Scenario: Confirming the meal still deducts the consumed quantities
    When I set the consumed quantity of "carrot" to "2"
    And I confirm the consumed quantities
    Then I see the meal complete screen
    And the pantry update is confirmed on the completion screen
    When I go to the dashboard
    Then the pantry shows "carrot" with "98 Unit(s)"
    And I close the browser
