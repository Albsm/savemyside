package com.savemyside.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.savemyside.ui.navigation.NavGraph
import com.savemyside.ui.navigation.Screen
import com.savemyside.ui.screens.privacy.DisguiseCalendarScreen
import com.savemyside.ui.theme.SideTheme

@Composable
fun AppRoot(
    viewModel: AppRootViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.relockDisguiseIfEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    SideTheme(
        dayPalette = state.dayThemePalette,
        themeMode = state.themeMode
    ) {
        when {
            state.loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                )
            }
            state.disguised -> {
                DisguiseCalendarScreen(
                    records = state.allRecords,
                    onUnlock = viewModel::unlockDisguise
                )
            }
            state.lockEnabled -> NavGraph(startDestination = Screen.Lock.route)
            else -> NavGraph(startDestination = Screen.Journal.route)
        }
    }
}
