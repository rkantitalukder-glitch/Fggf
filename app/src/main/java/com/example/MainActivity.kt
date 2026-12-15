package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ChaquopyInstagramBridge
import com.example.data.CookiePreferencesRepository
import com.example.ui.CookieEditorScreen
import com.example.ui.CookieEditorViewModel
import com.example.ui.theme.CookieEditorProTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CookieEditorViewModel by viewModels {
        CookieEditorViewModel.Factory(
            bridge = ChaquopyInstagramBridge(applicationContext),
            preferencesStore = CookiePreferencesRepository(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            CookieEditorProTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                CookieEditorScreen(
                    uiState = uiState,
                    onCookieChanged = viewModel::onCookieInputChanged,
                    onLoadCookieClick = viewModel::loadCookie,
                    onClearCookieClick = viewModel::clearCookie,
                    onRemovePhotoClick = viewModel::removeProfilePhoto,
                    onFirstNameChanged = viewModel::onNewFirstNameChanged,
                    onUsernameChanged = viewModel::onNewUsernameChanged,
                    onConfirmChangesClick = viewModel::confirmChanges,
                    onLiveCheckClick = viewModel::liveCheck,
                    onDismissError = viewModel::dismissError
                )
            }
        }
    }
}
