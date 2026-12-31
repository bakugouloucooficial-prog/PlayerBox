package com.playerbox.app

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.playerbox.app.navigation.MobileNavigation
import com.playerbox.app.navigation.TvNavigation
import com.playerbox.ui.mobile.PlayerBoxMobileTheme
import com.playerbox.ui.tv.PlayerBoxTvTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val isTv = resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK ==
            Configuration.UI_MODE_TYPE_TELEVISION

        setContent {
            if (isTv) {
                PlayerBoxTvTheme { TvNavigation() }
            } else {
                PlayerBoxMobileTheme { MobileNavigation() }
            }
        }
    }
}
