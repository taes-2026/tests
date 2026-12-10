@SMAR-35

Feature: SMAR-35 Create new food category
  As a SmartPantry user
  I want to create new food categories
  So that I can classify the food I have at home with labels that match my household

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url

  Scenario: The categories page starts with the default categories
    When I tap the Add category button
    Then the category entry page is shown
    And the categories table lists 9 categories
    And the categories table shows "Fruits"
    And the categories table shows "Dairy"
    And the categories table shows "Other"
    And I close the browser

  Scenario: Create a new food category
    When I tap the Add category button
    And I name the category "Snacks"
    And I save the category
    Then the categories table lists 10 categories
    And the categories table shows "Snacks"
    And the category name field is empty
    And I close the browser

  Scenario: The new category is available when registering a product
    When I tap the Add category button
    And I name the category "Snacks"
    And I save the category
    And I go to the dashboard
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    Then the category "Snacks" is available in the product category list
    And I close the browser

  Scenario: A category that already exists is not added twice
    When I tap the Add category button
    And I name the category "Fruits"
    And I save the category
    Then the categories table lists 9 categories
    And the categories table shows "Fruits"
    And the category name field is empty
    And I close the browser

  Scenario: Duplicate names are compared case-insensitively
    When I tap the Add category button
    And I name the category "Snacks"
    And I save the category
    Then the categories table lists 10 categories
    When I name the category "snacks"
    And I save the category
    Then the categories table lists 10 categories
    And the categories table shows "Snacks"
    And the categories table does not show "snacks"
    And I close the browser

  Scenario: Leading and trailing spaces are removed from the category name
    When I tap the Add category button
    And I name the category "  Frozen meals  "
    And I save the category
    Then the categories table shows "Frozen meals"
    And the categories table lists 10 categories
    And I close the browser

  Scenario: The category name cannot be empty
    When I tap the Add category button
    And I save the category
    Then the category entry page is shown
    And the categories table lists 9 categories
    And I close the browser

  Scenario: A category name with only spaces is not accepted
    When I tap the Add category button
    And I name the category "   "
    And I save the category
    Then the category entry page is shown
    And the categories table lists 9 categories
    And I close the browser

  Scenario: Leaving the page without saving does not create the category
    When I tap the Add category button
    And I name the category "Snacks"
    And I tap the Back to dashboard link
    Then the pantry dashboard is shown
    When I tap the Add category button
    Then the categories table lists 9 categories
    And the categories table does not show "Snacks"
    And I close the browser

  Scenario: The new category is kept after leaving and reopening the page
    When I tap the Add category button
    And I name the category "Snacks"
    And I save the category
    And I go to the dashboard
    And I tap the Add category button
    Then the categories table shows "Snacks"
    And the categories table lists 10 categories
    And I close the browser

  Scenario: The new category is kept after reloading the dashboard
    When I tap the Add category button
    And I name the category "Snacks"
    And I save the category
    And I go to the dashboard
    And I reload the page
    And I tap the Add category button
    Then the categories table shows "Snacks"
    And the categories table lists 10 categories
    And I close the browser
