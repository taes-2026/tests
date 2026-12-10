package steps

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import org.openqa.selenium.By
import org.openqa.selenium.WebElement

/**
 * SMAR-50 - number of times a recipe was prepared.
 *
 * Finishing the cook mode calls recordPreparation(); the recipe details then
 * show "Preparada N vez(es)" with the last preparation date, the recipe card in
 * the results shows "Nx preparada" and the saved recipes card shows
 * "Preparada N vezes". The count is stored in localStorage, so it survives a
 * page reload.
 */
class CheckTimesPrepared {

    private static String recipeTitle = ''

    @Given('the recipe catalogue has the Roasted Broccoli recipe')
    def seedRecipeCatalogue() {
        String resultsJson = '''[
  {
    "id": 658509,
    "title": "Roasted Broccoli with Lemon and Garlic",
    "image": "https://img.spoonacular.com/recipes/658509-312x231.jpg",
    "imageType": "jpg",
    "usedIngredients": [
      { "id": 1, "name": "broccoli", "original": "1 head broccoli" }
    ],
    "missedIngredients": [
      { "id": 2, "name": "lemon", "original": "1 lemon" },
      { "id": 3, "name": "garlic", "original": "2 cloves garlic" },
      { "id": 4, "name": "olive oil", "original": "2 tbsp olive oil" },
      { "id": 5, "name": "salt", "original": "1 tsp salt" },
      { "id": 6, "name": "pepper", "original": "1/2 tsp pepper" }
    ],
    "usedIngredientCount": 1,
    "missedIngredientCount": 5
  }
]'''
        String recipeJson = '''{
  "id": 658509,
  "title": "Roasted Broccoli with Lemon and Garlic",
  "image": "https://img.spoonacular.com/recipes/658509-312x231.jpg",
  "imageType": "jpg",
  "servings": 4,
  "readyInMinutes": 30,
  "preparationMinutes": 10,
  "cookingMinutes": 20,
  "healthScore": 80,
  "pricePerServing": 150,
  "sourceName": "Test kitchen",
  "sourceUrl": "https://example.com/roasted-broccoli",
  "creditsText": "Test kitchen",
  "summary": "Roasted broccoli with lemon and garlic.",
  "instructions": "Roast the broccoli and finish with lemon and garlic.",
  "cuisines": [],
  "dishTypes": ["side dish"],
  "diets": ["vegetarian", "vegan", "gluten free", "dairy free"],
  "vegetarian": true,
  "vegan": true,
  "glutenFree": true,
  "dairyFree": true,
  "veryHealthy": true,
  "cheap": true,
  "veryPopular": false,
  "extendedIngredients": [
    { "id": 1, "name": "broccoli", "original": "1 head broccoli", "amount": 1, "unit": "head", "image": "" },
    { "id": 2, "name": "lemon", "original": "1 lemon", "amount": 1, "unit": "", "image": "" },
    { "id": 3, "name": "garlic", "original": "2 cloves garlic", "amount": 2, "unit": "cloves", "image": "" },
    { "id": 4, "name": "olive oil", "original": "2 tbsp olive oil", "amount": 2, "unit": "tbsp", "image": "" },
    { "id": 5, "name": "salt", "original": "1 tsp salt", "amount": 1, "unit": "tsp", "image": "" },
    { "id": 6, "name": "pepper", "original": "1/2 tsp pepper", "amount": 0.5, "unit": "tsp", "image": "" }
  ],
  "analyzedInstructions": [
    {
      "name": "",
      "steps": [
        { "number": 1, "step": "Preheat the oven to 200 C." },
        { "number": 2, "step": "Toss the broccoli with olive oil, salt and pepper." },
        { "number": 3, "step": "Roast for 20 minutes." },
        { "number": 4, "step": "Add the lemon and garlic before serving." }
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
                const keys = [
                    'addRecipeInformation=true&fillIngredients=true&number=20',
                    'addRecipeInformation=true&fillIngredients=true&number=20&query=Roasted+Broccoli'
                ];
                const cache = {};
                keys.forEach(function (key) {
                    cache[key] = { fetchedAt: fetchedAt, results: results };
                });
                localStorage.setItem('smartpantry:recipeSearchCache', JSON.stringify(cache));
                localStorage.setItem('smartpantry:cachedRecipes', JSON.stringify({ '658509': recipe }));
            })();
        """, null)
    }

    @When('I remember the recipe title')
    def rememberRecipeTitle() {
        WebUI.waitForElementVisible(testObject('div_Detalhe da receita'), 15)

        recipeTitle = (WebUI.getAttribute(testObject('div_Detalhe da receita'), 'aria-label') ?: '').trim()
        if (!recipeTitle) {
            KeywordUtil.markFailedAndStop('The recipe details do not expose the recipe title')
        }
    }

    @Then('the recipe has not been prepared yet')
    def recipeHasNotBeenPreparedYet() {
        WebUI.waitForElementVisible(testObject('div_Preparation card'), 15)

        String label = normalized(WebUI.getText(testObject('strong_Preparation label')))
        if (label != 'Not prepared yet') {
            KeywordUtil.markFailedAndStop('The preparation card reads ' + label)
        }

        String count = WebUI.getText(testObject('div_Preparation count')).trim()
        if (count != '0') {
            KeywordUtil.markFailedAndStop('The preparation count reads ' + count + ', expected 0')
        }

        String hint = WebUI.getText(testObject('span_Preparation last')).trim()
        if (!hint.contains('Finish cook mode')) {
            KeywordUtil.markFailedAndStop('The empty preparation card reads ' + hint)
        }
    }

    @When('I close the cooking guide')
    def closeCookingGuide() {
        WebUI.waitForElementClickable(testObject('button_Agora nao'), 10)
        WebUI.click(testObject('button_Agora nao'))
        WebUI.waitForElementNotPresent(testObject('div_Modo cozinha'), 10)
        WebUI.waitForElementVisible(testObject('div_Detalhe da receita'), 10)
        WebUI.waitForElementVisible(testObject('div_Preparation card'), 10)
    }

    @Then('I see the first preparation confirmation')
    def seeFirstPreparationConfirmation() {
        WebUI.waitForElementVisible(testObject('p_Preparation note'), 10)

        String note = normalized(WebUI.getText(testObject('p_Preparation note')))
        if (note != "This is the first time you've prepared this recipe.") {
            KeywordUtil.markFailedAndStop('The first preparation confirmation reads ' + note)
        }
    }

    @Then('I see the second preparation confirmation')
    def seeSecondPreparationConfirmation() {
        WebUI.waitForElementVisible(testObject('p_Preparation note'), 10)

        String note = normalized(WebUI.getText(testObject('p_Preparation note')))
        if (note != "You've prepared this recipe 2 times.") {
            KeywordUtil.markFailedAndStop('The second preparation confirmation reads ' + note)
        }
    }

    @Then('the recipe details show {string}')
    def recipeDetailsShow(String expected) {
        WebUI.waitForElementVisible(testObject('div_Preparation card'), 10)

        String label = normalized(WebUI.getText(testObject('strong_Preparation label')))
        if (label != expected) {
            KeywordUtil.markFailedAndStop('The recipe details show "' + label + '", expected "' + expected + '"')
        }
    }

    @Then('the recipe last preparation date is shown')
    def lastPreparationDateIsShown() {
        String text = normalized(WebUI.getText(testObject('span_Preparation last')))
        if (!text.startsWith('Last prepared:')) {
            KeywordUtil.markFailedAndStop('The preparation card does not show the last preparation date: ' + text)
        }
        if (!(text ==~ /Last prepared: \d{1,2} \p{L}+ \d{4}/)) {
            KeywordUtil.markFailedAndStop('The last preparation date reads ' + text)
        }
    }

    @Then('the recipe card shows {string}')
    def recipeCardShows(String expected) {
        List<WebElement> cards = WebUI.findWebElements(recipeCard(), 15)
        if (cards == null || cards.isEmpty()) {
            KeywordUtil.markFailedAndStop('The recipe card ' + recipeTitle + ' is not visible')
        }

        WebElement card = cards.get(0)
        List<WebElement> badges = card.findElements(By.cssSelector('.stat-badge.prepared'))
        if (badges.isEmpty()) {
            KeywordUtil.markFailedAndStop('The recipe card ' + recipeTitle + ' does not show a preparation badge')
        }

        String badge = normalized(badges.get(0).getText())
        if (badge != expected) {
            KeywordUtil.markFailedAndStop('The recipe card shows "' + badge + '", expected "' + expected + '"')
        }
    }

    @When('I search for the remembered recipe')
    def searchForRememberedRecipe() {
        WebUI.waitForElementVisible(testObject('input_Pesquisar receitas (ex_ pasta)'), 15)
        WebUI.setText(testObject('input_Pesquisar receitas (ex_ pasta)'), recipeTitle)
        WebUI.waitForElementClickable(testObject('button_Pesquisar receitas'), 20)
        WebUI.click(testObject('button_Pesquisar receitas'))

        WebUI.delay(1)
        WebUI.waitForElementNotPresent(testObject('p_Loading recipes'), 30)
        WebUI.waitForElementVisible(testObject('div_Recipe cards'), 30)
    }

    @When('I open the remembered recipe in the results')
    def openRememberedRecipe() {
        WebUI.waitForElementClickable(recipeCard(), 20)
        WebUI.click(recipeCard())
        WebUI.waitForElementVisible(testObject('div_Preparation card'), 15)
    }

    @Then('the saved recipe shows {string}')
    def savedRecipeShows(String expected) {
        WebUI.waitForElementVisible(testObject('h2_Receitas guardadas'), 15)

        List<WebElement> cards = WebUI.findWebElements(recipeCard(), 15)
        if (cards == null || cards.isEmpty()) {
            KeywordUtil.markFailedAndStop('The saved recipe card ' + recipeTitle + ' is not visible')
        }

        WebElement card = cards.get(0)
        List<WebElement> badges = card.findElements(By.cssSelector('.prep-badge'))
        if (badges.isEmpty()) {
            KeywordUtil.markFailedAndStop('The saved recipe ' + recipeTitle + ' does not show its preparation count')
        }

        String badge = normalized(badges.get(0).getText())
        if (badge != expected) {
            KeywordUtil.markFailedAndStop('The saved recipe shows "' + badge + '", expected "' + expected + '"')
        }
    }

    private static TestObject testObject(String name) {
        return findTestObject('Page_SmartPantry/' + name)
    }

    private static TestObject recipeCard() {
        return findTestObject('Page_SmartPantry/recipe_card_by_title', [('title'): recipeTitle])
    }

    private static String normalized(String text) {
        return (text ?: '').replaceAll('\\s+', ' ').trim()
    }
}
