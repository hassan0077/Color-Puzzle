package com.mubeendeveloper.puzzlegame.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MastermindViewModel(application: Application) : AndroidViewModel(application) {

    private val statsRepository = StatsRepository(application)
    private val soundManager = SoundManager()

    private val _uiState = MutableStateFlow(MastermindState())
    val uiState: StateFlow<MastermindState> = _uiState.asStateFlow()

    private val _stats = MutableStateFlow(statsRepository.loadStats())
    val stats: StateFlow<GameStats> = _stats.asStateFlow()

    init {
        startNewGame(Difficulty.EASY)
    }

    fun startNewGame(difficulty: Difficulty) {
        val newSecret = generateSecretCode(
            codeLength = difficulty.codeLength,
            allowDuplicates = difficulty.allowDuplicates
        )
        _uiState.value = MastermindState(
            difficulty = difficulty,
            secretCode = newSecret,
            codeLength = difficulty.codeLength,
            maxAttempts = difficulty.maxAttempts,
            allowDuplicates = difficulty.allowDuplicates,
            gameStatus = GameStatus.IN_PROGRESS
        )
    }

    fun restartGame() {
        val currentState = _uiState.value
        startNewGame(currentState.difficulty)
    }

    fun toggleAllowDuplicates() {
        _uiState.update { currentState ->
            val newAllowDuplicates = !currentState.allowDuplicates
            val newSecret = generateSecretCode(
                codeLength = currentState.codeLength,
                allowDuplicates = newAllowDuplicates
            )
            currentState.copy(
                allowDuplicates = newAllowDuplicates,
                secretCode = newSecret,
                attempts = emptyList(),
                currentGuess = emptyList(),
                gameStatus = GameStatus.IN_PROGRESS
            )
        }
    }

    fun onColorSelected(color: CodeColor) {
        val state = _uiState.value
        if (state.gameStatus != GameStatus.IN_PROGRESS) return

        if (state.currentGuess.size >= state.codeLength) return
        if (!state.allowDuplicates && state.currentGuess.contains(color)) return

        soundManager.playTapSound()
        _uiState.update { it.copy(currentGuess = it.currentGuess + color) }
    }

    fun onRemoveLastColor() {
        _uiState.update { state ->
            if (state.currentGuess.isNotEmpty() && state.gameStatus == GameStatus.IN_PROGRESS) {
                soundManager.playDeleteSound()
                state.copy(currentGuess = state.currentGuess.dropLast(1))
            } else {
                state
            }
        }
    }

    fun onClearGuess() {
        _uiState.update { state ->
            if (state.gameStatus == GameStatus.IN_PROGRESS) {
                soundManager.playDeleteSound()
                state.copy(currentGuess = emptyList())
            } else {
                state
            }
        }
    }

    fun onSubmitGuess() {
        val state = _uiState.value
        if (state.gameStatus != GameStatus.IN_PROGRESS) return
        if (state.currentGuess.size != state.codeLength) return

        soundManager.playSubmitSound()

        val (exact, partial) = evaluateGuess(state.secretCode, state.currentGuess)
        val newResult = GuessResult(
            guess = state.currentGuess,
            exactMatches = exact,
            partialMatches = partial
        )

        val updatedAttempts = state.attempts + newResult
        val isWon = exact == state.codeLength
        val isLost = !isWon && updatedAttempts.size >= state.maxAttempts

        val newStatus = when {
            isWon -> GameStatus.WON
            isLost -> GameStatus.LOST
            else -> GameStatus.IN_PROGRESS
        }

        if (isWon) {
            soundManager.playWinSound()
            _stats.value = statsRepository.recordGameEnd(
                isWon = true,
                difficulty = state.difficulty,
                attemptsUsed = updatedAttempts.size
            )
        } else if (isLost) {
            soundManager.playLoseSound()
            _stats.value = statsRepository.recordGameEnd(
                isWon = false,
                difficulty = state.difficulty,
                attemptsUsed = updatedAttempts.size
            )
        }

        _uiState.update {
            it.copy(
                attempts = updatedAttempts,
                currentGuess = emptyList(),
                gameStatus = newStatus
            )
        }
    }

    fun resetStats() {
        _stats.value = statsRepository.resetStats()
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
