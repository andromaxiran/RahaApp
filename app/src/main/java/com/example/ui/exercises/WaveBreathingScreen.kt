package com.example.ui.exercises

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.toPersianDigits
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

private enum class BreathPhase(val label: String) {
    INHALE("دم عمیق بکش..."),
    HOLD("نفس را نگه دار..."),
    EXHALE("آرام بیرون بده...")
}

private enum class BreathPattern(
    val title: String,
    val inhaleSec: Int,
    val holdSec: Int,
    val exhaleSec: Int
) {
    CALM_478("ریتم ۴-۷-۸ آرام‌ساز", 4, 7, 8),
    BOX_444("ریتم ۴-۴-۴ متعادل", 4, 4, 4)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaveBreathingScreen(
    onCompleteExercise: (durationSeconds: Int, note: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val haptic = LocalHapticFeedback.current
    var pattern by remember { mutableStateOf(BreathPattern.CALM_478) }
    var isRunning by remember { mutableStateOf(true) }
    var phase by remember { mutableStateOf(BreathPhase.INHALE) }
    var secondsLeft by remember { mutableIntStateOf(pattern.inhaleSec) }
    var completedCycles by remember { mutableIntStateOf(0) }
    val startTimeMs = remember { System.currentTimeMillis() }

    LaunchedEffect(pattern) {
        phase = BreathPhase.INHALE
        secondsLeft = pattern.inhaleSec
    }

    LaunchedEffect(isRunning, pattern) {
        while (isRunning) {
            delay(1000L)
            if (secondsLeft > 1) {
                secondsLeft -= 1
            } else {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                when (phase) {
                    BreathPhase.INHALE -> {
                        phase = BreathPhase.HOLD
                        secondsLeft = pattern.holdSec
                    }
                    BreathPhase.HOLD -> {
                        phase = BreathPhase.EXHALE
                        secondsLeft = pattern.exhaleSec
                    }
                    BreathPhase.EXHALE -> {
                        completedCycles += 1
                        phase = BreathPhase.INHALE
                        secondsLeft = pattern.inhaleSec
                    }
                }
            }
        }
    }

    val targetExpansion = when (phase) {
        BreathPhase.INHALE -> 1f
        BreathPhase.HOLD -> 1f
        BreathPhase.EXHALE -> 0.42f
    }
    val orbExpansion by animateFloatAsState(
        targetValue = targetExpansion,
        animationSpec = tween(durationMillis = 900),
        label = "breath_orb"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "wave_motion")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تنفس موجی اقیانوس") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("wave_breathing_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BreathPattern.entries.forEach { item ->
                    FilterChip(
                        selected = pattern == item,
                        onClick = { pattern = item },
                        label = { Text(item.title) },
                        modifier = Modifier.testTag("breath_pattern_${item.name}")
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .weight(1f),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Organic rising/falling ocean wave
                        val baseWaveY = h * (0.76f - orbExpansion * 0.24f)
                        val wavePath1 = Path().apply {
                            moveTo(0f, h)
                            lineTo(0f, baseWaveY)
                            var x = 0f
                            while (x <= w) {
                                val y = baseWaveY + sin((x / w) * 2.5f * PI.toFloat() + waveOffset) * 22f
                                lineTo(x, y)
                                x += 12f
                            }
                            lineTo(w, h)
                            close()
                        }
                        drawPath(wavePath1, color = primaryContainer.copy(alpha = 0.75f))

                        val wavePath2 = Path().apply {
                            moveTo(0f, h)
                            lineTo(0f, baseWaveY + 26f)
                            var x = 0f
                            while (x <= w) {
                                val y = baseWaveY + 26f + sin((x / w) * 3f * PI.toFloat() - waveOffset) * 16f
                                lineTo(x, y)
                                x += 12f
                            }
                            lineTo(w, h)
                            close()
                        }
                        drawPath(wavePath2, color = primaryColor.copy(alpha = 0.25f))

                        // Central breathing aura orb
                        val center = Offset(w / 2f, h * 0.42f)
                        val maxRadius = (minOf(w, h) * 0.30f)
                        val currentRadius = maxRadius * orbExpansion

                        drawCircle(
                            color = tertiaryColor.copy(alpha = 0.14f),
                            radius = currentRadius * 1.28f,
                            center = center
                        )
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.22f),
                            radius = currentRadius * 1.12f,
                            center = center
                        )
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.85f),
                            radius = currentRadius,
                            center = center
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 52.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = secondsLeft.toPersianDigits(),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = phase.label,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "چرخه‌های کامل‌شده: ${completedCycles.toPersianDigits()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { isRunning = !isRunning },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("toggle_breathing_button")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isRunning) "توقف موقت" else "ادامه تنفس")
                }

                Button(
                    onClick = {
                        val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000L)
                            .toInt()
                            .coerceAtLeast(15)
                        onCompleteExercise(
                            elapsedSec,
                            "${completedCycles.toPersianDigits()} چرخه ${pattern.title} انجام شد"
                        )
                        onBack()
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("finish_breathing_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثبت آرامش")
                }
            }
        }
    }
}
