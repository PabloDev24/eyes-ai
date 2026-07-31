package org.utl.idgs901.eyes_ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import org.utl.idgs901.eyes_ai.presentation.navigation.AppNavigation
import org.utl.idgs901.eyes_ai.ui.theme.EyesaiTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EyesaiTheme {
                AppNavigation()
            }
        }
    }
}
