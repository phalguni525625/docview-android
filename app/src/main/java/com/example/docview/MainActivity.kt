package com.example.docview

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.setContent
import com.example.docview.ui.DocumentApp
import com.example.docview.ui.DocViewTheme
import com.example.docview.viewmodel.DocumentListViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: DocumentListViewModel = DocumentListViewModel(application)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DocViewTheme {
                DocumentApp(viewModel)
            }
        }
    }
}
