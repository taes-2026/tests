@SMAR-44

Feature: SMAR-44 Prioritize expiring items in recipes
  As a user
  I want to be able to prioritize expiring ingredients
  So that I can use them first

  Scenario: Recipes suggested use the items closest to expiring
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Carrot" expiring in 1 days
    And I save the item
    When I tap the Procurar receitas button
    Then I should see at least one recipe card with "carrot" ingredient
    And I close the browser

  Scenario: The first recipe is marked as using an expiring item
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Carrot" expiring in 1 days
    And I save the item
    When I tap the Procurar receitas button
    Then the first recipe card is marked as using expiring ingredients
    And the first recipe card suggests using up "carrot"
    And I close the browser

  Scenario: Recipes are sorted by expiring products first by default
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Carrot" expiring in 1 days
    And I save the item
    When I tap the Procurar receitas button
    Then the recipes are sorted by expiring products first
    And I close the browser

  Scenario: Only the items about to expire are suggested to use up
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Carrot" expiring in 1 days
    And I save the item
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Potato" expiring in 10 days
    And I save the item
    When I tap the Procurar receitas button
    Then the first recipe card suggests using up "carrot"
    And the first recipe card does not suggest using up "potato"
    And I close the browser

  Scenario: Items far from expiring are not marked as expiring
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Carrot" expiring in 10 days
    And I save the item
    When I tap the Procurar receitas button
    Then no recipe card is marked as using expiring ingredients
    And I close the browser
