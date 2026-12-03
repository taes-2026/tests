package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import java.time.LocalDate

/**
 * SMAR-38 - correcting the auto-populated name, category and standard size of
 * an item that is already in the pantry. The dashboard exposes an Edit button
 * per row and the EditItemDialog preserves the item id, barcode, creation date
 * and expiry date while updating the fields the user changes.
 */
class EditPantryItemSteps {

    @Given('the pantry has a product {string} in category {string} with quantity {string} and unit {string}')
    def addProduct(String name, String category, String quantity, String unit) {
        WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Add product'), 10)
        WebUI.click(findTestObject('Page_SmartPantry/button_Add product'))

        WebUI.waitForElementClickable(findTestObject('Page_SmartPantry/button_Enter manually'), 10)
        WebUI.click(findTestObject('Page_SmartPantry/button_Enter manually'))

        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/input_Nome do produto'), 10)
        WebUI.setText(findTestObject('Page_SmartPantry/input_Nome do produto'), name)

        WebUI.selectOptionByLabel(findTestObject('Page_SmartPantry/select_Product category'), category, false)
        WebUI.setText(findTestObject('Page_SmartPantry/input_Quantidade'), quantity)
        WebUI.selectOptionByLabel(findTestObject('Page_SmartPantry/select_Product unit'), unit, false)
        WebUI.setText(
            findTestObject('Page_SmartPantry/input_Data de validade'),
            LocalDate.now().plusDays(5).toString()
        )

        WebUI.click(findTestObject('Page_SmartPantry/button_Save product'))
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/h1_Dashboard title'), 15)
        WebUI.waitForElementVisible(pantryRow(name), 10)
    }

    @When('I edit the pantry item {string}')
    def editItem(String name) {
        TestObject editButton = findTestObject('Page_SmartPantry/button_Edit item', [('item'): name])

        WebUI.waitForElementClickable(editButton, 10)
        WebUI.click(editButton)
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/input_EditItem name'), 10)
    }

    @When('I change the item name to {string}')
    def changeItemName(String name) {
        WebUI.clearText(findTestObject('Page_SmartPantry/input_EditItem name'))
        WebUI.setText(findTestObject('Page_SmartPantry/input_EditItem name'), name)
    }

    @When('I change the item category to {string}')
    def changeItemCategory(String category) {
        WebUI.selectOptionByLabel(
            findTestObject('Page_SmartPantry/select_EditItem category'),
            category,
            false
        )
    }

    @When('I change the item quantity to {string}')
    def changeItemQuantity(String quantity) {
        WebUI.clearText(findTestObject('Page_SmartPantry/input_EditItem quantity'))
        WebUI.setText(findTestObject('Page_SmartPantry/input_EditItem quantity'), quantity)
    }

    @When('I change the item unit to {string}')
    def changeItemUnit(String unit) {
        WebUI.selectOptionByLabel(findTestObject('Page_SmartPantry/select_EditItem unit'), unit, false)
    }

    @When('I save the item changes')
    def saveItemChanges() {
        WebUI.click(findTestObject('Page_SmartPantry/button_Save changes'))
        WebUI.waitForElementNotPresent(findTestObject('Page_SmartPantry/input_EditItem name'), 10)
        WebUI.waitForElementVisible(findTestObject('Page_SmartPantry/p_Item updated'), 10)
        WebUI.verifyTextPresent('updated successfully', false)
    }

    @When('I cancel the item edit')
    def cancelItemEdit() {
        WebUI.click(findTestObject('Page_SmartPantry/button_Cancel edit'))
        WebUI.waitForElementNotPresent(findTestObject('Page_SmartPantry/input_EditItem name'), 10)
    }

    @Then('I see the updated item {string} with category {string} and {string}')
    def seeUpdatedItem(String name, String category, String quantityAndUnit) {
        WebUI.waitForElementVisible(pantryRow(name), 10)
        WebUI.verifyElementText(pantryCell(name, 2), category)
        WebUI.verifyElementText(pantryCell(name, 3), quantityAndUnit)
    }

    private static TestObject pantryRow(String name) {
        return xpath("//table//tr[td[1][normalize-space() = '${name}']]")
    }

    private static TestObject pantryCell(String name, int column) {
        return xpath("//table//tr[td[1][normalize-space() = '${name}']]/td[${column}]")
    }

    private static TestObject xpath(String expression) {
        TestObject object = new TestObject()
        object.addProperty('xpath', ConditionType.EQUALS, expression)

        return object
    }
}
