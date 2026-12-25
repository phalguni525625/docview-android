package com.example.docview

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InvalidDocumentTest {
    @get:Rule val activityRule = ActivityScenarioRule(MainActivity::class.java)
    @get:Rule val composeRule = createComposeRule()

    @Before fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("docview_prefs", Context.MODE_PRIVATE).edit().remove("recents").apply()
        val doc = com.example.docview.model.RecentDocument("file:///nonexistent-doc.pdf", "missing.pdf", System.currentTimeMillis(), null, null)
        context.getSharedPreferences("docview_prefs", Context.MODE_PRIVATE).edit()
            .putString("recents", com.example.docview.model.RecentDocuments.save(listOf(doc))).apply()
    }

    @Test fun inaccessibleDocumentShowsRecoverableError() {
        composeRule.onNodeWithText("missing.pdf").assertExists()
        composeRule.onNodeWithText("missing.pdf").performClick()
        composeRule.onNodeWithText("Permission revoked").assertExists()
    }
}
