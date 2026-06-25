package mx.utng.utngrunner.presentation.presentation.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import mx.utng.utngrunner.presentation.domain.model.Coin
import mx.utng.utngrunner.presentation.domain.model.GameState
import mx.utng.utngrunner.presentation.domain.model.Obstacle
import mx.utng.utngrunner.presentation.domain.model.Player

object GameRenderer {

    private val playerPaint = Paint().apply { color = Color.Cyan }
    private val obstaclePaint = Paint().apply { color = Color.Red }
    private val coinPaint = Paint().apply { color = Color.Yellow }
    private val textPaint = Paint().apply { color = Color.White }

    fun draw(canvas: Canvas, size: Size, state: GameState, frame: Long) {
        // Dibujar Fondo
        canvas.drawRect(0f, 0f, size.width, size.height, Paint().apply { color = Color.Black })
        
        // Dibujar Piso
        canvas.drawLine(
            p1 = Offset(0f, Player.FLOOR_Y + 20f),
            p2 = Offset(size.width, Player.FLOOR_Y + 20f),
            paint = Paint().apply { color = Color.Gray; strokeWidth = 2f }
        )

        // Dibujar Jugador
        val p = state.player
        val playerColor = if (p.isInvincible && frame % 10 < 5) Color.Transparent else Color.Cyan
        canvas.drawRect(
            p.x, 
            p.y - (if (p.isSliding) 15f else 30f), 
            p.x + 20f, 
            p.y + 20f, 
            Paint().apply { color = playerColor }
        )

        // Dibujar Obstáculos
        state.obstacles.forEach { obs ->
            canvas.drawRect(
                obs.x, 
                Player.FLOOR_Y + 20f - obs.height, 
                obs.x + obs.width, 
                Player.FLOOR_Y + 20f, 
                obstaclePaint
            )
        }

        // Dibujar Monedas
        state.coins.forEach { coin ->
            if (!coin.collected) {
                canvas.drawCircle(
                    Offset(coin.x, coin.y), 
                    8f, 
                    coinPaint
                )
            }
        }
        
        // UI básica (Score, Vidas, FC)
        // Nota: El dibujo de texto en Canvas de Compose es diferente, 
        // a menudo se prefiere usar DrawScope o capas superiores.
    }
}
