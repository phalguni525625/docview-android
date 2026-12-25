package com.example.docview

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLaunchTest {
    @get:Rule val activityRule = ActivityScenarioRule(MainActivity::class.java)
    @get:Rule val composeRule = createComposeRule()

    @Test fun appLaunchesAndShowsBranding() {
        composeRule.onNodeWithText("DocView").assertExists()
        composeRule.onNodeWithText("Open document").assertExists()
    }
}

@RunWith(AndroidJUnit4::class)
class MainScreenEmptyStateTest {
    @get:Rule val activityRule = ActivityScenarioRule(MainActivity::class.java)
    @get:Rule val composeRule = createComposeRule()

    @Test fun emptyStateShows() {
        composeRule.onNodeWithText("No recent documents").assertExists()
        composeRule.onNodeWithText("Open document").assertExists()
    }
}
