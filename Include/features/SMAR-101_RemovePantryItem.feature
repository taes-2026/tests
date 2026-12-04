@SMAR-101

Feature: SMAR-101 Remove items from the pantry
  As a SmartPantry user
  I want to remove items that are no longer in my pantry
  So that the pantry reflects what I actually have at home

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url

  Scenario: Remove an item from the pantry
    Given the pantry has a product "balsamic vinegar" in category "Other" with quantity "1" and unit "Unit(s)"
    When I remove the pantry item "balsamic vinegar"
    And I confirm the item removal
    Then the pantry does not show "balsamic vinegar"
    And I see the confirmation that "balsamic vinegar" was removed
    And I close the browser

  Scenario: Cancel the removal of an item
    Given the pantry has a product "balsamic vinegar" in category "Other" with quantity "1" and unit "Unit(s)"
    When I remove the pantry item "balsamic vinegar"
    And I cancel the item removal
    Then the pantry shows "balsamic vinegar" with "1 Unit(s)"
    And I close the browser

  Scenario: Removing an item keeps the rest of the pantry
    Given the pantry has a product "balsamic vinegar" in category "Other" with quantity "1" and unit "Unit(s)"
    And the pantry has a product "olive oil" in category "Other" with quantity "1" and unit "Unit(s)"
    When I remove the pantry item "balsamic vinegar"
    And I confirm the item removal
    Then the pantry does not show "balsamic vinegar"
    And the pantry shows "olive oil" with "1 Unit(s)"
    And I close the browser

  Scenario: The removal is kept after reloading the page
    Given the pantry has a product "balsamic vinegar" in category "Other" with quantity "1" and unit "Unit(s)"
    When I remove the pantry item "balsamic vinegar"
    And I confirm the item removal
    And I reload the page
    Then the pantry does not show "balsamic vinegar"
    And I close the browser
