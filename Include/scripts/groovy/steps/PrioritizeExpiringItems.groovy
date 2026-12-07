package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Then

public class PrioritizeExpiringItems {

	@Then("I should see at least one recipe card with {string} ingredient")
	def i_should_see_at_least_one_recipe_card_with_ingredient(String item) {
		waitForRecipes()
		WebUI.click(testObject('recipe_card'))
		WebUI.verifyElementPresent(findTestObject('Page_SmartPantry/li_ingredient', [('item'): item.toLowerCase()]), 10,
				FailureHandling.STOP_ON_FAILURE)
	}

	@Then("the first recipe card is marked as using expiring ingredients")
	def firstCardIsMarkedAsExpiring() {
		waitForRecipes()
		WebUI.verifyElementPresent(testObject('span_First card expiring badge'), 5, FailureHandling.STOP_ON_FAILURE)
	}

	@Then("the first recipe card suggests using up {string}")
	def firstCardSuggestsUsingUp(String item) {
		String info = firstCardExpiringInfo()

		if (!info.toLowerCase().contains(item.toLowerCase())) {
			KeywordUtil.markFailedAndStop("The first recipe card reads '${info}', expected it to suggest using up ${item}")
		}
	}

	@Then("the first recipe card does not suggest using up {string}")
	def firstCardDoesNotSuggestUsingUp(String item) {
		String info = firstCardExpiringInfo()

		if (info.toLowerCase().contains(item.toLowerCase())) {
			KeywordUtil.markFailedAndStop("The first recipe card reads '${info}', but ${item} is not about to expire")
		}
	}

	@Then("no recipe card is marked as using expiring ingredients")
	def noCardIsMarkedAsExpiring() {
		waitForRecipes()
		WebUI.verifyElementNotPresent(testObject('span_Card expiring badge'), 2, FailureHandling.STOP_ON_FAILURE)
		WebUI.verifyElementNotPresent(testObject('p_Card expiring info'), 2, FailureHandling.STOP_ON_FAILURE)
	}

	@Then("the recipes are sorted by expiring products first")
	def recipesSortedByExpiringFirst() {
		waitForRecipes()
		WebUI.verifyOptionSelectedByValue(testObject('select_Ordenar por'), 'expiring', false, 5,
				FailureHandling.STOP_ON_FAILURE)
	}

	private static String firstCardExpiringInfo() {
		waitForRecipes()
		WebUI.verifyElementPresent(testObject('p_First card expiring info'), 5, FailureHandling.STOP_ON_FAILURE)

		return WebUI.getText(testObject('p_First card expiring info')).trim()
	}

	private static void waitForRecipes() {
		WebUI.verifyElementPresent(testObject('recipe_card'), 20, FailureHandling.STOP_ON_FAILURE)
	}

	private static TestObject testObject(String name) {
		return findTestObject('Page_SmartPantry/' + name)
	}
}
