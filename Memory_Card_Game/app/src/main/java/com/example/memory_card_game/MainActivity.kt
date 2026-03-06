package com.example.memory_card_game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memory_card_game.ui.theme.Memory_Card_GameTheme
import kotlinx.coroutines.delay
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Memory_Card_GameTheme {
                MemoryCardGame()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryCardGame() {
    val context = LocalContext.current
    val gamePrefs = remember { GamePreferences(context) }

    val emojis = listOf("🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼")

    var cards by remember { mutableStateOf(createShuffledCards(emojis)) }
    var flippedCards by remember { mutableStateOf(listOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var matchedPairs by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(gamePrefs.getBestScore()) }
    var isProcessing by remember { mutableStateOf(false) }

    LaunchedEffect(flippedCards) {
        if (flippedCards.size == 2) {
            val firstCard = cards.find { it.id == flippedCards[0] }!!
            val secondCard = cards.find { it.id == flippedCards[1] }!!

            if (firstCard.content != secondCard.content) {
                delay(1000)
                cards = cards.map {
                    if (it.id == firstCard.id || it.id == secondCard.id) {
                        it.copy(isFaceUp = false)
                    } else it
                }
            }
            flippedCards = emptyList()
            isProcessing = false
        }
    }

    val isGameComplete = matchedPairs == 8

    fun restartGame() {
        if (isGameComplete) {
            gamePrefs.saveBestScore(moves)
            bestScore = gamePrefs.getBestScore()
        }

        cards = createShuffledCards(emojis)
        flippedCards = emptyList()
        moves = 0
        matchedPairs = 0
        isProcessing = false
    }

    fun onCardClick(cardId: Int) {
        if (isProcessing) return
        val card = cards.find { it.id == cardId } ?: return
        if (card.isFaceUp || card.isMatched) return

        cards = cards.map {
            if (it.id == cardId) it.copy(isFaceUp = true) else it
        }
        flippedCards = flippedCards + cardId

        if (flippedCards.size == 2) {
            moves++
            isProcessing = true

            val firstCard = cards.find { it.id == flippedCards[0] }!!
            val secondCard = cards.find { it.id == flippedCards[1] }!!

            if (firstCard.content == secondCard.content) {
                cards = cards.map {
                    if (it.id == firstCard.id || it.id == secondCard.id) {
                        it.copy(isMatched = true)
                    } else it
                }
                matchedPairs++
                flippedCards = emptyList()
                isProcessing = false

                if (matchedPairs == 8) {
                    gamePrefs.saveBestScore(moves)
                    bestScore = gamePrefs.getBestScore()
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Memory Card Game",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(label = "Moves", value = moves.toString())
                StatCard(
                    label = "Best Score",
                    value = if (bestScore == -1) "-" else bestScore.toString()
                )
                StatCard(label = "Pairs", value = "$matchedPairs/8")
            }

            if (isGameComplete) {
                Card(
                    modifier = Modifier.padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Text(
                        text = "🎉 You Won! 🎉",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            CardGrid(
                cards = cards,
                onCardClick = { onCardClick(it) },
                isProcessing = isProcessing
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { restartGame() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (isGameComplete) "Play Again" else "Restart Game",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun createShuffledCards(emojis: List<String>): List<Card> {
    val cards = mutableListOf<Card>()
    var id = 0

    for (emoji in emojis) {
        cards.add(Card(id = id++, content = emoji))
        cards.add(Card(id = id++, content = emoji))
    }

    return cards.shuffled()
}

@Composable
private fun StatCard(label: String, value: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = label,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun CardGrid(
    cards: List<Card>,
    onCardClick: (Int) -> Unit,
    isProcessing: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (row in 0..3) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0..3) {
                    val cardIndex = row * 4 + col
                    if (cardIndex < cards.size) {
                        val card = cards[cardIndex]
                        GameCard(
                            card = card,
                            onClick = { onCardClick(card.id) },
                            isEnabled = !isProcessing
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameCard(
    card: Card,
    onClick: () -> Unit,
    isEnabled: Boolean
) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFaceUp || card.isMatched) 180f else 0f,
        label = "card_flip"
    )

    Box(
        modifier = Modifier
            .size(75.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 8 * density
            }
            .background(
                color = when {
                    card.isMatched -> Color(0xFF4CAF50)
                    card.isFaceUp -> Color(0xFFFFC107)
                    else -> MaterialTheme.colorScheme.primary
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                enabled = isEnabled && !card.isFaceUp && !card.isMatched,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (abs(rotation) > 90f) {
            Text(
                text = card.content,
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    rotationY = 180f
                }
            )
        } else {
            Text(
                text = "?",
                fontSize = 24.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MemoryCardGamePreview() {
    Memory_Card_GameTheme {
        MemoryCardGame()
    }
}