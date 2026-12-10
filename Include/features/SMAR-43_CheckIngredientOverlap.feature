@SMAR-43

Feature: SMAR-43 Check ingredient overlap
  As a SmartPantry user planning meals
  I want the recipe suggestions to show how much of each recipe I already have
  So that I can cook with the ingredients I have and use up expiring food

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url
    And I add the pantry item "Carrot" expiring in 1 days
    And I add the pantry item "Onion" expiring in 10 days
    And I add the pantry item "Garlic" expiring in 10 days
    And I add the pantry item "Salt" expiring in 10 days
    And I add the pantry item "Olive Oil" expiring in 10 days
    And I add the pantry item "Vegetable Broth" expiring in 10 days

  Scenario: Recipe cards show consistent overlap percentages and stock counts
    When I open the recipes suggested by my pantry
    Then the recipe cards show overlap percentages and stock counts
    When I sort the recipes by "Best pantry match (%)"
    Then the recipes are ordered by descending overlap
    When I sort the recipes by "Fewest missing ingredients"
    Then the recipes are ordered by ascending missing ingredients
    And I close the browser

  Scenario: Expiring ingredients are prioritized on the recipe cards
    When I open the recipes suggested by my pantry
    Then the first recipe card uses expiring pantry items
    And I close the browser

  Scenario: The recipe details break the overlap down per ingredient
    When I open the recipes suggested by my pantry
    Then the first recipe card uses expiring pantry items
    When I open the first recipe suggestion
    Then I see the recipe overlap details
    When I close the recipe card
    And I close the browser

