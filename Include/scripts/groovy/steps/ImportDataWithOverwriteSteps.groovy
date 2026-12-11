package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class ImportDataWithOverwriteSteps {

	@When('I import the data file {string}')
	def importDataFile(String fileName) {
		String filePath = RunConfiguration.getProjectDir() + File.separator +
				'Include' + File.separator + 'data' + File.separator + fileName

		if (!new File(filePath).exists()) {
			throw new IllegalArgumentException("Import fixture not found: ${filePath}")
		}

		// The application hides this input, so make it visible before sending the file path.
		WebUI.executeJavaScript('document.querySelector(".file-input").style.display = "block";', null)
		WebUI.uploadFile(findTestObject('Page_SmartPantry/input_file-input'), filePath)
	}

	@And('I confirm the overwrite')
	def confirmOverwrite() {
		// The current UI asks for the import mode in a dialog instead of a
		// browser alert, so pick the destructive overwrite option.
		WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Substituir overwrite'), 10)
		WebUI.click(findTestObject('Page_SmartPantry/button_Substituir overwrite'))
		WebUI.waitForElementNotPresent(findTestObject('Page_SmartPantry/div_Import mode dialog'), 10)
	}

	@Then('I should see the imported data')
	def shouldSeeImportedData() {
		// The imported profile becomes active, so its name is shown on the dashboard.
		TestObject importedProfile = new TestObject('Perfil Importado')
		importedProfile.addProperty('xpath', ConditionType.EQUALS, "//p[contains(@class, 'welcome-text')]//strong[normalize-space() = 'Perfil Importado']")
		WebUI.waitForElementVisible(importedProfile, 15)

		TestObject importedItem = new TestObject('Maçã')
		importedItem.addProperty('xpath', ConditionType.EQUALS, "//td[normalize-space(.) = 'Maçã']")
		WebUI.waitForElementVisible(importedItem, 15)

		WebUI.verifyTextPresent('Perfil Importado', false, FailureHandling.STOP_ON_FAILURE)
		WebUI.verifyTextPresent('Maçã', false, FailureHandling.STOP_ON_FAILURE)
	}

	@Then('I should not see the previous data')
	def shouldNotSeePreviousData() {
		// Overwrite mode replaces the whole backup, so the profile created in the
		// Background must no longer be visible on the dashboard.
		WebUI.verifyTextNotPresent('Teste', false, FailureHandling.STOP_ON_FAILURE)
	}
}
