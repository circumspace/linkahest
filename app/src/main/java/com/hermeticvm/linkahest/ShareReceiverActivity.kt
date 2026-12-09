package com.hermeticvm.linkahest

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hermeticvm.linkahest.ui.screens.TransformationScreen
import com.hermeticvm.linkahest.ui.screens.TransformationViewModel
import com.hermeticvm.linkahest.ui.theme.LinkahestTheme

class ShareReceiverActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val sharedText = intent
            ?.takeIf { it.action == Intent.ACTION_SEND && it.type == "text/plain" }
            ?.getStringExtra(Intent.EXTRA_TEXT)

        if (sharedText == null) {
            finish()
            return
        }

        val application = application as LinkahestApplication
        setContent {
            val settings by application.settingsRepository.userSettings
                .collectAsStateWithLifecycle(initialValue = null)

            LinkahestTheme(settings) {
                val viewModel: TransformationViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T =
                            TransformationViewModel(
                                application.transformLinkUseCase,
                                application.settingsRepository.userSettings
                            ) as T
                    }
                )
                TransformationScreen(
                    originalUrl = sharedText,
                    viewModel = viewModel,
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}
