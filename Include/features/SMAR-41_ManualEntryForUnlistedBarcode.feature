# The fixture barcode is 2000000012346, a valid EAN-13 that the public
# catalogue does not list. The test stubs the catalogue lookup so it does not
# depend on the external Open Food Facts service.
@SMAR-41

Feature: SMAR-41 Manual entry for an unlisted barcode
  As a SmartPantry user
  I want to enter the details of a product whose barcode is not in the public catalogue
  So that I can add it to my pantry without losing the scanned barcode

  The image assets/unlisted-barcode.png is an EAN-13 barcode for
  2000000012346, a valid GTIN that Open Food Facts does not list.

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url
    And the public catalogue does not list the barcode "2000000012346"
    And I open the product entry screen

  Scenario: Add an unlisted product through the manual form
    When I upload the unlisted product barcode image "assets/unlisted-barcode.png"
    Then the manual entry form opens for the unlisted barcode "2000000012346"
    And the manual form explains that the barcode is not listed
    When I enter the details of the unlisted product
    And I save the unlisted product
    Then the unlisted product "Unlisted oats test" appears in my pantry
    And the pantry lists "Unlisted oats test" in the "Pantry" category with "2 kg"
    And the saved product keeps the barcode "2000000012346"
    When I reload the page
    Then the unlisted product "Unlisted oats test" appears in my pantry
    And the saved product keeps the barcode "2000000012346"
    And I close the browser

  Scenario: The product name is required
    When I upload the unlisted product barcode image "assets/unlisted-barcode.png"
    Then the manual entry form opens for the unlisted barcode "2000000012346"
    When I save the unlisted product without a name
    Then the manual entry form is still shown
    And the pantry does not contain "Unlisted oats test"
    And I close the browser

  Scenario: Leaving the manual form without saving does not add the product
    When I upload the unlisted product barcode image "assets/unlisted-barcode.png"
    Then the manual entry form opens for the unlisted barcode "2000000012346"
    When I leave the manual entry form
    Then the pantry does not contain "Unlisted oats test"
    And I close the browser
