package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.And
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import java.time.LocalDate
import java.util.regex.Pattern

/**
 * Barcode product lookup (image-upload path).
 *
 * Katalon cannot give a browser a real camera feed deterministically, so the
 * tests drive the image-upload fallback. That path runs the same Quagga2
 * decoder and the same Open Food Facts lookup as the camera scanner.
 *
 * Fixture: assets/fastio.jpg encodes EAN-13 5604055111008, whose Open Food
 * Facts record has no pack size. The application therefore defaults the
 * standard size to 1 unit.
 */
class BarcodeProductLookup {

    private static final String BARCODE = '5604055111008'
    private static final String EXPECTED_NAME = 'Fastio'
    private static final String EXPECTED_CATEGORY = 'drinks'

    @When('I open the product entry screen')
    def openProductEntry() {
        WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Adicionar produto'), 15)
        WebUI.click(findTestObject('Page_SmartPantry/button_Adicionar produto'))
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/button_Digitalizar cdigo de barras'), 15)
    }

    @And('I can upload a barcode image or enter the product manually')
    def verifyFallbackOptions() {
        WebUI.verifyTextPresent('Upload barcode image', false)
        WebUI.verifyElementVisible(findTestObject('Page_SmartPantry/button_Introduzir manualmente'))
        WebUI.verifyElementPresent(findTestObject('Page_SmartPantry/input_product barcode image'), 5)
    }

    @When('I upload the product barcode image {string}')
    def uploadBarcodeImage(String imagePath) {
        String filePath = RunConfiguration.getProjectDir() + File.separator +
                imagePath.replace('/', File.separator)

        if (!new File(filePath).isFile()) {
            KeywordUtil.markFailedAndStop("Barcode fixture not found: ${filePath}")
        }

        // Quagga draws the image on a 2D canvas and reads the pixels back. On
        // machines where Chrome uses a GPU-accelerated canvas, the readback is
        // empty and every scan reports "Could not read a barcode". Asking for a
        // software canvas keeps the decode deterministic across environments.
        WebUI.executeJavaScript(
                'var original = HTMLCanvasElement.prototype.getContext;' +
                        'HTMLCanvasElement.prototype.getContext = function (type, options) {' +
                        '  if (type === "2d") {' +
                        '    options = Object.assign({}, options, { willReadFrequently: true });' +
                        '  }' +
                        '  return original.call(this, type, options);' +
                        '};',
                null)

        // The input is visually hidden behind its label; Selenium can still set
        // the file, but making it visible keeps uploadFile deterministic.
        WebUI.executeJavaScript(
                'var input = document.querySelector(\'label.file-button input[type="file"]\');' +
                        'input.style.display = "block";' +
                        'input.style.position = "static";' +
                        'input.style.width = "auto";' +
                        'input.style.height = "auto";' +
                        'input.style.opacity = "1";' +
                        'input.style.pointerEvents = "auto";',
                null)

        WebUI.uploadFile(findTestObject('Page_SmartPantry/input_product barcode image'), filePath)

        // Decoding and the Open Food Facts request are asynchronous. The name
        // input only exists on the manual entry screen, so waiting for it also
        // waits for the navigation.
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/input_Nome do produto'), 30)
    }

    @Then('the product form is prefilled from the public catalog')
    def verifyPrefilledForm() {
        String url = WebUI.getUrl()

        if (!url.contains('/items/new/manual') ||
                !url.contains("barcode=${BARCODE}") ||
                !url.contains('source=scan')) {
            KeywordUtil.markFailedAndStop("Unexpected manual entry URL: ${url}")
        }

        String name = (WebUI.executeJavaScript(
                'return document.querySelector(\'input[autocomplete="off"]\').value;', null) ?: '')
                .toString().trim()

        if (!name.toLowerCase().contains(EXPECTED_NAME.toLowerCase())) {
            KeywordUtil.markFailedAndStop("Product name was not prefilled from the catalog: '${name}'")
        }

        WebUI.verifyOptionSelectedByValue(
                findTestObject('Page_SmartPantry/select_Categoria FrutasLegumesCarnesPeixeLaticn'),
                EXPECTED_CATEGORY, false, 5)
        WebUI.verifyOptionSelectedByValue(
                findTestObject('Page_SmartPantry/select_Unidade Unidade(s)kggLmlEmbalagem'),
                'unit', false, 5)

        String quantity = (WebUI.executeJavaScript(
                'return document.querySelector(\'input[type="number"]\').value;', null) ?: '')
                .toString().trim()

        if (quantity != '1') {
            KeywordUtil.markFailedAndStop("Expected the default quantity 1, got '${quantity}'")
        }

        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/p_barcode form notice'), 5)
        String notice = (WebUI.getText(findTestObject('Page_SmartPantry/p_barcode form notice')) ?: '').trim()

        if (!notice.contains('Product found in the catalogue')) {
            KeywordUtil.markFailedAndStop("Expected the catalog success notice, got '${notice}'")
        }
    }

    @And('the scanned barcode is kept on the form')
    def verifyBarcodeShown() {
        WebUI.verifyElementVisible(findTestObject('Page_SmartPantry/p_barcode value'))
        String text = (WebUI.getText(findTestObject('Page_SmartPantry/p_barcode value')) ?: '').trim()

        if (!text.contains(BARCODE)) {
            KeywordUtil.markFailedAndStop("Expected the barcode ${BARCODE} on the form, got '${text}'")
        }
    }

    @When('I change the product name to {string} and the quantity to {int}')
    def adjustPrefilledProduct(String name, int quantity) {
        WebUI.setText(findTestObject('Page_SmartPantry/input_Nome do produto'), name)
        WebUI.setText(findTestObject('Page_SmartPantry/input_Quantidade'), quantity.toString())
    }

    @When('I save the scanned product with an expiration date {int} days from now')
    def saveScannedProduct(int days) {
        WebUI.setText(
                findTestObject('Page_SmartPantry/input_Data de validade'),
                LocalDate.now().plusDays(days).toString())
        WebUI.click(findTestObject('Page_SmartPantry/button_Guardar'))
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h1_Dashboard title'), 15)
    }

    @Then('the scanned product appears in my pantry')
    def verifyScannedProductInPantry() {
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h1_Dashboard title'), 15)
        WebUI.verifyTextPresent('(?is).*' + Pattern.quote(EXPECTED_NAME) + '.*', true)
    }

    @Then('the scanned product {string} appears in my pantry with quantity {int}')
    def verifyAdjustedProductInPantry(String name, int quantity) {
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h1_Dashboard title'), 15)
        WebUI.verifyTextPresent('(?is).*' + Pattern.quote(name) + '.*', true)
        WebUI.verifyTextPresent('(?is).*' + quantity + ' Unit\\(s\\).*', true)
    }
}
