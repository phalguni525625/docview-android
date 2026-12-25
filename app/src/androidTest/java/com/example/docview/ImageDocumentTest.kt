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
class ImageDocumentTest {
    @get:Rule val activityRule = ActivityScenarioRule(MainActivity::class.java)
    @get:Rule val composeRule = createComposeRule()

    @Before fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("docview_prefs", Context.MODE_PRIVATE).edit().remove("recents").apply()
        val file = java.io.File(context.externalCacheDir, "photo.png")
        val bitmap = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(bitmap).drawColor(android.graphics.Color.BLUE)
        java.io.FileOutputStream(file).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        val uri = androidx.core.content.FileProvider.getUriForFile(context, "com.example.docview.provider", file)
        context.grantUriPermission(context.packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val doc = com.example.docview.model.RecentDocument(uri.toString(), "photo.png", System.currentTimeMillis(), "image/png", file.length())
        context.getSharedPreferences("docview_prefs", Context.MODE_PRIVATE).edit()
            .putString("recents", com.example.docview.model.RecentDocuments.save(listOf(doc))).apply()
    }

    @Test fun imageDocumentLoadsWithoutError() {
        composeRule.onNodeWithText("photo.png").assertExists()
        composeRule.onNodeWithText("photo.png").performClick()
        composeRule.waitUntil { composeRule.onNodeWithContentDescription("Document image").exists }
        composeRule.onNodeWithText("Couldn't open document").assertDoesNotExist()
    }
}
