package mx.utng.utngrunner.presentation.presentation.game

import android.content.Context
import androidx.health.services.client.HealthServices
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import mx.utng.utngrunner.presentation.data.datasource.PreferencesDataSource
import mx.utng.utngrunner.presentation.data.health.HeartRateDataSource
import mx.utng.utngrunner.presentation.data.repository.ScoreRepositoryImpl
import mx.utng.utngrunner.presentation.domain.usecase.GetHighScoreUseCase
import mx.utng.utngrunner.presentation.domain.usecase.SaveHighScoreUseCase

class GameViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Construir el grafo de dependencias de forma explícita (Inyección manual)
        val healthClient = HealthServices.getClient(context)
        val heartRateDs  = HeartRateDataSource(healthClient)
        val prefsDs      = PreferencesDataSource(context)
        val repository   = ScoreRepositoryImpl(prefsDs)
        
        return GameViewModel(
            getHighScore  = GetHighScoreUseCase(repository),
            saveHighScore = SaveHighScoreUseCase(repository),
            heartRateSource = heartRateDs
        ) as T
    }
}
