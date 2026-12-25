package com.example.docview

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfWriter
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PdfRenderingTest {
    @get:Rule val activityRule = ActivityScenarioRule(MainActivity::class.java)
    @get:Rule val composeRule = createComposeRule()

    @Before
    @Throws(Exception::class)
    fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("docview_prefs", Context.MODE_PRIVATE).edit().remove("recents").apply()
        val file = createTestPdf(context)
        val uri = FileProvider.getUriForFile(context, "com.example.docview.provider", file)
        context.grantUriPermission(context.packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val doc = com.example.docview.model.RecentDocument(uri.toString(), "test.pdf", System.currentTimeMillis(), "application/pdf", file.length())
        context.getSharedPreferences("docview_prefs", Context.MODE_PRIVATE).edit()
            .putString("recents", com.example.docview.model.RecentDocuments.save(listOf(doc))).apply()
    }

    @Test
    @RequiresApi(Build.VERSION_CODES.R)
    fun rendersMultiPagePdfAndNavigates() {
        composeRule.onNodeWithText("test.pdf").assertExists()
        composeRule.onNodeWithText("test.pdf").performClick()
        composeRule.waitUntil { composeRule.onNodeWithText("Page 1 of 3").exists }
        composeRule.onNodeWithContentDescription("Next page").performClick()
        composeRule.waitUntil { composeRule.onNodeWithText("Page 2 of 3").exists }
        composeRule.onNodeWithContentDescription("Previous page").performClick()
        composeRule.waitUntil { composeRule.onNodeWithText("Page 1 of 3").exists }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun createTestPdf(context: Context): File {
        val file = File(context.externalCacheDir, "test.pdf")
        val stream = FileOutputStream(file)
        val writer = PdfWriter(stream)
        val document = PdfDocument(writer)
        repeat(3) { index ->
            val page = document.startPage(PdfDocument.PageInfo.Builder(300, 400, index + 1).build())
            val canvas = page.canvas
            val paint = android.graphics.Paint()
            canvas.drawText("Page ${index + 1}", 50f, 50f, paint)
            document.finishPage(page)
        }
        document.close()
        return file
    }
}
