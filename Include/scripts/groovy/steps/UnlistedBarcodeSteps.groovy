package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonSlurper

import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import java.time.LocalDate
import java.util.regex.Pattern

/**
 * SMAR-41 - manual entry for a barcode that the public catalogue does not list.
 *
 * The image asset encodes a valid EAN-13 (2000000012346) that Open Food Facts
 * does not know. The application must keep that barcode, open the manual form
 * and save the product the user types in.
 */
class UnlistedBarcodeSteps {

    private static final String PRODUCT_NAME = 'Unlisted oats test'

    @Given('the public catalogue does not list the barcode {string}')
    def mockUnlistedBarcode(String barcode) {
        WebUI.executeJavaScript("""
            (function () {
                if (!window.__smar41Fetch) {
                    window.__smar41Fetch = window.fetch;
                    window.fetch = function (input, init) {
                        const url = (input && input.url) ? input.url : String(input);
                        if (url.indexOf('openfoodfacts.org') >= 0) {
                            return Promise.resolve(new Response(JSON.stringify({ status: 0 }), {
                                status: 404,
                                headers: { 'Content-Type': 'application/json' }
                            }));
                        }
                        return window.__smar41Fetch.apply(this, arguments);
                    };
                }
            })();
        """, null)
    }

    @When('I upload the unlisted product barcode image {string}')
    def uploadUnlistedBarcodeImage(String imagePath) {
        File fixture = new File(RunConfiguration.getProjectDir(), imagePath)

        if (!fixture.isFile()) {
            KeywordUtil.markFailedAndStop("Barcode fixture not found: ${fixture.absolutePath}")
        }

        // Selenium's remote upload rejects mixed separators, so hand it a
        // canonical Windows path instead of joining with '/' and '\'.
        String filePath = fixture.getCanonicalPath()

        // The file input is visually hidden behind its label. Making it visible
        // keeps Selenium's uploadFile deterministic.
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

        // Decoding and the Open Food Facts lookup are asynchronous. The name
        // input only exists on the manual entry screen, so waiting for it also
        // waits for the automatic navigation.
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/input_Nome do produto'), 30)
    }

    @Then('the manual entry form opens for the unlisted barcode {string}')
    def verifyManualFormOpen(String barcode) {
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/input_Nome do produto'), 10)

        String url = WebUI.getUrl()

        if (!url.contains('/items/new/manual') ||
                !url.contains("barcode=${barcode}") ||
                !url.contains('reason=unlisted')) {
            KeywordUtil.markFailedAndStop("Unexpected manual entry URL: ${url}")
        }

        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/p_barcode value'), 10)
        String shownBarcode = (WebUI.getText(findTestObject('Page_SmartPantry/p_barcode value')) ?: '').trim()

        if (!shownBarcode.contains(barcode)) {
            KeywordUtil.markFailedAndStop("Expected the barcode ${barcode} on the form, got '${shownBarcode}'")
        }
    }

    @And('the manual form explains that the barcode is not listed')
    def verifyUnlistedNotice() {
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/p_barcode form notice'), 10)
        String notice = (WebUI.getText(findTestObject('Page_SmartPantry/p_barcode form notice')) ?: '').toLowerCase()

        if (!notice.contains('not listed')) {
            KeywordUtil.markFailedAndStop("Expected the unlisted barcode notice, got '${notice}'")
        }
    }

    @When('I enter the details of the unlisted product')
    def enterUnlistedProductDetails() {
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

    @And('I save the unlisted product')
    def saveUnlistedProduct() {
        WebUI.click(findTestObject('Page_SmartPantry/button_Save product'))
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h1_Dashboard title'), 15)
    }

    @Then('the unlisted product {string} appears in my pantry')
    def verifyUnlistedProductInPantry(String name) {
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h1_Dashboard title'), 15)
        WebUI.verifyTextPresent('(?is).*' + Pattern.quote(name) + '.*', true)
    }

    @Then('the saved product keeps the barcode {string}')
    def verifySavedProductBarcode(String barcode) {
        String raw = (WebUI.executeJavaScript(
                "return localStorage.getItem('smartpantry:items');", null) ?: '[]').toString()

        def items = new JsonSlurper().parseText(raw)
        def item = items.find { it.name == PRODUCT_NAME }

        if (item == null) {
            KeywordUtil.markFailedAndStop("The product '${PRODUCT_NAME}' was not saved in the pantry")
        }

        if (item.barcode != barcode) {
            KeywordUtil.markFailedAndStop("Expected the saved barcode ${barcode}, got '${item.barcode}'")
        }
    }

    @When('I save the unlisted product without a name')
    def saveUnlistedProductWithoutName() {
        WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Save product'), 10)
        WebUI.click(findTestObject('Page_SmartPantry/button_Save product'))
        WebUI.delay(1)
    }

    @Then('the manual entry form is still shown')
    def manualEntryFormIsStillShown() {
        String url = WebUI.getUrl()

        if (!url.contains('/items/new/manual')) {
            KeywordUtil.markFailedAndStop("The application left the manual entry form: ${url}")
        }

        WebUI.waitForElementVisible(byXpath("//h1[normalize-space() = 'Enter product']"), 10)
    }

    @When('I leave the manual entry form')
    def leaveManualEntryForm() {
        TestObject back = byXpath("//main[contains(@class,'entry')]//a[contains(@class,'back')]")

        WebUI.waitForElementClickable(back, 10)
        WebUI.click(back)
        WebUI.waitForElementVisible(byXpath("//h1[normalize-space() = 'Add product']"), 10)
    }

    @Then('the pantry lists {string} in the {string} category with {string}')
    def pantryListsProduct(String name, String category, String quantity) {
        String row = "//table//tr[td[1][normalize-space() = '${name}']]"

        WebUI.waitForElementVisible(byXpath(row), 10)

        String actualCategory = WebUI.getText(byXpath(row + '/td[2]')).trim()
        String actualQuantity = WebUI.getText(byXpath(row + '/td[3]')).trim()

        if (actualCategory != category) {
            KeywordUtil.markFailedAndStop("The pantry shows the category '${actualCategory}' for ${name}, expected ${category}")
        }
        if (!actualQuantity.contains(quantity)) {
            KeywordUtil.markFailedAndStop("The pantry shows '${actualQuantity}' for ${name}, expected ${quantity}")
        }
    }

    @Then('the pantry does not contain {string}')
    def pantryDoesNotContain(String name) {
        List items = pantryItems()

        if (items.any { it.name == name }) {
            KeywordUtil.markFailedAndStop("The pantry contains the product '${name}'")
        }
    }

    private static List pantryItems() {
        String raw = (WebUI.executeJavaScript(
                "return localStorage.getItem('smartpantry:items');", null) ?: '[]').toString()

        return (List) new JsonSlurper().parseText(raw)
    }

    private static TestObject byXpath(String xpath) {
        TestObject object = new TestObject()

        object.addProperty('xpath', ConditionType.EQUALS, xpath)

        return object
    }
}
