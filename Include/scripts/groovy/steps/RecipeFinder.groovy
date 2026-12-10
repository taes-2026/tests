package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Then

class RecipeFinder {

	@And("I select {string} in the menu")
	def selectItemInMenu(String item) {
		TestObject pickerItem = testObject('span_Picker item', [('item') : item])
		WebUI.verifyElementPresent(pickerItem, 10, FailureHandling.STOP_ON_FAILURE)
		WebUI.click(pickerItem)
	}

	@Then("I should see at least one recipe card")
	def seeAtLeastOneRecipeCard() {
		WebUI.verifyElementPresent(testObject('recipe_card'), 20, FailureHandling.STOP_ON_FAILURE)
	}

	@Then("I see {string} as a chosen ingredient")
	def seeChosenIngredient(String item) {
		WebUI.verifyElementPresent(testObject('button_Ingredient chip', [('item') : item.toLowerCase()]), 10,
				FailureHandling.STOP_ON_FAILURE)
	}

	@Then("I do not see {string} as a chosen ingredient")
	def doNotSeeChosenIngredient(String item) {
		WebUI.verifyElementNotPresent(testObject('button_Ingredient chip', [('item') : item.toLowerCase()]), 10,
				FailureHandling.STOP_ON_FAILURE)
	}

	@And("I clear the chosen ingredients")
	def clearChosenIngredients() {
		WebUI.waitForElementClickable(testObject('button_Clear ingredients'), 20)
		WebUI.click(testObject('button_Clear ingredients'))
	}

	@Then("the use ingredients button is disabled")
	def useIngredientsButtonIsDisabled() {
		WebUI.verifyElementHasAttribute(testObject('button_Use_ingredient'), 'disabled', 5,
				FailureHandling.STOP_ON_FAILURE)
	}

	@Then("I see that my pantry is empty")
	def seePantryIsEmpty() {
		WebUI.verifyElementPresent(testObject('p_Picker empty pantry'), 10, FailureHandling.STOP_ON_FAILURE)
	}

	private static TestObject testObject(String name, Map params = [:]) {
		return findTestObject('Page_SmartPantry/' + name, params)
	}
}
