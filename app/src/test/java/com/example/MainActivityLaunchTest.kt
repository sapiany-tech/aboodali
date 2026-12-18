package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityLaunchTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun mainActivityLaunchesAndSwitchesTabsAndLanguageWithoutCrashing() {
    composeRule.waitForIdle()

    // Navigate to System Info
    composeRule.onNodeWithTag("nav_tab_system").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("sys_refresh_button").assertIsDisplayed()

    // Navigate to About Us, scroll to Developer Profile card, and verify text
    composeRule.onNodeWithTag("nav_tab_about").performClick()
    composeRule.waitForIdle()
    composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(1)
    composeRule.waitForIdle()
    composeRule.onNodeWithText("عبدالمجيد الصبياني").assertIsDisplayed()

    // Navigate back to Network Mode
    composeRule.onNodeWithTag("nav_tab_network").performClick()
    composeRule.waitForIdle()
    composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("mode_card_11"))
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("mode_card_11").assertIsDisplayed()

    // Tap mode card (launches fallback menu or dialer without crashing)
    composeRule.onNodeWithTag("mode_card_11").performClick()
    composeRule.waitForIdle()

    // Toggle AR <-> EN and verify app stays alive and switches text cleanly
    composeRule.onNodeWithTag("language_toggle_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("language_toggle_button").assertIsDisplayed()
  }
}
