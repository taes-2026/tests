package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

/**
 * SMAR-60 - the "Quantidades consumidas" dialog shown before a meal is finished.
 *
 * Tapping "Concluir refeição" on the last step of the cooking guide opens the
 * dialog instead of finishing the meal: every recipe ingredient gets an editable
 * amount (defaulting to the recipe amount), ingredients without a pantry match
 * are listed but cannot be edited, "Repor receita" restores the defaults and
 * only "Confirmar refeição" deducts the pantry and shows the meal summary.
 */
class AdjustConsumedQuantities {

    @Given('the pantry has 100 units of {string}')
    def seedPantryItem(String name) {
        String safeName = name.replace('\\', '\\\\').replace("'", "\\'")

        WebUI.executeJavaScript("""
            (function () {
                const now = new Date();
                const pad = function (n) { return String(n).padStart(2, '0'); };
                const expiry = new Date(now.getFullYear(), now.getMonth(), now.getDate() + 10);
                const date = expiry.getFullYear() + '-' + pad(expiry.getMonth() + 1) + '-' + pad(expiry.getDate());
                const item = {
                    id: 'pantry-item-1',
                    name: '${safeName}',
                    category: 'other',
                    quantity: 100,
                    unit: 'unit',
                    expirationDate: date,
                    createdAt: now.toISOString(),
                    updatedAt: now.toISOString()
                };
                localStorage.setItem('smartpantry:items', JSON.stringify([item]));
            })();
        """, null)
    }

    @Given('the recipe catalogue has a Carrot Soup recipe')
    def seedRecipeCatalogue() {
        String resultsJson = '''[
  {
    "id": 900001,
    "title": "Carrot Soup",
    "image": "https://img.spoonacular.com/recipes/900001-312x231.jpg",
    "imageType": "jpg",
    "usedIngredients": [
      { "id": 1, "name": "carrots", "original": "1 carrot" }
    ],
    "missedIngredients": [
      { "id": 2, "name": "onion", "original": "1 onion" },
      { "id": 3, "name": "garlic", "original": "2 cloves garlic" },
      { "id": 4, "name": "salt", "original": "1 tsp salt" }
    ],
    "usedIngredientCount": 1,
    "missedIngredientCount": 3
  }
]'''
        String recipeJson = '''{
  "id": 900001,
  "title": "Carrot Soup",
  "image": "https://img.spoonacular.com/recipes/900001-312x231.jpg",
  "imageType": "jpg",
  "servings": 2,
  "readyInMinutes": 25,
  "preparationMinutes": 5,
  "cookingMinutes": 20,
  "healthScore": 70,
  "pricePerServing": 120,
  "sourceName": "Test kitchen",
  "sourceUrl": "https://example.com/carrot-soup",
  "creditsText": "Test kitchen",
  "summary": "A simple carrot soup.",
  "instructions": "Chop the carrots, simmer everything and serve.",
  "cuisines": [],
  "dishTypes": ["soup"],
  "diets": ["vegetarian"],
  "vegetarian": true,
  "vegan": false,
  "glutenFree": true,
  "dairyFree": true,
  "veryHealthy": true,
  "cheap": true,
  "veryPopular": false,
  "extendedIngredients": [
    { "id": 1, "name": "carrots", "original": "1 carrot", "amount": 1, "unit": "unit", "image": "" },
    { "id": 2, "name": "onion", "original": "1 onion", "amount": 1, "unit": "unit", "image": "" },
    { "id": 3, "name": "garlic", "original": "2 cloves garlic", "amount": 2, "unit": "cloves", "image": "" },
    { "id": 4, "name": "salt", "original": "1 tsp salt", "amount": 1, "unit": "tsp", "image": "" }
  ],
  "analyzedInstructions": [
    {
      "name": "",
      "steps": [
        { "number": 1, "step": "Chop the carrots." },
        { "number": 2, "step": "Simmer everything for 20 minutes." },
        { "number": 3, "step": "Serve the soup." }
      ]
    }
  ],
  "nutrition": { "nutrients": [] }
}'''
        String resultsPayload = resultsJson.getBytes('UTF-8').encodeBase64().toString()
        String recipePayload = recipeJson.getBytes('UTF-8').encodeBase64().toString()

        WebUI.executeJavaScript("""
            (function () {
                const results = JSON.parse(atob('${resultsPayload}'));
                const recipe = JSON.parse(atob('${recipePayload}'));
                const fetchedAt = new Date().toISOString();
                const key = 'addRecipeInformation=true&fillIngredients=true&includeIngredients=carrot&number=20&sort=max-used-ingredients';
                const cache = {};
                cache[key] = { fetchedAt: fetchedAt, results: results };
                localStorage.setItem('smartpantry:recipeSearchCache', JSON.stringify(cache));
                localStorage.setItem('smartpantry:cachedRecipes', JSON.stringify({ '900001': recipe }));
            })();
        """, null)
    }

    @Then('I see the consumed quantities dialog')
    def seeDialog() {
        WebUI.waitForElementVisible(testObject('div_Consumed quantities dialog'), 15)

        String title = WebUI.getText(testObject('h2_Consumed quantities title')).trim()

        if (title != 'Consumed quantities') {
            KeywordUtil.markFailedAndStop("The consumed quantities dialog shows the title '${title}'")
        }
    }

