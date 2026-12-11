package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class CheckMealSummary {

    private static TestObject testObject(String name) {
        return findTestObject('Page_SmartPantry/' + name)
    }

    @When('I tap the Ver resumo da refeição button')
    def tapMealSummaryButton() {
        WebUI.waitForElementClickable(testObject('button_Ver resumo da refeicao'), 20)
        WebUI.click(testObject('button_Ver resumo da refeicao'))
        WebUI.waitForElementVisible(testObject('div_Resumo da refeicao modal'), 10)
    }

    @Then('I see the meal summary for {string}')
    def seeMealSummaryFor(String title) {
        WebUI.waitForElementVisible(testObject('section_Resumo da refeicao'), 10)
        WebUI.verifyElementVisible(testObject('section_Resumo da refeicao'))

        WebUI.waitForElementVisible(recipeName(title), 10)
        WebUI.verifyElementVisible(recipeName(title))
        WebUI.verifyElementPresent(testObject('li_Ingrediente do resumo'), 10)
        WebUI.verifyElementPresent(testObject('table_Informacao nutricional'), 10)
    }

    @And('the meal summary lists the servings, ingredients and nutrition')
    def mealSummaryListsServingsIngredientsAndNutrition() {
        WebUI.waitForElementVisible(servingsValue(), 10)

        String servings = (WebUI.getText(servingsValue()) ?: '').trim()

        if (!(servings ==~ /\d+/) || Integer.parseInt(servings) <= 0) {
            KeywordUtil.markFailedAndStop("Expected a positive servings count, got '${servings}'")
        }

        WebUI.verifyElementPresent(testObject('li_Ingrediente do resumo'), 10)
        WebUI.verifyElementPresent(testObject('table_Informacao nutricional'), 10)
        WebUI.verifyElementPresent(nutritionRow(), 10)
    }

    @When('I close the meal summary dialog')
    def closeMealSummaryDialog() {
        WebUI.waitForElementClickable(testObject('button_Fechar resumo'), 10)
        WebUI.click(testObject('button_Fechar resumo'))
        WebUI.waitForElementNotPresent(testObject('div_Resumo da refeicao modal'), 10)
    }

    @Then('I do not see the meal summary dialog')
    def doNotSeeMealSummaryDialog() {
        WebUI.verifyElementNotPresent(testObject('div_Resumo da refeicao modal'), 5)
    }

    private static TestObject recipeName(String title) {
        return findTestObject('Page_SmartPantry/p_Recipe name in summary', [('title'): title])
    }

    private static TestObject servingsValue() {
        TestObject servings = new TestObject('Meal summary servings')
        servings.addProperty(
                'xpath',
                ConditionType.EQUALS,
                "//section[@aria-label = 'Meal summary']//ul[contains(@class, 'facts')]" +
                        "//li[.//span[normalize-space() = 'Servings']]/strong")

        return servings
    }

    private static TestObject nutritionRow() {
        TestObject row = new TestObject('Meal summary nutrition row')
        row.addProperty(
                'xpath',
                ConditionType.EQUALS,
                "//section[@aria-label = 'Meal summary']" +
                        "//table[contains(@class, 'nutrition-table')]//tbody/tr")

        return row
    }
}
