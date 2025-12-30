package com.example.fountofhopebible.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fountofhopebible.utils.JesusAttributes
import kotlinx.coroutines.delay
import kotlin.random.Random

const val TRAIL_LENGTH = 15
const val FONT_SIZE = 14

@Composable
fun MatrixEffect(modifier: Modifier = Modifier) {
    val matrixChars = "アァカサタナハマヤャラワガザダバパイィキシチニヒミリヰギジヂビピウゥクスツヌフムユュルグズブヅプエェケセテネヘメレヱゲゼデベペオォコソトノホモヨョロヲゴゾドボポヴッン0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ~!@#$%^&*()_-+=ᜀᜁᜂᜃᜄᜅᜆᜇᜈᜉᜊᜋᜌᜎᜏᜐᜑ"

    var overlays by remember { mutableStateOf<List<Overlay>>(emptyList()) }
    val infiniteTransition = rememberInfiniteTransition(label = "matrixTransition")

    // This is a simplified version of the drop animation
    val dropAnimation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing)
        ),
        label = "dropAnimation"
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    LaunchedEffect(Unit) {
        while (true) {
            val randomAttribute = JesusAttributes.random()
            val newOverlay = Overlay(
                id = System.currentTimeMillis().toString(),
                text = randomAttribute,
                left = (Random.nextFloat() * 200 - 100).dp, // Simplified positioning
                top = (Random.nextFloat() * 400).dp,
                fontSize = (Random.nextFloat() * 18 + 10).sp,
                color = primaryColor
            )
            overlays = listOf(newOverlay)
            delay(3500) // Stay time + fade out time
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Simplified matrix rain effect
        for (i in 0..20) {
            Column(
                modifier = Modifier.offset(x = (i * 20).dp, y = ((dropAnimation * 1000) % 1000).dp)
            ) {
                repeat(TRAIL_LENGTH) {
                    Text(
                        text = matrixChars.random().toString(),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 1f - (it.toFloat() / TRAIL_LENGTH)),
                        fontSize = FONT_SIZE.sp
                    )
                }
            }
        }

        // Overlays
        overlays.forEach { overlay ->
            Text(
                text = overlay.text,
                color = overlay.color,
                fontSize = overlay.fontSize,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .offset(x = overlay.left, y = overlay.top)
                    .alpha(if (System.currentTimeMillis() % 7000 < 2000) 1f else 0f) // Simplified fade in/out
            )
        }
    }
}

data class Overlay(
    val id: String,
    val text: String,
    val left: Dp,
    val top: Dp,
    val fontSize: TextUnit,
    val color: Color
)
