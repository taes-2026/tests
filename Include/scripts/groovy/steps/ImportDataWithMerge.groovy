package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Then

public class ImportDataWithMerge {

	private static TestObject itemCell(String name) {
		return findTestObject('Page_SmartPantry/td_Pantry item', [('item') : name])
	}

	@And('I choose to merge the data')
	def chooseMerge() {
		WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Juntar merge'), 10)
		WebUI.click(findTestObject('Page_SmartPantry/button_Juntar merge'))
		WebUI.waitForElementNotPresent(findTestObject('Page_SmartPantry/div_Import mode dialog'), 5)
	}

	@And('I cancel the import')
	def cancelImport() {
		WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Cancelar import'), 10)
		WebUI.click(findTestObject('Page_SmartPantry/button_Cancelar import'))
		WebUI.waitForElementNotPresent(findTestObject('Page_SmartPantry/div_Import mode dialog'), 5)
	}

	@Then('I should see the existing and imported data')
	def shouldSeeExistingAndImportedData() {
		WebUI.verifyElementPresent(findTestObject('Page_SmartPantry/p_Import success merge'), 10,
				FailureHandling.STOP_ON_FAILURE)

		WebUI.verifyTextPresent('Milk', false, FailureHandling.STOP_ON_FAILURE)
		WebUI.verifyTextPresent('Teste', false, FailureHandling.STOP_ON_FAILURE)

		WebUI.verifyTextPresent('Apple', false, FailureHandling.STOP_ON_FAILURE)
		WebUI.verifyTextPresent('Imported Profile', false, FailureHandling.STOP_ON_FAILURE)
	}

	@Then('I should see the import error {string}')
	def shouldSeeImportError(String message) {
		WebUI.verifyElementPresent(
				findTestObject('Page_SmartPantry/p_Import error', [('message') : message]), 10,
				FailureHandling.STOP_ON_FAILURE)
	}

	@And('I should not see the import mode dialog')
	def shouldNotSeeDialog() {
		WebUI.verifyElementNotPresent(findTestObject('Page_SmartPantry/div_Import mode dialog'), 3)
	}

	@Then('I should see the item {string} only once')
	def shouldSeeItemOnce(String name) {
		TestObject cell = itemCell(name)
		WebUI.waitForElementVisible(cell, 10)
		int count = WebUI.findWebElements(cell, 5).size()
		WebUI.verifyEqual(count, 1)
	}

	@And('I should not see the item {string}')
	def shouldNotSeeItem(String name) {
		WebUI.verifyElementNotPresent(itemCell(name), 3)
	}
}