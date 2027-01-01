package com.example.recoverylogger.android

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.FirebaseApp
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/** Launches the real app and drives it from the first question to the entry history. */
@RunWith(AndroidJUnit4::class)
class QuestionnaireFlowTest {

    // Android runs Firebase's init provider before the app starts; Robolectric doesn't, so do it here.
    @get:Rule(order = 0)
    val firebase = object : ExternalResource() {
        override fun before() {
            FirebaseApp.initializeApp(ApplicationProvider.getApplicationContext<Application>())
        }
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private fun tap(text: String) = compose.onNodeWithText(text).performClick()

    private fun waitFor(text: String) = compose.waitUntil(timeoutMillis = 10_000) {
        compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun patientCanAnswerSubmitAndSeeTheEntry() {
        compose.onNodeWithText("Question 1 of 7").assertIsDisplayed()
        compose.onNodeWithText("1 = none, 10 = worst").assertIsDisplayed()
        compose.onNodeWithText("Next").assertIsNotEnabled()
        tap("1")
        compose.onNodeWithText("Next").assertIsEnabled()
        tap("Next")

        compose.onNodeWithText("Difficulty swallowing?").assertIsDisplayed()
        tap("Yes")
        tap("Next")
        compose.onNodeWithText("Question 3 of 8").assertIsDisplayed()
        tap("6")
        tap("Next")
        tap("No")
        tap("Next")
        tap("Mild")
        tap("Next")
        tap("Next")
        tap("Next")
        compose.onNodeWithText("Question 8 of 8").assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextInput("Sore throat")
        tap("Submit")

        waitFor("Entry Submitted")
        compose.onNodeWithText("Sore throat").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Done").performScrollTo().performClick()

        waitFor("View All Entries")
        tap("View All Entries")
        waitFor("1 / 10")
    }

    @Test
    fun answersSurviveTheActivityBeingRecreated() {
        tap("4")
        tap("Next")
        compose.activityRule.scenario.recreate()

        compose.onNodeWithText("Question 2 of 7").assertIsDisplayed()
        tap("Back")
        compose.onNodeWithText("4").assertIsSelected()
    }

    @Test
    fun systemBackReturnsToThePreviousQuestion() {
        tap("4")
        tap("Next")
        compose.onNodeWithText("Question 2 of 7").assertIsDisplayed()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        compose.onNodeWithText("Question 1 of 7").assertIsDisplayed()
    }
}
