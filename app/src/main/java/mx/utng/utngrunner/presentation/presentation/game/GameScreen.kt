package mx.utng.utngrunner.presentation.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import kotlinx.coroutines.delay
import mx.utng.utngrunner.presentation.domain.model.GamePhase
import mx.utng.utngrunner.presentation.domain.model.GameState

@Composable
fun GameScreen(
    viewModel: GameViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    var frame by remember { mutableLongStateOf(0L) }

    // Loop de renderizado vinculado al frame del sistema
    LaunchedEffect(state.phase) {
        while (state.phase == GamePhase.PLAYING) {
            delay(16L)
            frame++
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                if (event.verticalScrollPixels < 0) viewModel.onJump()
                else viewModel.onSlide()
                true
            }
            .clickable { viewModel.onJump() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            GameRenderer.draw(drawContext.canvas, size, state, frame)
        }

        // Información de juego
        if (state.phase == GamePhase.PLAYING) {
            GameHUD(state)
        }

        // Overlays de estado
        when (state.phase) {
            GamePhase.IDLE -> IdleOverlay(onStart = viewModel::onJump)
            GamePhase.DEAD -> GameOverOverlay(
                score    = state.score,
                highScore= state.highScore,
                onRetry  = viewModel::onJump
            )
            else -> Unit
        }
    }
}

@Composable
fun GameHUD(state: GameState) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: ${state.score}", style = MaterialTheme.typography.caption2)
            Text("Lives: ${state.lives}", style = MaterialTheme.typography.caption2)
        }
        Spacer(modifier = Modifier.weight(1f))
        Text("HR: ${state.heartRate} BPM", style = MaterialTheme.typography.caption2, color = Color.Red)
    }
}

@Composable
private fun IdleOverlay(onStart: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xBB000000))
        .clickable(onClick = onStart),
        contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("UTNG Runner", style = MaterialTheme.typography.title3,
                color = Color(0xFFF9A825), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Toca para empezar", style = MaterialTheme.typography.body2,
                color = Color.White.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun GameOverOverlay(score: Int, highScore: Int, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xBB000000))
        .clickable(onClick = onRetry),
        contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("GAME OVER", style = MaterialTheme.typography.title3, color = Color.Red)
            Text("Score: $score", style = MaterialTheme.typography.body1)
            Text("Best: $highScore", style = MaterialTheme.typography.body2, color = Color.Gray)
            Spacer(Modifier.height(8.dp))
            Text("Toca para reintentar", style = MaterialTheme.typography.caption2)
        }
    }
}
