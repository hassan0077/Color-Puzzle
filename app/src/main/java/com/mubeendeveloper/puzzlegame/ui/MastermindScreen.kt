package com.mubeendeveloper.puzzlegame.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mubeendeveloper.puzzlegame.game.CodeColor
import com.mubeendeveloper.puzzlegame.game.GameStatus
import com.mubeendeveloper.puzzlegame.game.GuessResult
import com.mubeendeveloper.puzzlegame.game.MastermindState
import com.mubeendeveloper.puzzlegame.game.MastermindViewModel
import com.mubeendeveloper.puzzlegame.ui.theme.MubeenGameTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MastermindScreen(
    viewModel: MastermindViewModel = viewModel(),
    onBackToMenu: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    var showHelpDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    val haptic = LocalHapticFeedback.current

    // Trigger haptic on game completion
    LaunchedEffect(state.gameStatus) {
        if (state.gameStatus == GameStatus.WON || state.gameStatus == GameStatus.LOST) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    // Scroll to latest attempt when attempts change
    LaunchedEffect(state.attempts.size) {
        if (state.attempts.isNotEmpty()) {
            listState.animateScrollToItem(state.attempts.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Color Puzzle",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Mode: ${state.difficulty.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = state.difficulty.color
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackToMenu()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Menu"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.toggleAllowDuplicates()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "Toggle Duplicates",
                            tint = if (state.allowDuplicates) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "How to play"
                        )
                    }
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.restartGame()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Restart Game"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Secret Code Board / Status Header
            SecretCodeCard(state = state)

            Spacer(modifier = Modifier.height(12.dp))

            // Game History Grid
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (state.attempts.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tap colors below to build your first guess!\nAttempts remaining: ${state.maxAttempts}",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        itemsIndexed(state.attempts) { index, result ->
                            AttemptRow(
                                attemptNumber = index + 1,
                                result = result,
                                codeLength = state.codeLength
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Active Guess Display Row
            ActiveGuessRow(
                currentGuess = state.currentGuess,
                codeLength = state.codeLength,
                gameStatus = state.gameStatus,
                onClear = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.onClearGuess()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Palette and Controls Bar
            ColorPaletteControls(
                allowDuplicates = state.allowDuplicates,
                currentGuess = state.currentGuess,
                codeLength = state.codeLength,
                gameStatus = state.gameStatus,
                onColorSelect = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.onColorSelected(it)
                },
                onRemoveLast = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.onRemoveLastColor()
                },
                onSubmit = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.onSubmitGuess()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Help Dialog
    if (showHelpDialog) {
        HowToPlayDialog(onDismiss = { showHelpDialog = false })
    }

    // Game Over / Victory Dialog
    if (state.gameStatus != GameStatus.IN_PROGRESS) {
        GameOverDialog(
            isWon = state.gameStatus == GameStatus.WON,
            attemptsUsed = state.attempts.size,
            maxAttempts = state.maxAttempts,
            secretCode = state.secretCode,
            onRestart = { viewModel.restartGame() }
        )
    }
}

@Composable
fun SecretCodeCard(state: MastermindState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.gameStatus == GameStatus.IN_PROGRESS) "SECRET CODE" else "THE SECRET CODE WAS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Mode: ${if (state.allowDuplicates) "Duplicates On" else "Unique Colors"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isRevealed = state.gameStatus != GameStatus.IN_PROGRESS
                for (i in 0 until state.codeLength) {
                    val color = if (isRevealed && i < state.secretCode.size) state.secretCode[i] else null
                    PegSlot(color = color, isHidden = !isRevealed, size = 36)
                }
            }
        }
    }
}

@Composable
fun AttemptRow(
    attemptNumber: Int,
    result: GuessResult,
    codeLength: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Attempt Number
            Text(
                text = "#$attemptNumber",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(32.dp)
            )

            // Guessed Pegs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until codeLength) {
                    val color = result.guess.getOrNull(i)
                    PegSlot(color = color, isHidden = false, size = 32)
                }
            }

            // Feedback Indicator Pegs
            FeedbackPegs(
                exactMatches = result.exactMatches,
                partialMatches = result.partialMatches,
                totalSlots = codeLength
            )
        }
    }
}

@Composable
fun FeedbackPegs(
    exactMatches: Int,
    partialMatches: Int,
    totalSlots: Int
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in 0 until 2) {
                PegDot(index = i, exact = exactMatches, partial = partialMatches)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in 2 until totalSlots) {
                PegDot(index = i, exact = exactMatches, partial = partialMatches)
            }
        }
    }
}

