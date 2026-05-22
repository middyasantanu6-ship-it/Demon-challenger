package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF0F0A0A)
            ) {
                MindGame()
            }
        }
    }
}

@Composable
fun MindGame() {
    // Game state tracking
    var level by remember { mutableStateOf(1) }
    var highScore by remember { mutableStateOf(1) }
    var timer by remember { mutableStateOf(20) }
    var gameStarted by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Memorize the pattern") }

    var sequence by remember { mutableStateOf(generateSequence(level)) }
    var playerInput by remember { mutableStateOf(listOf<Int>()) }

    var showSequence by remember { mutableStateOf(true) }
    var gameOver by remember { mutableStateOf(false) }
    
    // UI flash highlight variables
    var activeHighlightIndex by remember { mutableStateOf(-1) }
    var lastTappedButton by remember { mutableStateOf<Int?>(null) }
    var showTrigger by remember { mutableStateOf(0) }
    
    val coroutineScope = rememberCoroutineScope()

    // Pulsing animation for elements like the active dot indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    // Sequence playback & level timer tick context
    LaunchedEffect(level, gameStarted, showTrigger) {
        if (gameStarted) {
            showSequence = true
            activeHighlightIndex = -1
            
            // Highlight pattern numbers stepwise
            launch {
                for (i in sequence.indices) {
                    activeHighlightIndex = i
                    delay(550)
                    activeHighlightIndex = -1
                    delay(150)
                }
            }
            
            val memorizeDuration = (sequence.size * 700L).coerceAtLeast(3000L)
            delay(memorizeDuration)
            
            showSequence = false
            activeHighlightIndex = -1
            
            // Decrement timer countdown
            while (timer > 0 && !gameOver && !showSequence) {
                delay(1000)
                timer--
            }

            if (timer == 0 && !showSequence) {
                message = "TIME OVER"
                gameOver = true
            }
        } else {
            showSequence = true
        }
    }

    if (level > highScore) {
        highScore = level
    }

    // Modern theme color palettes derived from HTML specification with Dark Demon theme
    val bgMain = Color(0xFF0F0A0A) // Pitch Ash Black
    val textFlipped = Color(0xFFFFE6E4) // Pale volcanic red tint
    val fireCrimson = Color(0xFFFF1E27) // Intense Demonic Crimson
    val lavaGold = Color(0xFFFF9D00) // Molten Gold Accent
    val cardBackground = Color(0xFF211010) // Dark volcano gate card
    val borderSecondary = Color(0xFF3B1A1A) // Hard iron crimson border
    val grayText = Color(0xFF8F8484) // Muted iron gray
    val lightGreenColor = Color(0xFFA5FF6B) // Acidic green completion glow
    val subLightLavender = Color(0xFFFFD4D4) // Pale crimson tint
    val deepVolcanic = Color(0xFF3D090B) // Bottomless pit red-black

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgMain)
    ) {
        // Upper brimstone ambient red glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x3B6B0E12),
                            Color(0x00000000)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            
            // Top Section (Header)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                // High Score Badge placed subtly at the top
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x2BFF1E27))
                        .border(1.dp, Color(0x55FF1E27), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Best Level",
                        tint = lavaGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "BEST: LVL $highScore",
                        color = textFlipped,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "DEMON CHALLENGE",
                    color = fireCrimson,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                
                Text(
                    text = "LEVEL $level",
                    color = fireCrimson,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-2).sp,
                    lineHeight = 1.sp,
                    modifier = Modifier
                        .testTag("level_text")
                        .padding(vertical = 0.dp)
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .scale(pulseAlpha)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(lavaGold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format("%02d:%02d", timer / 60, timer % 60),
                        color = lavaGold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.testTag("timer_text")
                    )
                }
            }

            // Middle Display Screen Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .background(cardBackground)
                        .border(1.dp, borderSecondary, RoundedCornerShape(32.dp))
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (showSequence) {
                        Text(
                            text = sequence.joinToString(" "),
                            color = lightGreenColor,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 6.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "MEMORIZE THE PATTERN",
                            color = grayText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        // Responsive visually cohesive dots display representing player's correct/pending input
                        val visualString = if (playerInput.isEmpty()) {
                            "• ".repeat(sequence.size).trim()
                        } else {
                            playerInput.joinToString(" ") + " " + "• ".repeat((sequence.size - playerInput.size).coerceAtLeast(0)).trim()
                        }

                        Text(
                            text = visualString,
                            color = fireCrimson,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 6.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "REPEAT THE SEQUENCE",
                            color = grayText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Grid Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .widthIn(max = 320.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (row in listOf(
                        listOf(1, 2, 3),
                        listOf(4, 5, 6),
                        listOf(7, 8, 9)
                    )) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            row.forEach { number ->
                                val isHighlightedFlash =
                                    activeHighlightIndex != -1 && sequence.getOrNull(activeHighlightIndex) == number
                                val isTapped = lastTappedButton == number

                                val cellColor by animateColorAsState(
                                    targetValue = when {
                                        isHighlightedFlash || isTapped -> fireCrimson
                                        else -> borderSecondary
                                    },
                                    animationSpec = tween(120),
                                    label = "cellColor"
                                )

                                val cellTextColor by animateColorAsState(
                                    targetValue = when {
                                        isHighlightedFlash || isTapped -> Color.White
                                        else -> Color(0xFFF0E4E4)
                                    },
                                    animationSpec = tween(120),
                                    label = "textColor"
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(cellColor)
                                        .testTag("grid_button_$number")
                                        .clickable {
                                            if (!gameStarted) {
                                                gameStarted = true
                                                playerInput = emptyList()
                                                timer = 20 + level
                                                return@clickable
                                            }

                                            if (!showSequence && !gameOver) {
                                                coroutineScope.launch {
                                                    lastTappedButton = number
                                                    delay(160)
                                                    lastTappedButton = null
                                                }

                                                val updated = playerInput + number
                                                playerInput = updated

                                                // Validate elements touch correctness
                                                for (i in updated.indices) {
                                                    if (updated[i] != sequence[i]) {
                                                        message = "WRONG - Retrying Level"
                                                        playerInput = emptyList()
                                                        timer = 20 + level
                                                        showSequence = true
                                                        showTrigger++
                                                        return@clickable
                                                    }
                                                }

                                                // Fully success checklist
                                                if (updated.size == sequence.size) {
                                                    level++
                                                    if (level > 100) {
                                                        message = "YOU BEAT ALL 100 LEVELS!"
                                                        gameOver = true
                                                    } else {
                                                        message = "LEVEL COMPLETE!"
                                                        timer = 20 + level
                                                        sequence = generateSequence(level)
                                                        playerInput = emptyList()
                                                        showTrigger++
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = number.toString(),
                                        color = cellTextColor,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // HUD Message, Reset Action and Gesture Indicator bottom
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                // Interactive Status info
                Box(
                    modifier = Modifier
                        .height(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (!gameStarted) "TAP ANY GATES SEGMENT TO ENGAGE THE TRIAL."
                               else message.uppercase(),
                        color = when {
                            message.contains("WRONG") -> fireCrimson
                            message.contains("COMPLETE") -> lightGreenColor
                            else -> subLightLavender
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .testTag("message_text")
                            .fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Crimson rounded reset button matching user spec
                Button(
                    onClick = {
                        level = 1
                        timer = 20
                        gameStarted = false
                        gameOver = false
                        playerInput = emptyList()
                        sequence = generateSequence(level)
                        message = "Memorize the pattern"
                        showTrigger++
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = fireCrimson,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .widthIn(max = 200.dp)
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reset_button"),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(
                        text = "RESET CHALLENGE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // MD3 standard interactive Home Pill simulation
                Box(
                    modifier = Modifier
                        .width(128.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                )
            }
        }
    }
}

fun generateSequence(level: Int): List<Int> {
    val size = when {
        level < 10 -> 3
        level < 20 -> 4
        level < 40 -> 5
        level < 60 -> 6
        level < 80 -> 7
        else -> 8
    }

    return List(size) {
        Random.nextInt(1, 10)
    }
}
