package mx.utng.utngrunner.presentation.domain.usecase

import mx.utng.utngrunner.presentation.domain.repository.ScoreRepository

/** Caso de uso: encapsula UNA operación de negocio */
class GetHighScoreUseCase(private val repository: ScoreRepository) {
    suspend operator fun invoke(): Int = repository.getHighScore()
}
