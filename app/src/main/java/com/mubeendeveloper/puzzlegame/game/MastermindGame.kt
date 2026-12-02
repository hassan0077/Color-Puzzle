package com.mubeendeveloper.puzzlegame.game

import androidx.compose.ui.graphics.Color

/**
 * Available colors for Mastermind peg combinations.
 */
enum class CodeColor(val displayName: String, val color: Color) {
    RED("Red", Color(0xFFE53935)),
    BLUE("Blue", Color(0xFF1E88E5)),
    GREEN("Green", Color(0xFF43A047)),
    YELLOW("Yellow", Color(0xFFFDD835)),
    PURPLE("Purple", Color(0xFF8E24AA)),
    ORANGE("Orange", Color(0xFFFB8C00))
}

/**
 * Represents a completed guess attempt with feedback.
 */
data class GuessResult(
    val guess: List<CodeColor>,
    val exactMatches: Int,   // Correct color & position (Green peg)
    val partialMatches: Int  // Correct color, wrong position (Yellow peg)
)

/**
 * Status of the current game.
 */
enum class GameStatus {
    IN_PROGRESS,
    WON,
    LOST
}

/**
 * Difficulty modes for Color Puzzle.
 */
enum class Difficulty(
    val title: String,
    val description: String,
    val codeLength: Int,
    val maxAttempts: Int,
    val allowDuplicates: Boolean,
    val color: Color
) {
    EASY(
        title = "Easy",
        description = "4 Code Slots • 10 Attempts • Unique Colors",
        codeLength = 4,
        maxAttempts = 10,
        allowDuplicates = false,
        color = Color(0xFF4CAF50)
    ),
    MEDIUM(
        title = "Medium",
        description = "4 Code Slots • 8 Attempts • Duplicates Allowed",
        codeLength = 4,
        maxAttempts = 8,
        allowDuplicates = true,
        color = Color(0xFFFF9800)
    ),
    DIFFICULT(
        title = "Difficult",
        description = "5 Code Slots • 7 Attempts • Duplicates Allowed",
        codeLength = 5,
        maxAttempts = 7,
        allowDuplicates = true,
        color = Color(0xFFF44336)
    )
}

/**
 * Overall state for the Mastermind puzzle.
 */
data class MastermindState(
    val difficulty: Difficulty = Difficulty.EASY,
    val secretCode: List<CodeColor> = emptyList(),
    val attempts: List<GuessResult> = emptyList(),
    val currentGuess: List<CodeColor> = emptyList(),
    val codeLength: Int = 4,
    val maxAttempts: Int = 10,
    val allowDuplicates: Boolean = false,
    val gameStatus: GameStatus = GameStatus.IN_PROGRESS
)

/**
 * Mastermind feedback evaluation logic.
 * Calculates exact (right position) and partial (wrong position) matches correctly,
 * properly handling duplicate colors.
 */
fun evaluateGuess(secret: List<CodeColor>, guess: List<CodeColor>): Pair<Int, Int> {
    var exact = 0
    val secretUnmatched = mutableListOf<CodeColor>()
    val guessUnmatched = mutableListOf<CodeColor>()

    for (i in secret.indices) {
        if (secret[i] == guess[i]) {
            exact++
        } else {
            secretUnmatched.add(secret[i])
            guessUnmatched.add(guess[i])
        }
    }

    var partial = 0
    for (color in guessUnmatched) {
        if (secretUnmatched.contains(color)) {
            partial++
            secretUnmatched.remove(color)
        }
    }

    return Pair(exact, partial)
}

/**
 * Generates a random secret code based on the game rules.
 */
fun generateSecretCode(codeLength: Int = 4, allowDuplicates: Boolean = false): List<CodeColor> {
    return if (allowDuplicates) {
        List(codeLength) { CodeColor.entries.random() }
    } else {
        CodeColor.entries.shuffled().take(codeLength)
    }
}
