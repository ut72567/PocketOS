package com.pocketos.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketos.app.core.designsystem.PocketOSTheme
import com.pocketos.app.core.notification.NotificationHelper
import com.pocketos.app.domain.model.UserPreferences
import com.pocketos.app.domain.repository.PreferencesRepository
import com.pocketos.app.ui.navigation.PocketNavHost
import com.pocketos.app.ui.navigation.PocketRoutes
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var preferencesRepository: PreferencesRepository

    private var pendingDeepLinkRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractDeepLink(intent)

        setContent {
            val prefs by preferencesRepository.observePreferences()
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            PocketOSTheme(themeMode = prefs.themeMode) {
                PocketNavHost(
                    pendingDeepLinkRoute = pendingDeepLinkRoute,
                    onDeepLinkHandled = { pendingDeepLinkRoute = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractDeepLink(intent)
    }

    private fun extractDeepLink(intent: Intent?) {
        val route = intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_ROUTE)
        if (route == NotificationHelper.ROUTE_REMINDERS) {
            pendingDeepLinkRoute = PocketRoutes.REMINDERS
        }
    }
}
