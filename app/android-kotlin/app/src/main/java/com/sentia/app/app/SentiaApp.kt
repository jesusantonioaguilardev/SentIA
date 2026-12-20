package com.sentia.app.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sentia.app.core.routing.Routes
import com.sentia.app.features.chat.presentation.ChatScreen
import com.sentia.app.features.safety.presentation.HelpScreen
import com.sentia.app.features.status.presentation.StatusScreen
import com.sentia.app.shared.layout.ProvideWindowSize

/** Raíz de navegación. Los guards de auth y consentimiento llegan en la Etapa 1. */
@Composable
fun SentiaApp() {
    val navController = rememberNavController()
    // Toda pantalla lee su clase de tamaño de aquí (docs/04 §Responsive).
    ProvideWindowSize {
        NavHost(navController = navController, startDestination = Routes.STATUS) {
            composable(Routes.STATUS) { StatusScreen(onOpenChat = { navController.navigate(Routes.CHAT) }) }
            composable(Routes.CHAT) { ChatScreen(onHelp = { navController.navigate(Routes.HELP) }) }
            composable(Routes.HELP) { HelpScreen(onBack = { navController.popBackStack() }) }
        }
    }
}
