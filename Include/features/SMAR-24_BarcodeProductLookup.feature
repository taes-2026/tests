# Requires the SmartPantry dev server at http://localhost:5173 and access to
# the public Open Food Facts API.
@SMAR-24

Feature: SMAR-24 Product lookup from a barcode image
  As a SmartPantry user
  I want to add a product by scanning or uploading its barcode
  So that its name, category and standard size are filled in for me

  The image assets/fastio.jpg is an EAN-13 barcode for 5604055111008
  ("Fastio água mineral natural"), which is listed in Open Food Facts.

  Background:
    Given I start the application with a clean pantry in the "http://localhost:5173/" url
    And I open the product entry screen
    And I can upload a barcode image or enter the product manually

  Scenario: Add a pantry item from a known barcode image
    When I upload the product barcode image "assets/fastio.jpg"
    Then the product form is prefilled from the public catalog
    And the scanned barcode is kept on the form
    When I save the scanned product with an expiration date 30 days from now
    Then the scanned product appears in my pantry
    And I close the browser

  Scenario: Adjust the prefilled product before saving it
    When I upload the product barcode image "assets/fastio.jpg"
    Then the product form is prefilled from the public catalog
    When I change the product name to "Fastio water (test)" and the quantity to 2
    And I save the scanned product with an expiration date 30 days from now
    Then the scanned product "Fastio water (test)" appears in my pantry with quantity 2
    And I close the browser
