# Requires the SmartPantry dev server at http://localhost:5173 and access to
# the public Open Food Facts API.
@SMAR-41

Feature: SMAR-41 Manual entry for an unlisted barcode
  As a SmartPantry user
  I want to enter the details of a product whose barcode is not in the public catalogue
  So that I can add it to my pantry without losing the scanned barcode

  The image assets/unlisted-barcode.png is an EAN-13 barcode for
  2000000012346, a valid GTIN that Open Food Facts does not list.

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url
    And I open the product entry screen

  Scenario: Add an unlisted product through the manual form
    When I upload the unlisted product barcode image "assets/unlisted-barcode.png"
    Then the manual entry form opens for the unlisted barcode "2000000012346"
    And the manual form explains that the barcode is not listed
    When I enter the details of the unlisted product
    And I save the unlisted product
    Then the unlisted product "Unlisted oats test" appears in my pantry
    And the saved product keeps the barcode "2000000012346"
    And I close the browser