@Composable
fun PegDot(index: Int, exact: Int, partial: Int) {
    val color = when {
        index < exact -> Color(0xFF4CAF50) // Green peg for exact match
        index < exact + partial -> Color(0xFFFFC107) // Yellow peg for partial match
        else -> MaterialTheme.colorScheme.outlineVariant // Blank peg
    }

    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = CircleShape
            )
    )
}

@Composable
fun ActiveGuessRow(
    currentGuess: List<CodeColor>,
    codeLength: Int,
    gameStatus: GameStatus,
    onClear: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "YOUR GUESS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until codeLength) {
                    val color = currentGuess.getOrNull(i)
                    PegSlot(color = color, isHidden = false, size = 36, isSelectedSlot = (i == currentGuess.size && gameStatus == GameStatus.IN_PROGRESS))
                }
            }

            if (currentGuess.isNotEmpty() && gameStatus == GameStatus.IN_PROGRESS) {
                TextButton(
                    onClick = onClear,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(40.dp))
            }
        }
    }
}

@Composable
fun PegSlot(
    color: CodeColor?,
    isHidden: Boolean,
    size: Int,
    isSelectedSlot: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(
                when {
                    isHidden -> MaterialTheme.colorScheme.surfaceVariant
                    color != null -> color.color
                    else -> MaterialTheme.colorScheme.surface
                }
            )
            .border(
                width = if (isSelectedSlot) 2.dp else 1.dp,
                color = when {
                    isSelectedSlot -> MaterialTheme.colorScheme.primary
                    color != null -> Color.White.copy(alpha = 0.3f)
                    else -> MaterialTheme.colorScheme.outline
                },
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isHidden) {
            Text(
                text = "?",
                fontWeight = FontWeight.Bold,
                fontSize = (size * 0.45).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ColorPaletteControls(
    allowDuplicates: Boolean,
    currentGuess: List<CodeColor>,
    codeLength: Int,
    gameStatus: GameStatus,
    onColorSelect: (CodeColor) -> Unit,
    onRemoveLast: () -> Unit,
    onSubmit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Palette Colors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CodeColor.entries.forEach { codeColor ->
                    val isAlreadySelected = !allowDuplicates && currentGuess.contains(codeColor)
                    PaletteColorButton(
                        codeColor = codeColor,
                        isDisabled = isAlreadySelected || currentGuess.size >= codeLength || gameStatus != GameStatus.IN_PROGRESS,
                        onClick = { onColorSelect(codeColor) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Actions (Delete & Submit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onRemoveLast,
                    enabled = currentGuess.isNotEmpty() && gameStatus == GameStatus.IN_PROGRESS,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Remove Last Color",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete")
                }

                Button(
                    onClick = onSubmit,
                    enabled = currentGuess.size == codeLength && gameStatus == GameStatus.IN_PROGRESS,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Submit Guess",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Submit Guess", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PaletteColorButton(
    codeColor: CodeColor,
    isDisabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                if (isDisabled) codeColor.color.copy(alpha = 0.3f) else codeColor.color
            )
            .border(
                width = 2.dp,
                color = if (isDisabled) Color.Transparent else Color.White.copy(alpha = 0.5f),
                shape = CircleShape
            )
            .clickable(enabled = !isDisabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isDisabled) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
            )
        }
    }
}

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("How to Play Color Puzzle", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Objective: Crack the hidden 4-color secret code in 8 attempts or fewer.")
                Spacer(modifier = Modifier.height(4.dp))
                Text("Feedback Pegs:", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4CAF50))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Green peg: Correct color in correct position.")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFC107))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Yellow peg: Correct color in wrong position.")
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Tip: Toggle the repeat icon top right to enable/disable duplicate colors in the secret code!")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It!")
            }
        }
    )
}

@Composable
fun GameOverDialog(
    isWon: Boolean,
    attemptsUsed: Int,
    maxAttempts: Int,
    secretCode: List<CodeColor>,
    onRestart: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        title = {
            Text(
                text = if (isWon) "🎉 Code Cracked!" else "💥 Game Over",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = if (isWon) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isWon)
                        "Awesome job! You solved the code in $attemptsUsed of $maxAttempts attempts."
                    else
                        "You ran out of attempts! Better luck next time.",
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Secret Code:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    secretCode.forEach { color ->
                        PegSlot(color = color, isHidden = false, size = 32)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onRestart,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Play Again")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MastermindScreenPreview() {
    MubeenGameTheme {
        MastermindScreen()
    }
}
