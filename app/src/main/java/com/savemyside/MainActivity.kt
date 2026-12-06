package com.savemyside

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.savemyside.ui.AppRoot
import com.savemyside.ui.theme.BackgroundDarkArgb
import com.savemyside.ui.theme.BackgroundLightArgb
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = BackgroundLightArgb,
                darkScrim = BackgroundDarkArgb
            )
        )
        setContent {
            AppRoot()
        }
    }
}
