@SMAR-68

Feature: SMAR-68 Import app data with merge
  As a SmartPantry user
  I want to import a backup file without losing my current data
  So that I can combine both

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url
    When I tap the adicionar produto button
    And I tap introduzir manualmente button
    And I fill the item details with "Milk"
    And I save the item

  Scenario: Import data keeping the existing data
    When I import the data file "smartpantry-import-merge.json"
    And I choose to merge the data
    Then I should see the existing and imported data
    And I close the browser

  Scenario: Importing the same file twice does not duplicate data
    When I import the data file "smartpantry-import-merge.json"
    And I choose to merge the data
    And I import the data file "smartpantry-import-merge.json"
    And I choose to merge the data
    Then I should see the item "Apple" only once
    And I close the browser

  Scenario: A newer version of an item replaces the current one
    When I import the data file "smartpantry-import-merge.json"
    And I choose to merge the data
    And I import the data file "smartpantry-import-merge-newer.json"
    And I choose to merge the data
    Then I should see the item "Green Apple" only once
    And I should not see the item "Apple"
    And I close the browser

  Scenario: An older version of an item does not replace the current one
    When I import the data file "smartpantry-import-merge-newer.json"
    And I choose to merge the data
    And I import the data file "smartpantry-import-merge.json"
    And I choose to merge the data
    Then I should see the item "Green Apple" only once
    And I should not see the item "Apple"
    And I close the browser

  Scenario: Cancelling the import keeps the current data
    When I import the data file "smartpantry-import-merge.json"
    And I cancel the import
    Then I should not see the item "Apple"
    And I should see the item "Milk" only once
    And I close the browser

  Scenario Outline: Invalid files are rejected and data is kept
    When I import the data file "<file>"
    Then I should see the import error "<error>"
    And I should not see the import mode dialog
    And I should not see the item "Apple"
    And I should see the item "Milk" only once
    And I close the browser

    Examples:
      | file                                 | error                                           |
      | smartpantry-import-invalid.txt       | Seleciona um ficheiro JSON (.json).              |
      | smartpantry-import-broken.json       | O ficheiro não contém JSON válido.               |
      | smartpantry-import-other-app.json    | O ficheiro não é uma exportação do SmartPantry.  |
      | smartpantry-import-wrong-version.json| Versão de exportação não suportada: 2.           |
      | smartpantry-import-invalid-data.json | Os dados do ficheiro são inválidos               |