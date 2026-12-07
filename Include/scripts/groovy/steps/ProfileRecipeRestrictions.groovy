package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then

public class ProfileRecipeRestrictions {

	@Given("I start the application in the {string} url with vegetarian diet and dairy intolerance")
	def startApplicationWithDietAndIntolerance(String url) {
		startWithProfile(url, 'vegetarian')
		WebUI.click(findTestObject('Page_SmartPantry/input_Lactose'))
		WebUI.click(findTestObject('Page_SmartPantry/button_Comear'))
	}

	@Given("I start the application in the {string} url with omnivore diet and pork restriction")
	def startApplicationWithDietAndRestriction(String url) {
		startWithProfile(url, 'omnivore')
		WebUI.click(findTestObject('Page_SmartPantry/input_Carne de Porco'))
		WebUI.click(findTestObject('Page_SmartPantry/button_Comear'))
	}

	@Given("I start the application in the {string} url with the {string} diet")
	def startApplicationWithDiet(String url, String diet) {
		startWithProfile(url, diet)
		WebUI.click(findTestObject('Page_SmartPantry/button_Comear'))
	}

	@Given("I start the application in the {string} url with the {string} intolerance")
	def startApplicationWithIntolerance(String url, String intolerance) {
		startWithProfile(url, 'omnivore')
		WebUI.click(findTestObject('Page_SmartPantry/input_Intolerance', [('value') : intolerance]))
		WebUI.click(findTestObject('Page_SmartPantry/button_Comear'))
	}

	@And("I open the first recipe card")
	def openRecipeCard() {
		WebUI.verifyElementPresent(findTestObject('Page_SmartPantry/recipe_card'), 20, FailureHandling.STOP_ON_FAILURE)
		WebUI.click(findTestObject('Page_SmartPantry/recipe_card'))
	}

	@Then("I see the vegetarian and dairy free tags")
	def seeTags() {
		seeTag('Vegetarian')
		seeTag('Dairy free')
	}

	@Then("I see the {string} tag")
	def seeTag(String tag) {
		WebUI.verifyElementPresent(findTestObject('Page_SmartPantry/span_Recipe tag', [('tag') : tag]), 10,
				FailureHandling.STOP_ON_FAILURE)
	}

	@And("I search for pork in the search bar")
	def searchPorkInSearchBar() {
		WebUI.setText(findTestObject('Page_SmartPantry/input_Pesquisar receitas (ex_ pasta)'), 'Pork')
		WebUI.click(findTestObject('Page_SmartPantry/button_Comear'))
	}

	@Then("I see there is no recipes")
	def checkIfThereIsNoRecipes() {
		WebUI.verifyElementPresent(findTestObject('Page_SmartPantry/p_Nenhuma receita encontrada'), 20,
				FailureHandling.STOP_ON_FAILURE)
	}

	@Then("the recipes are suggested for the {string} profile with the {string} diet")
	def recipesSuggestedForProfile(String name, String diet) {
		WebUI.verifyElementPresent(findTestObject('Page_SmartPantry/p_Profile hint'), 10, FailureHandling.STOP_ON_FAILURE)
		String hint = WebUI.getText(findTestObject('Page_SmartPantry/p_Profile hint')).trim()

		if (!hint.contains(name) || !hint.contains('(' + diet + ')')) {
			KeywordUtil.markFailedAndStop("The recipes page reads '${hint}', expected the profile ${name} with the ${diet} diet")
		}
	}

	private static void startWithProfile(String url, String diet) {
		WebUI.openBrowser('')
		WebUI.navigateToUrl(url)
		WebUI.setText(findTestObject('Page_SmartPantry/input_Nome do perfil'), 'Teste')
		WebUI.selectOptionByValue(findTestObject('Page_SmartPantry/select_Dieta OmnvoroVegetarianoVeganoPescetaria'), diet,
				false)
	}
}
