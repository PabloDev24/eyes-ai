package org.utl.idgs901.eyes_ai.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.utl.idgs901.eyes_ai.presentation.assistant.AssistantRoute

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AppDestination.Assistant.route,
        modifier = modifier,
    ) {
        composable(AppDestination.Assistant.route) {
            AssistantRoute()
        }
    }
}
