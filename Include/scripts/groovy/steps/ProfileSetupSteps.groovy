package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.When

class ProfileSetup {

  @Given("I start the application at {string}")
  def startApplication(String url) {
    WebUI.openBrowser(null)
    WebUI.navigateToUrl(url)
    WebUI.waitForElementVisible(testObject('input_Nome do perfil'), 15)
    WebUI.setText(testObject('input_Nome do perfil'), 'Teste')
  }

  @When("the onboarding is shown")
  def isOnboardingShowing() {
    WebUI.verifyElementPresent(testObject('h1_Novo perfil'), 10, FailureHandling.STOP_ON_FAILURE)
  }

  @And("I fill in my household preferences and dietary restrictions")
  def fillPreferences() {
    // Lactose and Gluten intolerances (checkbox values in the app)
    WebUI.click(testObject('input_Intolerance', [('value') : 'dairy']))
    WebUI.click(testObject('input_Intolerance', [('value') : 'gluten']))
    WebUI.verifyElementChecked(testObject('input_Intolerance', [('value') : 'dairy']), 5, FailureHandling.STOP_ON_FAILURE)
    WebUI.verifyElementChecked(testObject('input_Intolerance', [('value') : 'gluten']), 5, FailureHandling.STOP_ON_FAILURE)
  }

  @And("I confirm the profile preferences")
  def confirmPreferences() {
    WebUI.click(testObject('button_Comear'))
  }

  @And("I see the dashboard with my profile active")
  def isOnDashboard() {
    WebUI.verifyElementPresent(testObject('h1_Dashboard title'), 15, FailureHandling.STOP_ON_FAILURE)
    String url = WebUI.getUrl()
    if (!url.endsWith('/dashboard')) {
      KeywordUtil.markFailedAndStop("Expected the dashboard, but the URL is ${url}")
    }
  }

  private static TestObject testObject(String name, Map params = [:]) {
    return findTestObject('Page_SmartPantry/' + name, params)
  }
}
