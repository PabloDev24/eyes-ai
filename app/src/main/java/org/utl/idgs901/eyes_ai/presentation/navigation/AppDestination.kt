package org.utl.idgs901.eyes_ai.presentation.navigation

sealed class AppDestination(val route: String) {
    data object Assistant : AppDestination("assistant")
}
