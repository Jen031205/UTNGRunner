package mx.utng.utngrunner.presentation.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material.MaterialTheme

@Composable
fun UTNGRunnerTheme(
    content: @Composable () -> Unit
) {
    /**
     * Theme for UTNG Runner.
     * Using Wear Material 2 to match the game components.
     */
    MaterialTheme(
        content = content
    )
}
