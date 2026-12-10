package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Then
import io.cucumber.java.en.When

/**
 * SMAR-35 - creating new food categories.
 *
 * The category entry screen keeps the default categories in a table and adds
 * every new category to that table. The steps below cover the happy path, the
 * integration with the product form, duplicate and blank names, trimming and
 * persistence, because those are the rules enforced by services/categories.ts.
 */
class CategorySteps {

    @When("I tap the Add category button")
    def tapAddCategoryButton() {
        def addButton = findTestObject('Page_SmartPantry/button_Add category')

        WebUI.waitForElementClickable(addButton, 10)
        WebUI.click(addButton)
    }

    @Then("the category entry page is shown")
    def seeCategoryEntryPage() {
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h2_Enter category'), 10)
    }

    @When("I name the category {string}")
    def nameCategory(String name) {
        def nameInput = findTestObject('Page_SmartPantry/input_Category name')

        WebUI.waitForElementVisible(nameInput, 10)
        WebUI.clearText(nameInput)
        WebUI.setText(nameInput, name)
    }

    @When("I save the category")
    def saveCategory() {
        def saveButton = findTestObject('Page_SmartPantry/button_Save category')

        WebUI.waitForElementClickable(saveButton, 10)
        WebUI.click(saveButton)
    }

    @Then("the categories table shows {string}")
    def categoriesTableShows(String category) {
        def categoryCell = findTestObject(
            'Page_SmartPantry/td_Category name',
            [('category'): category]
        )

        WebUI.waitForElementVisible(categoryCell, 10)
    }

    @Then("the categories table does not show {string}")
    def categoriesTableDoesNotShow(String category) {
        def categoryCell = findTestObject(
            'Page_SmartPantry/td_Category name',
            [('category'): category]
        )

        WebUI.verifyElementNotPresent(categoryCell, 5)
    }

    @Then("the categories table lists {int} categories")
    def categoriesTableLists(int expectedCategories) {
        def rows = WebUI.findWebElements(
            findTestObject('Page_SmartPantry/table_Category rows'),
            10
        )

        WebUI.verifyEqual(rows.size(), expectedCategories)
    }

    @Then("the category name field is empty")
    def categoryNameFieldIsEmpty() {
        def nameInput = findTestObject('Page_SmartPantry/input_Category name')

        WebUI.verifyEqual(WebUI.getAttribute(nameInput, 'value'), '')
    }

    @Then("the category {string} is available in the product category list")
    def categoryAvailableForProducts(String category) {
        def option = findTestObject(
            'Page_SmartPantry/option_Product category',
            [('category'): category]
        )

        WebUI.verifyElementPresent(option, 10)
    }

    @When("I tap the Back to dashboard link")
    def tapBackToDashboardLink() {
        def backLink = findTestObject('Page_SmartPantry/a_Back to dashboard')

        WebUI.waitForElementClickable(backLink, 10)
        WebUI.click(backLink)
    }

    @Then("the pantry dashboard is shown")
    def pantryDashboardIsShown() {
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h1_Dashboard title'), 10)
    }
}
