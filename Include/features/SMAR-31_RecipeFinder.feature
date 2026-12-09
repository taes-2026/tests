@SMAR-31

Feature: SMAR-31 Find recipes with items in my pantry
  As a user
  I want to find recipes with what I have in the kitchen
  So I can know what to cook

  Scenario: Find recipes with items in pantry
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Milk"
    And I save the item
    When I tap the Procurar receitas button
    And I tap selecionar items button
    And I select "Milk" in the menu
    And I tap usar ingredientes button
    Then I should see at least one recipe card
    And I close the browser

  Scenario: The chosen ingredient is shown above the recipes
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Milk"
    And I save the item
    When I tap the Procurar receitas button
    And I tap selecionar items button
    And I select "Milk" in the menu
    And I tap usar ingredientes button
    Then I see "Milk" as a chosen ingredient
    And I close the browser

  Scenario: Clearing the chosen ingredients
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Milk"
    And I save the item
    When I tap the Procurar receitas button
    And I tap selecionar items button
    And I select "Milk" in the menu
    And I tap usar ingredientes button
    And I clear the chosen ingredients
    Then I do not see "Milk" as a chosen ingredient
    And I close the browser

  Scenario: Ingredients must be chosen before searching
    Given I start the application in the "http://localhost:5173/" url
    And I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Milk"
    And I save the item
    When I tap the Procurar receitas button
    And I tap selecionar items button
    Then the use ingredients button is disabled
    And I close the browser

  Scenario: An empty pantry has no ingredients to choose
    Given I start the application in the "http://localhost:5173/" url
    When I tap the Procurar receitas button
    And I tap selecionar items button
    Then I see that my pantry is empty
    And I close the browser

  Scenario: Find recipes by name
    Given I start the application in the "http://localhost:5173/" url
    When I tap the Procurar receitas button
    And I search for "pasta" recipes
    Then I should see at least one recipe card
    And I close the browser
