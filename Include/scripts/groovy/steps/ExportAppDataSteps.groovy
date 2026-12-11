package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonSlurper

import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class ExportAppDataSteps {

	private String exportedFileName
	private String exportedFileDate

	@When("I tap the Exportar dados button")
	def tapExportarDadosButton() {
		captureExportFile()

		WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Exportar dados'), 10)
		WebUI.click(findTestObject('Page_SmartPantry/button_Exportar dados'))
	}

	@Then("I should see the export confirmation message")
	def shouldSeeExportConfirmationMessage() {
		WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/p_Dados exportados'), 10)

		String actual = (WebUI.getText(findTestObject('Page_SmartPantry/p_Dados exportados')) ?: '').trim()
		def matcher = actual =~ /^Data exported to (smartpantry-(\d{4}-\d{2}-\d{2})\.json)\.$/

		if (!matcher.matches()) {
			KeywordUtil.markFailedAndStop("Unexpected export confirmation message: '${actual}'")
		}

		exportedFileName = matcher.group(1)
		exportedFileDate = matcher.group(2)
	}

	@Then("the export contains the app data")
	def exportContainsAppData() {
		String raw = null
		long deadline = System.currentTimeMillis() + 10_000

		while (System.currentTimeMillis() < deadline) {
			def captured = WebUI.executeJavaScript('return window.__smar66ExportText || null;', null)

			if (captured != null && !captured.toString().trim().isEmpty()) {
				raw = captured.toString()
				break
			}

			WebUI.delay(0.2)
		}

		if (raw == null) {
			KeywordUtil.markFailedAndStop('The application did not build the export file')
		}

		def payload = new JsonSlurper().parseText(raw)

		if (payload.app != 'smartpantry') {
			KeywordUtil.markFailedAndStop("Unexpected export app identifier: '${payload.app}'")
		}
		if (!(payload.version instanceof Number) || payload.version < 1) {
			KeywordUtil.markFailedAndStop("Unexpected export version: '${payload.version}'")
		}
		if (!payload.exportedAt || !payload.exportedAt.toString().startsWith(exportedFileDate)) {
			KeywordUtil.markFailedAndStop(
					"The export date '${payload.exportedAt}' does not match the file '${exportedFileName}'")
		}
		if (!(payload.data instanceof Map)) {
			KeywordUtil.markFailedAndStop('The export does not contain the application data')
		}

		['items', 'profiles', 'bookmarks'].each { key ->
			if (!payload.data.containsKey(key)) {
				KeywordUtil.markFailedAndStop("The export does not contain the '${key}' data")
			}
		}
	}

	private static void captureExportFile() {
		// Keep the JSON that the application turns into the download so the test
		// can verify the exported content instead of only the confirmation text.
		WebUI.executeJavaScript("""
			(function () {
				if (window.__smar66CreateObjectUrl) return;

				window.__smar66CreateObjectUrl = URL.createObjectURL;
				URL.createObjectURL = function (blob) {
					blob.text().then(function (text) {
						window.__smar66ExportText = text;
					});

					return window.__smar66CreateObjectUrl.call(URL, blob);
				};
			})();
		""", null)
	}
}
