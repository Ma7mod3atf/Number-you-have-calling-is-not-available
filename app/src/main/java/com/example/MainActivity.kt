package com.example

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CallActionHelper
import com.example.ui.MainScreen
import com.example.ui.MainViewModel
import com.example.ui.theme.GherMotahTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val lifecycleOwner = LocalLifecycleOwner.current

            // Refresh tracked state whenever returning from dialer or home screen widget
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshFromStorage()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val callPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { granted ->
                if (granted) {
                    viewModel.setDirectCallEnabled(true)
                } else {
                    viewModel.setDirectCallEnabled(false)
                    Toast.makeText(
                        context,
                        context.getString(R.string.toast_permission_denied),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }

            GherMotahTheme {
                // Force clean RTL direction for natural Egyptian Arabic layout
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MainScreen(
                        uiState = uiState,
                        onToggleService = viewModel::toggleService,
                        onActivate = viewModel::activateService,
                        onCancel = viewModel::cancelService,
                        onCheckStatus = viewModel::checkStatus,
                        onSelectCarrier = viewModel::selectCarrier,
                        onSelectCode = viewModel::selectCode,
                        onCopyCode = viewModel::copyCode,
                        onRemoveCustomCode = viewModel::removeCustomCode,
                        onOpenCustomDialog = { viewModel.setShowCustomCodeDialog(true) },
                        onDismissCustomDialog = { viewModel.setShowCustomCodeDialog(false) },
                        onSaveCustomCode = viewModel::addCustomCode,
                        onToggleDirectCall = { enable ->
                            if (enable && !CallActionHelper.hasCallPermission(context)) {
                                callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                            } else {
                                viewModel.setDirectCallEnabled(enable)
                            }
                        },
                        onSelectCancelMode = viewModel::setCancelMode,
                        onOpenInfoSheet = { viewModel.setShowInfoSheet(true) },
                        onDismissInfoSheet = { viewModel.setShowInfoSheet(false) },
                    )
                }
            }
        }
    }
}
