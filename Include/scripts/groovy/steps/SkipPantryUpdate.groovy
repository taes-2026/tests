package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import java.time.LocalDate

/**
 * SMAR-62 - finishing a meal without updating the pantry.
 *
 * The consumed quantities dialog gains a "Skip pantry update" action. Skipping
 * closes the dialog, keeps the cooking guide completed and shows the meal
 * summary, but the pantry is left untouched (no deduction and no warning about
 * ingredients that could not be deducted). Cancel keeps its previous behaviour
 * of returning to the cooking guide.
 *
 * The step wording and selectors of this class are self-contained so the
 * feature keeps working with the English interface introduced in SMAR-102.
 */
class SkipPantryUpdateSteps {

    @Given('I start the application with an empty pantry in the {string} url')
    def startWithEmptyPantry(String url) {
        WebUI.openBrowser('')
        WebUI.navigateToUrl(url)
        WebUI.executeJavaScript('window.localStorage.clear();', null)
        WebUI.refresh()

        TestObject profileName = byXpath("//label[contains(., 'Profile name')]//input")
        WebUI.waitForElementVisible(profileName, 15)
        WebUI.setText(profileName, 'Teste')
        WebUI.click(byXpath("//button[@type = 'submit' and normalize-space() = 'Get started']"))
        WebUI.waitForElementVisible(byXpath("//h1[normalize-space() = 'Dashboard']"), 15)
    }

    @Given('the pantry contains the product {string} with quantity {string} and unit {string}')
    def addProduct(String name, String quantity, String unit) {
        WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Add product'), 10)
        WebUI.click(findTestObject('Page_SmartPantry/button_Add product'))

        WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Enter manually'), 10)
        WebUI.click(findTestObject('Page_SmartPantry/button_Enter manually'))

        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/input_Nome do produto'), 10)
        WebUI.setText(findTestObject('Page_SmartPantry/input_Nome do produto'), name)

        WebUI.selectOptionByLabel(
            findTestObject('Page_SmartPantry/select_Product category'), 'Vegetables', false)
        WebUI.setText(findTestObject('Page_SmartPantry/input_Quantidade'), quantity)
        WebUI.selectOptionByLabel(findTestObject('Page_SmartPantry/select_Product unit'), unit, false)
        WebUI.setText(
            findTestObject('Page_SmartPantry/input_Data de validade'),
            LocalDate.now().plusDays(5).toString()
        )

        WebUI.click(findTestObject('Page_SmartPantry/button_Save product'))
        WebUI.waitForElementVisible(
            byXpath("//table//tr[td[1][normalize-space() = '${name}']]"), 10)
    }

    @When('I tap the Search recipes button')
    def tapSearchRecipes() {
        TestObject search = byXpath("//button[normalize-space() = 'Search recipes']")

        WebUI.waitForElementClickable(search, 10)
        WebUI.click(search)
        WebUI.waitForElementClickable(byXpath("(//article[contains(@class, 'recipe-card')])[1]"), 30)
    }

    @When('I open the first recipe from the search results')
    def openFirstRecipe() {
        WebUI.click(byXpath("(//article[contains(@class, 'recipe-card')])[1]"))
        WebUI.waitForElementVisible(byXpath("//button[contains(@class, 'cook-mode-btn')]"), 20)
    }

    @When('I tap the Start cooking button')
    def tapStartCooking() {
        WebUI.click(byXpath("//button[contains(@class, 'cook-mode-btn')]"))
        WebUI.waitForElementVisible(byXpath("//div[contains(@class, 'cook-overlay')]"), 15)
    }

    @When('I advance to the last step of the cooking guide')
    def advanceToLastStep() {
        TestObject progress = byXpath(
            "//div[@role = 'progressbar' and contains(@class, 'progress-track')]")

        WebUI.waitForElementPresent(progress, 15)

        int totalSteps = Integer.parseInt(WebUI.getAttribute(progress, 'aria-valuemax'))
        int currentStep = Integer.parseInt(WebUI.getAttribute(progress, 'aria-valuenow'))
        int guard = 0

        while (currentStep < totalSteps && guard < 100) {
            WebUI.click(primaryFooterButton())
            WebUI.waitForElementAttributeValue(
                progress, 'aria-valuenow', String.valueOf(currentStep + 1), 10)
            currentStep++
            guard++
        }

        if (currentStep != totalSteps) {
            KeywordUtil.markFailedAndStop(
                "Could not reach the last step: progress is ${currentStep} of ${totalSteps}")
        }

        if (!WebUI.getText(primaryFooterButton()).contains('Finish meal')) {
            KeywordUtil.markFailedAndStop(
                'The last step of the cooking guide does not show the Finish meal button')
        }
    }

