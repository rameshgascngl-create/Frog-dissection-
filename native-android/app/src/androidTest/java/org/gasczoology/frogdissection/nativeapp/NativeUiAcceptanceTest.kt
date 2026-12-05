package org.gasczoology.frogdissection.nativeapp

import android.app.Instrumentation
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.PatternMatcher
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.semantics.SemanticsActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeUiAcceptanceTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test fun privacyPolicyIsAccessibleFromEveryTab() {
        composeRule.onNodeWithText("தமிழ்").performClick()
        for (tab in listOf("Dissection", "Quiz", "Glossary")) {
            composeRule.onNodeWithText(tab).performClick()
            composeRule.onNodeWithText("Info").performClick()
            composeRule.onNodeWithText("Privacy Policy").performClick()
            composeRule.onNodeWithText("Open Privacy Policy in Browser").assertExists()
            composeRule.onNodeWithText("rameshgascngl@gmail.com", substring = true).assertExists()
            composeRule.onNodeWithText("Close").performClick()
            composeRule.onNodeWithText("Close").performClick()
        }
        composeRule.onNodeWithText("EN").performClick()
        composeRule.onNodeWithText("தகவல்").performClick()
        composeRule.onNodeWithText("தனியுரிமைக் கொள்கை").performClick()
        composeRule.onNodeWithText("தனியுரிமைக் கொள்கையை உலாவியில் திறக்கவும்").assertExists()
        composeRule.onNodeWithText("மூடு").performClick()
    }

    @Test fun privacyBrowserButtonDispatchesCanonicalBrowsableHttpsUri() {
        val uri = Uri.parse("https://rameshgascngl-create.github.io/Frog-dissection-/privacy-policy.html")
        val filter = IntentFilter(Intent.ACTION_VIEW).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addDataScheme("https")
            addDataAuthority(requireNotNull(uri.host), null)
            addDataPath(requireNotNull(uri.path), PatternMatcher.PATTERN_LITERAL)
        }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val monitor = instrumentation.addMonitor(filter, Instrumentation.ActivityResult(0, null), true)
        try {
            composeRule.onNodeWithText("தமிழ்").performClick()
            composeRule.onNodeWithText("Info").performClick()
            composeRule.onNodeWithText("Privacy Policy").performClick()
            composeRule.onNodeWithText("Open Privacy Policy in Browser").performScrollTo().performClick()
            composeRule.runOnIdle { assertEquals(1, monitor.hits) }
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }

    @Test fun dissectionQuizAndGlossaryNavigateWithoutWebView() {
        composeRule.onNodeWithText("Anatomical plates").assertExists()
        composeRule.onNodeWithText("Quiz").performClick()
        composeRule.onNodeWithText("Practical assessment").assertExists()
        composeRule.onNodeWithText("Glossary").performClick()
        composeRule.onNodeWithText("Anatomical glossary").assertExists()
        composeRule.onNodeWithText("Dissection").performClick()
        composeRule.onNodeWithText("Anatomical plates").assertExists()
    }

    @Test fun photographExposesNamedOrgansToAccessibilityServices() {
        val image = composeRule.onNode(
            hasContentDescription("Frog anatomical photograph:", substring = true)
        )
        image.assertExists()
        val actions = image.fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertTrue("Liver must have an independent accessibility action",
            actions.any { it.label.contains("Liver", ignoreCase = true) })
        assertTrue("Stomach must have an independent accessibility action",
            actions.any { it.label.contains("Stomach", ignoreCase = true) })
    }

    @Test fun calibratedPhotoCanBeAdjustedWithoutPixelPerfectTouch() {
        val dissection = composeRule.onNodeWithTag("Dissection content")
        dissection.performScrollToNode(hasText("Calibrate pin"))
        composeRule.onNodeWithText("Calibrate pin").performClick()

        dissection.performScrollToNode(hasTestTag("Pin adjustment directions"))
        val directions = composeRule.onNodeWithTag("Pin adjustment directions")
        for (label in listOf("Move right", "Move up")) {
            directions.performScrollToNode(hasText(label))
            composeRule.onNodeWithText(label).performScrollTo().performClick()
        }
    }

    @Test fun allFiveAnatomicalLayersHaveNativeSelection() {
        composeRule.onNodeWithText("Anatomical plates").assertExists()
        composeRule.onNodeWithText("4", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("Layer 4 · Circulatory System").assertExists()
        composeRule.onNodeWithText("5", useUnmergedTree = true).performClick()
        composeRule.onNodeWithText("Male specimen").assertExists()
        composeRule.onNodeWithText("Female specimen").performClick()
        composeRule.onNodeWithText("Layer 5 · Urogenital & Nervous").assertExists()
    }
}