    @Then('the consumed quantities dialog shows {string} with the stock quantity {string}')
    def dialogShowsStockQuantity(String ingredient, String quantity) {
        WebUI.waitForElementPresent(row(ingredient), 10)

        String text = WebUI.getText(
            byXpath(rowXpath(ingredient) + "//span[contains(@class,'stock')]")).trim()

        if (!(text =~ /In your pantry:\s*${quantity}(?!\d)/)) {
            KeywordUtil.markFailedAndStop(
                "The dialog shows the stock '${text}' for ${ingredient}, expected ${quantity}")
        }
    }

    @When('I set the consumed quantity of {string} to {string}')
    def setConsumedQuantity(String ingredient, String amount) {
        TestObject input = quantityInput(ingredient)

        WebUI.waitForElementVisible(input, 10)
        WebUI.clearText(input)
        WebUI.setText(input, amount)
    }

    @Then('the consumed quantity of {string} is {string}')
    def consumedQuantityIs(String ingredient, String amount) {
        String actual = consumedQuantity(ingredient)

        if (actual != amount) {
            KeywordUtil.markFailedAndStop(
                "The dialog shows the consumed quantity '${actual}' for ${ingredient}, expected ${amount}")
        }
    }

    @When('I increase the consumed quantity of {string}')
    def increaseConsumedQuantity(String ingredient) {
        clickStepButton(ingredient, 2)
    }

    @Then('the consumed quantities dialog marks {string} as adjusted')
    def markedAsAdjusted(String ingredient) {
        WebUI.waitForElementVisible(
            byXpath(rowXpath(ingredient) + "//span[contains(@class,'adjusted')]"), 10)
    }

    @Then('the consumed quantities dialog does not mark {string} as adjusted')
    def notMarkedAsAdjusted(String ingredient) {
        WebUI.verifyElementNotPresent(
            byXpath(rowXpath(ingredient) + "//span[contains(@class,'adjusted')]"), 2)
    }

    @When('I restore the recipe quantities')
    def restoreRecipeQuantities() {
        WebUI.waitForElementClickable(testObject('button_Reset consumed quantities'), 10)
        WebUI.click(testObject('button_Reset consumed quantities'))
    }

    @When('I confirm the consumed quantities')
    def confirmConsumedQuantities() {
        WebUI.waitForElementClickable(testObject('button_Confirm consumed quantities'), 10)
        WebUI.click(testObject('button_Confirm consumed quantities'))
    }

    @When('I cancel the consumed quantities')
    def cancelConsumedQuantities() {
        WebUI.waitForElementClickable(testObject('button_Cancel consumed quantities'), 10)
        WebUI.click(testObject('button_Cancel consumed quantities'))
    }

    @Then('I am still in the cooking guide')
    def stillInTheCookingGuide() {
        WebUI.verifyElementNotPresent(testObject('div_Consumed quantities dialog'), 2)
        WebUI.verifyElementVisible(testObject('div_Modo cozinha'))
    }

    @Then('the consumed quantities dialog marks the ingredients missing from the pantry')
    def marksMissingIngredients() {
        def state = WebUI.executeJavaScript(
            "return Array.prototype.map.call(document.querySelectorAll('li.ingredient-row'), function (row) {" +
            " var stock = row.querySelector('.stock');" +
            " return { missing: !!stock && stock.className.indexOf('missing') >= 0," +
            " hasInput: !!row.querySelector('input.quantity-input') };" +
            " });",
            null)

        List<Map> rows = state == null ? [] : (List<Map>) state
        List<Map> missing = rows.findAll { it.missing }

        if (missing.isEmpty()) {
            KeywordUtil.markFailedAndStop('The dialog does not mark any ingredient as missing from the pantry')
        }
        if (missing.any { it.hasInput }) {
            KeywordUtil.markFailedAndStop('An ingredient missing from the pantry still offers a quantity control')
        }
    }

    private static TestObject row(String ingredient) {
        return byXpath(rowXpath(ingredient))
    }

    private static String rowXpath(String ingredient) {
        return "//li[contains(@class,'ingredient-row')]" +
            "[.//span[contains(@class,'ingredient-name')][contains(normalize-space(.), '${ingredient}')]]"
    }

    private static TestObject quantityInput(String ingredient) {
        return byXpath(rowXpath(ingredient) + "//input[contains(@class,'quantity-input')]")
    }

    private static void clickStepButton(String ingredient, int position) {
        TestObject button = byXpath(
            rowXpath(ingredient) + "//button[contains(@class,'step-btn')][${position}]")

        WebUI.waitForElementClickable(button, 10)
        WebUI.click(button)
    }

    private static String consumedQuantity(String ingredient) {
        String name = ingredient.replace('\\', '\\\\').replace("'", "\\'")

        return (WebUI.executeJavaScript(
            "var rows = document.querySelectorAll('li.ingredient-row');" +
            " for (var i = 0; i < rows.length; i++) {" +
            "  var label = rows[i].querySelector('.ingredient-name');" +
            "  if (label && label.textContent.indexOf('" + name + "') >= 0) {" +
            "   var input = rows[i].querySelector('input.quantity-input');" +
            "   return input ? String(input.value) : '';" +
            "  }" +
            " }" +
            " return '';",
            null) ?: '').trim()
    }

    private static TestObject byXpath(String xpath) {
        TestObject object = new TestObject()

        object.addProperty('xpath', ConditionType.EQUALS, xpath)

        return object
    }

    private static TestObject testObject(String name) {
        return findTestObject('Page_SmartPantry/' + name)
    }
}
