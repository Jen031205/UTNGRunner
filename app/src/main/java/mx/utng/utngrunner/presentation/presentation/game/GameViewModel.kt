package mx.utng.utngrunner.presentation.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import mx.utng.utngrunner.presentation.data.health.HeartRateDataSource
import mx.utng.utngrunner.presentation.domain.model.GamePhase
import mx.utng.utngrunner.presentation.domain.model.GameState
import mx.utng.utngrunner.presentation.domain.model.Player
import mx.utng.utngrunner.presentation.domain.usecase.GetHighScoreUseCase
import mx.utng.utngrunner.presentation.domain.usecase.SaveHighScoreUseCase

enum class HapticType { JUMP, HIT }

class GameViewModel(
    private val getHighScore: GetHighScoreUseCase,
    private val saveHighScore: SaveHighScoreUseCase,
    private val heartRateSource: HeartRateDataSource
) : ViewModel() {

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _hapticChannel = Channel<HapticType>(Channel.CONFLATED)
    val hapticEvents = _hapticChannel.receiveAsFlow()

    private var gameFrame = 0L
    private var gameJob: Job? = null

    init {
        loadHighScore()
        observeHeartRate()
    }

    fun startGame() {
        _state.value = GameState(phase = GamePhase.PLAYING,
            highScore = _state.value.highScore)
        gameFrame = 0L
        gameJob = viewModelScope.launch {
            while (_state.value.phase == GamePhase.PLAYING) {
                delay(16L)
                _state.update { GameEngine.update(it, gameFrame++) }
            }
            if (_state.value.phase == GamePhase.DEAD) {
                saveHighScore(_state.value.score)
            }
        }
    }

    fun onJump() {
        if (_state.value.phase != GamePhase.PLAYING) {
            startGame()
            return
        }
        if (_state.value.player.isJumping) return
        
        _state.update { it.copy(player = it.player.copy(isJumping = true, velocityY = Player.JUMP_VELOCITY)) }
        _hapticChannel.trySend(HapticType.JUMP)
    }

    fun onSlide() {
        if (_state.value.phase != GamePhase.PLAYING || _state.value.player.isJumping) return
        _state.update { it.copy(player = it.player.copy(
            slideFrames = Player.SLIDE_DURATION
        ))}
    }

    private fun loadHighScore() {
        viewModelScope.launch {
            val hs = getHighScore()
            _state.update { it.copy(highScore = hs) }
        }
    }

    private fun observeHeartRate() {
        heartRateSource.heartRate
            .onEach { bpm ->
                _state.update { it.copy(heartRate = bpm) }
            }
            .launchIn(viewModelScope)
    }

    override fun onCleared() {
        gameJob?.cancel()
        super.onCleared()
    }
}
