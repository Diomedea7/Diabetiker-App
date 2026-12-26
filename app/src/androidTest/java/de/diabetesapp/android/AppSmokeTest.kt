package de.diabetesapp.android

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class AppSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun waitForCatalog() {
        compose.waitUntil(20_000) {
            compose.onAllNodesWithTag("food_search")
                .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
    }

    @Test fun bilingualSearchSortAndCategoryFilterWorkTogether() {
        waitForCatalog()
        compose.onNodeWithTag("food_search").performTextReplacement("APFEL")
        compose.onNodeWithTag("food_search").performImeAction()
        // Partial matches also include Granatapfel, Apfelsaft and Essig, Apfel.
        compose.onNodeWithTag("result_count").assertTextEquals(compose.activity.getString(R.string.results_of,6,300))
        compose.onNodeWithTag("catalog_list").performScrollToNode(hasTestTag("food_usda-171688"))
        compose.onNodeWithTag("food_usda-171688").assertExists()
        compose.onNodeWithTag("sort_button").performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.sort_gi_desc)).performClick()
        compose.onNodeWithTag("sort_button").assertTextContains(compose.activity.getString(R.string.sort_gi_desc), substring = true)
        compose.onNodeWithTag("filter_button").performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.category_vegetables)).performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.apply_filters)).performScrollTo().performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.no_results)).assertExists()
        compose.onNodeWithText(compose.activity.getString(R.string.reset_filters)).performClick()
        compose.onNodeWithTag("result_count").assertTextEquals(compose.activity.getString(R.string.results_of,300,300))
    }

    @Test fun portionChangesRecalculateGlAndInvalidPortionsAreRejected() {
        waitForCatalog()
        compose.onNodeWithTag("food_search").performTextReplacement("apple raw")
        compose.onNodeWithTag("food_usda-171688").performClick()
        compose.onNodeWithTag("portion_input").assertExists()
        compose.onNodeWithTag("portion_input").performTextReplacement("100")
        compose.onNodeWithTag("detail_gl").performScrollTo().assertTextContains("4", substring = true)
        compose.onNodeWithTag("portion_input").performScrollTo().performTextReplacement("200")
        compose.onNodeWithTag("detail_gl").performScrollTo().assertTextContains("8", substring = true)
        compose.onNodeWithTag("portion_input").performScrollTo().performTextReplacement("0")
        compose.onNodeWithText(compose.activity.getString(R.string.portion_invalid)).assertExists()
    }

    @Test fun additionalGiShowsTheCorrectStudyAndLicence() {
        waitForCatalog()
        compose.onNodeWithTag("food_search").performTextReplacement("lychee")
        compose.onNodeWithTag("food_search").performImeAction()
        compose.onNodeWithTag("catalog_list").performScrollToNode(hasTestTag("food_usda-169086"))
        compose.onNodeWithTag("food_usda-169086").performClick()
        compose.onNodeWithText("Chen et al. (2011)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("CC BY (version unspecified)").assertExists()
        compose.onAllNodesWithText("Peach PCOS · CC BY 4.0").assertCountEquals(0)
        compose.onNodeWithText(compose.activity.getString(R.string.gi_match_details)).performScrollTo().assertIsDisplayed()
    }
}
