@SMAR-40
Feature: SMAR-40 Manual entry when the camera is unavailable

  Scenario: Fallback to manual entry when barcode is not found
    Given I am on the product entry screen
    And the camera is blocked or the product is not listed
    When I select the manual entry option
    Then I can manually enter the product details