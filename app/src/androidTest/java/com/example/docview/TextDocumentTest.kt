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
class TextDocumentTest {
    @get:Rule val activityRule = ActivityScenarioRule(MainActivity::class.java)
    @get:Rule val composeRule = createComposeRule()

    @Before fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("docview_prefs", Context.MODE_PRIVATE).edit().remove("recents").apply()
        val file = java.io.File(context.externalCacheDir, "notes.txt")
        java.io.FileOutputStream(file).use { it.write("Hello DocView — UTF-8: café".toByteArray(Charsets.UTF_8)) }
        val uri = androidx.core.content.FileProvider.getUriForFile(context, "com.example.docview.provider", file)
        context.grantUriPermission(context.packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val doc = com.example.docview.model.RecentDocument(uri.toString(), "notes.txt", System.currentTimeMillis(), "text/plain", file.length())
        context.getSharedPreferences("docview_prefs", Context.MODE_PRIVATE).edit()
            .putString("recents", com.example.docview.model.RecentDocuments.save(listOf(doc))).apply()
    }

    @Test fun textDocumentDisplaysContent() {
        composeRule.onNodeWithText("notes.txt").assertExists()
        composeRule.onNodeWithText("notes.txt").performClick()
        composeRule.waitUntil { composeRule.onNodeWithText("Hello DocView — UTF-8: café").exists }
    }
}
