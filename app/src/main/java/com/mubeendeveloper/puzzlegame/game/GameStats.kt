package com.mubeendeveloper.puzzlegame.game

import android.content.Context
import android.content.SharedPreferences

/**
 * Data model for player statistics.
 */
data class GameStats(
    val gamesPlayed: Int = 0,
    val gamesWon: Int = 0,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0,
    val bestEasyAttempts: Int = 0,      // 0 means no record yet
    val bestMediumAttempts: Int = 0,
    val bestDifficultAttempts: Int = 0
) {
    val winPercentage: Int
        get() = if (gamesPlayed > 0) ((gamesWon.toDouble() / gamesPlayed) * 100).toInt() else 0
}

/**
 * Repository for persisting stats in SharedPreferences.
 */
class StatsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("color_puzzle_stats", Context.MODE_PRIVATE)

    fun loadStats(): GameStats {
        return GameStats(
            gamesPlayed = prefs.getInt("games_played", 0),
            gamesWon = prefs.getInt("games_won", 0),
            currentStreak = prefs.getInt("current_streak", 0),
            maxStreak = prefs.getInt("max_streak", 0),
            bestEasyAttempts = prefs.getInt("best_easy", 0),
            bestMediumAttempts = prefs.getInt("best_medium", 0),
            bestDifficultAttempts = prefs.getInt("best_difficult", 0)
        )
    }

    fun recordGameEnd(isWon: Boolean, difficulty: Difficulty, attemptsUsed: Int): GameStats {
        val current = loadStats()
        val newPlayed = current.gamesPlayed + 1
        val newWon = if (isWon) current.gamesWon + 1 else current.gamesWon
        val newStreak = if (isWon) current.currentStreak + 1 else 0
        val newMaxStreak = maxOf(current.maxStreak, newStreak)

        var newEasyBest = current.bestEasyAttempts
        var newMediumBest = current.bestMediumAttempts
        var newDifficultBest = current.bestDifficultAttempts

        if (isWon) {
            when (difficulty) {
                Difficulty.EASY -> {
                    if (newEasyBest == 0 || attemptsUsed < newEasyBest) newEasyBest = attemptsUsed
                }
                Difficulty.MEDIUM -> {
                    if (newMediumBest == 0 || attemptsUsed < newMediumBest) newMediumBest = attemptsUsed
                }
                Difficulty.DIFFICULT -> {
                    if (newDifficultBest == 0 || attemptsUsed < newDifficultBest) newDifficultBest = attemptsUsed
                }
            }
        }

        val updated = GameStats(
            gamesPlayed = newPlayed,
            gamesWon = newWon,
            currentStreak = newStreak,
            maxStreak = newMaxStreak,
            bestEasyAttempts = newEasyBest,
            bestMediumAttempts = newMediumBest,
            bestDifficultAttempts = newDifficultBest
        )

        prefs.edit().apply {
            putInt("games_played", updated.gamesPlayed)
            putInt("games_won", updated.gamesWon)
            putInt("current_streak", updated.currentStreak)
            putInt("max_streak", updated.maxStreak)
            putInt("best_easy", updated.bestEasyAttempts)
            putInt("best_medium", updated.bestMediumAttempts)
            putInt("best_difficult", updated.bestDifficultAttempts)
            apply()
        }

        return updated
    }

    fun resetStats(): GameStats {
        prefs.edit().clear().apply()
        return GameStats()
    }
}
