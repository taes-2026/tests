package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import java.time.LocalDate

/**
 * SMAR-40 - the manual entry form is the fallback when the camera cannot be
 * used. The browser in the test run has no camera, so the scanner reports the
 * error and the user continues through "Enter manually".
 */
class ManualProductEntrySteps {

    private static final String PRODUCT_NAME = 'Manual entry test'

    @Given('I am on the product entry screen')
    def navigateToProductEntry() {
        WebUI.openBrowser('')
        WebUI.navigateToUrl('http://localhost:5173/')
        WebUI.setText(findTestObject('Page_SmartPantry/input_Nome do perfil'), 'Teste')
        WebUI.click(findTestObject('Page_SmartPantry/button_Comear'))
        WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Adicionar produto'), 15)
        WebUI.click(findTestObject('Page_SmartPantry/button_Adicionar produto'))
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/button_Digitalizar cdigo de barras'), 15)
    }

    @And('the camera is not available')
    def cameraIsNotAvailable() {
        // Removing getUserMedia makes the scanner fail immediately instead of
        // waiting for a browser permission prompt that cannot be answered.
        WebUI.executeJavaScript("""
            (function () {
                try {
                    Object.defineProperty(navigator, 'mediaDevices', {
                        value: undefined,
                        configurable: true
                    });
                } catch (error) {
                    if (navigator.mediaDevices) {
                        navigator.mediaDevices.getUserMedia = function () {
                            return Promise.reject(new Error('No camera available'));
                        };
                    }
                }
            })();
        """, null)
    }

    @When('I try to scan a barcode')
    def tryToScanBarcode() {
        WebUI.click(findTestObject('Page_SmartPantry/button_Digitalizar cdigo de barras'))
        WebUI.waitForElementVisible(cameraNotice(), 10)
    }

    @Then('I am told that I can enter the product manually')
    def toldToEnterManually() {
        String notice = (WebUI.getText(cameraNotice()) ?: '').trim().toLowerCase()

        if (!notice.contains('camera') || !notice.contains('enter the details manually')) {
            KeywordUtil.markFailedAndStop("Expected the camera fallback notice, got '${notice}'")
        }
    }

    @When('I select the manual entry option')
    def selectManualEntry() {
        WebUI.click(findTestObject('Page_SmartPantry/button_Introduzir manualmente'))
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/input_Nome do produto'), 10)
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/button_Save product'), 10)
    }

    @And('I enter the product details manually')
    def enterProductDetails() {
        WebUI.setText(findTestObject('Page_SmartPantry/input_Nome do produto'), PRODUCT_NAME)
        WebUI.selectOptionByValue(
                findTestObject('Page_SmartPantry/select_Product category'), 'pantry', false)
        WebUI.clearText(findTestObject('Page_SmartPantry/input_Quantidade'))
        WebUI.setText(findTestObject('Page_SmartPantry/input_Quantidade'), '2')
        WebUI.selectOptionByValue(findTestObject('Page_SmartPantry/select_Product unit'), 'kg', false)
        WebUI.setText(
                findTestObject('Page_SmartPantry/input_Data de validade'),
                LocalDate.now().plusDays(30).toString())
    }

    @And('I save the manually entered product')
    def saveProduct() {
        WebUI.click(findTestObject('Page_SmartPantry/button_Save product'))
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h1_Dashboard title'), 15)
    }

    private static TestObject cameraNotice() {
        // The banner is shared with the barcode scan errors, so match its text.
        TestObject notice = new TestObject('Camera fallback notice')
        notice.addProperty(
                'xpath',
                ConditionType.EQUALS,
                "//p[contains(@class, 'notice') and contains(normalize-space(.), 'camera')]")

        return notice
    }
}
