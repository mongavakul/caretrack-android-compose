package com.caretrack.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import com.caretrack.app.core.database.DatabaseSeeder
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class CareTrackUiTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Inject
    lateinit var databaseSeeder: DatabaseSeeder

    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun setup() {
        hiltRule.inject()
        runBlocking {
            databaseSeeder.seedIfNeeded()
        }
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        runCatching { composeRule.waitForIdle() }
        scenario?.close()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun dashboardRendersSummaryAndVitalsCards() {
        waitForText("Health Summary")
        composeRule.onNodeWithText("Health Summary").assertIsDisplayed()
        composeRule.onNodeWithText("Vitals Overview").assertIsDisplayed()
        composeRule.onNodeWithTag("metric_card_HEART_RATE").assertIsDisplayed()
        composeRule.onNodeWithTag("metric_card_BLOOD_PRESSURE").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationSwitchesBetweenAllFiveTabs() {
        waitForText("Health Summary")

        composeRule.onNodeWithTag("nav_metrics").performClick()
        waitForText("Health Metrics")
        composeRule.onNodeWithText("Health Metrics").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_activity").performClick()
        waitForText("Weekly Steps")
        composeRule.onNodeWithText("Weekly Steps").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_reminders").performClick()
        composeRule.onNodeWithTag("add_reminder_fab").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_profile").performClick()
        waitForText("Profile & Settings")
        composeRule.onNodeWithText("Profile & Settings").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_home").performClick()
        waitForText("Health Summary")
        composeRule.onNodeWithText("Health Summary").assertIsDisplayed()
    }

    @Test
    fun addHealthReadingFlowSavesNewMeasurement() {
        waitForText("Health Summary")

        composeRule.onNodeWithTag("quick_action_log").performClick()
        composeRule.onNodeWithTag("input_primary_reading").performTextInput("79")
        composeRule.onNodeWithTag("save_reading_button").performClick()

        waitForText("79 bpm")
        composeRule.onNodeWithText("79 bpm").assertIsDisplayed()
    }

    @Test
    fun addReminderFlowCreatesNewUpcomingReminder() {
        waitForText("Health Summary")

        composeRule.onNodeWithTag("nav_reminders").performClick()
        composeRule.onNodeWithTag("add_reminder_fab").performClick()
        composeRule.onNodeWithTag("reminder_title_input").performTextInput("Hydrate 500ml")
        composeRule.onNodeWithTag("save_reminder_button").performClick()

        waitForText("Hydrate 500ml")
        composeRule.onNodeWithText("Hydrate 500ml").assertIsDisplayed()
    }
}
