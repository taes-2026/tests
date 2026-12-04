package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Then
import io.cucumber.java.en.When

/**
 * SMAR-101 - removing an item that is no longer in the pantry.
 *
 * The dashboard exposes a Remove button per row. The browser asks for
 * confirmation before the item is deleted, so the scenarios cover both
 * accepting and dismissing that confirmation.
 */
class RemovePantryItemSteps {

    @When('I remove the pantry item {string}')
    def removePantryItem(String name) {
        def removeButton = findTestObject('Page_SmartPantry/button_Remove item', [('item'): name])

        WebUI.waitForElementClickable(removeButton, 10)
        WebUI.click(removeButton)
    }

    @When('I confirm the item removal')
    def confirmItemRemoval() {
        WebUI.waitForAlert(5)
        WebUI.acceptAlert()
    }

    @When('I cancel the item removal')
    def cancelItemRemoval() {
        WebUI.waitForAlert(5)
        WebUI.dismissAlert()
    }

    @Then('I see the confirmation that {string} was removed')
    def seeRemovalConfirmation(String name) {
        def message = findTestObject('Page_SmartPantry/p_Item removed')

        WebUI.waitForElementVisible(message, 10)
        WebUI.verifyElementText(
            message,
            "Item \"${name}\" removed from the pantry."
        )
    }
}
