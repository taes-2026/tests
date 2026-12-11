# Requires the SmartPantry dev server at http://localhost:5173.
@SMAR-40

Feature: SMAR-40 Manual entry when the camera is unavailable
  As a SmartPantry user
  I want to enter a product manually when I cannot scan its barcode
  So that I can still add items to my pantry

  Scenario: Fall back to manual entry when the camera cannot be used
    Given I am on the product entry screen
    And the camera is not available
    When I try to scan a barcode
    Then I am told that I can enter the product manually
    When I select the manual entry option
    And I enter the product details manually
    And I save the manually entered product
    Then the pantry lists "Manual entry test" in the "Pantry" category with "2 kg"
    And I close the browser
