@SMAR-38

Feature: SMAR-38 Change the name, category and standard size of a pantry item
  As a SmartPantry user
  I want to correct the auto-populated details of an item in my pantry
  So that the pantry reflects the product I actually have

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url

  Scenario: Update the auto-populated details of a pantry item
    Given the pantry has a product "balsamic vinegar" in category "Other" with quantity "1" and unit "Unit(s)"
    When I edit the pantry item "balsamic vinegar"
    And I change the item name to "balsamic vinegar teste"
    And I change the item category to "Drinks"
    And I change the item quantity to "2"
    And I change the item unit to "L"
    And I save the item changes
    Then I see the updated item "balsamic vinegar teste" with category "Drinks" and "2 L"
    And the pantry does not show "balsamic vinegar"
    And I close the browser

  Scenario: Cancel an edit without changing the item
    Given the pantry has a product "balsamic vinegar" in category "Other" with quantity "1" and unit "Unit(s)"
    When I edit the pantry item "balsamic vinegar"
    And I change the item name to "another product"
    And I cancel the item edit
    Then the pantry shows "balsamic vinegar" with "1 Unit(s)"
    And I close the browser
