package com.example.docview

import android.net.Uri
import com.example.docview.model.DocumentType
import com.example.docview.model.DocumentType.Kind
import org.junit.Assert.assertEquals
import org.junit.Test

class DocumentTypeTest {
    @Test fun pdfByExtension() {
        assertEquals(Kind.PDF, DocumentType.detect(Uri.parse("file:///sdcard/report.pdf")).kind)
    }

    @Test fun pdfUpperCaseExtension() {
        assertEquals(Kind.PDF, DocumentType.detect(Uri.parse("file:///sdcard/report.PDF")).kind)
    }

    @Test fun textByExtension() {
        assertEquals(Kind.TEXT, DocumentType.detect(Uri.parse("file:///sdcard/notes.txt")).kind)
    }

    @Test fun markdownByExtension() {
        assertEquals(Kind.MARKDOWN, DocumentType.detect(Uri.parse("file:///sdcard/readme.md")).kind)
    }

    @Test fun imageByExtension() {
        assertEquals(Kind.IMAGE, DocumentType.detect(Uri.parse("file:///sdcard/photo.webp")).kind)
    }

    @Test fun officeByExtension() {
        assertEquals(Kind.OFFICE, DocumentType.detect(Uri.parse("file:///sdcard/sheet.xlsx")).kind)
    }

    @Test fun unknownByExtension() {
        assertEquals(Kind.UNSUPPORTED, DocumentType.detect(Uri.parse("file:///sdcard/file.xyz")).kind)
    }

    @Test fun noExtensionIsUnknown() {
        assertEquals(Kind.UNSUPPORTED, DocumentType.detect(Uri.parse("file:///sdcard/README")).kind)
    }

    @Test fun pdfDisplayName() {
        assertEquals("PDF document", DocumentType.detect(Uri.parse("file:///a.pdf")).displayName)
    }

    @Test fun markdownDisplayName() {
        assertEquals("Markdown document", DocumentType.detect(Uri.parse("file:///a.md")).displayName)
    }
}