    @When('I tap the Finish meal button in the cooking guide')
    def tapFinishMeal() {
        WebUI.click(primaryFooterButton())
    }

    @Then('the consumed quantities dialog is shown')
    def consumedQuantitiesDialogIsShown() {
        WebUI.waitForElementVisible(
            findTestObject('Page_SmartPantry/div_Consumed quantities dialog'), 15)

        String title = WebUI.getText(
            findTestObject('Page_SmartPantry/h2_Consumed quantities title')).trim()

        if (title != 'Consumed quantities') {
            KeywordUtil.markFailedAndStop(
                "The consumed quantities dialog shows the title '${title}'")
        }
    }

    @When('I skip the pantry update')
    def skipPantryUpdate() {
        TestObject skip = findTestObject('Page_SmartPantry/button_Skip pantry update')

        WebUI.waitForElementClickable(skip, 10)
        WebUI.click(skip)
        WebUI.waitForElementNotPresent(
            findTestObject('Page_SmartPantry/div_Consumed quantities dialog'), 10)
    }

    @Then('I see the meal complete screen')
    def seeMealCompleteScreen() {
        WebUI.waitForElementVisible(
            byXpath("//div[contains(@class, 'complete')]//h2[normalize-space() = 'Meal complete!']"),
            15
        )
        WebUI.waitForElementVisible(
            byXpath("//section[contains(@class, 'meal-summary')]"), 10)
    }

    @Then('the meal completion screen says the pantry was not updated')
    def completionSaysPantryWasNotUpdated() {
        TestObject note = findTestObject('Page_SmartPantry/p_Pantry not updated')

        WebUI.waitForElementVisible(note, 10)

        String text = WebUI.getText(note).trim()

        if (text != 'Pantry was not updated.') {
            KeywordUtil.markFailedAndStop(
                "The completion screen shows '${text}' instead of the pantry skipped notice")
        }
    }

    @Then('the meal completion screen does not list removed pantry items')
    def completionDoesNotListRemovedItems() {
        WebUI.verifyElementNotPresent(byXpath("//p[contains(@class, 'pantry-removed')]"), 2)
        WebUI.verifyElementNotPresent(byXpath("//div[contains(@class, 'pantry-warning')]"), 2)
    }

    @Then('the pantry update is confirmed on the completion screen')
    def pantryUpdateConfirmedOnCompletionScreen() {
        TestObject removed = findTestObject('Page_SmartPantry/p_Pantry removed summary')

        WebUI.waitForElementVisible(removed, 10)

        if (!WebUI.getText(removed).contains('Removed from the pantry')) {
            KeywordUtil.markFailedAndStop(
                'The completion screen does not list the ingredients removed from the pantry')
        }

        WebUI.verifyElementNotPresent(byXpath("//p[contains(@class, 'pantry-skipped')]"), 2)
    }

    @Then('I am still on the cooking step')
    def stillOnCookingStep() {
        WebUI.verifyElementNotPresent(
            findTestObject('Page_SmartPantry/div_Consumed quantities dialog'), 2)
        WebUI.verifyElementVisible(byXpath("//div[contains(@class, 'cook-overlay')]"))
        WebUI.verifyElementVisible(byXpath("//footer[contains(@class, 'cook-footer')]"))
    }

    private static TestObject primaryFooterButton() {
        return byXpath(
            "//footer[contains(@class, 'cook-footer')]" +
            "//button[contains(@class, 'nav') and contains(@class, 'primary')]"
        )
    }

    private static TestObject byXpath(String expression) {
        TestObject object = new TestObject()

        object.addProperty('xpath', ConditionType.EQUALS, expression)

        return object
    }
}
