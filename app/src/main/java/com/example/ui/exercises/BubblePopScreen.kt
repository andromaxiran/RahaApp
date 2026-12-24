package com.example.ui.exercises

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VazirmatnFontFamily
import com.example.ui.toPersianDigits
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

private data class TensionBubble(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val label: String,
    val color: Color
)

private data class PopBurst(
    val x: Float,
    val y: Float,
    val color: Color,
    var progress: Float = 0f
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BubblePopScreen(
    onCompleteExercise: (durationSeconds: Int, note: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val bubbles = remember { mutableStateListOf<TensionBubble>() }
    val bursts = remember { mutableStateListOf<PopBurst>() }
    var poppedCount by remember { mutableIntStateOf(0) }
    var frameTick by remember { mutableIntStateOf(0) }
    val startTimeMs = remember { System.currentTimeMillis() }

    val affirmations = remember {
        listOf(
            "نفس عمیق بکش، تو از خشمت بزرگ‌تری",
            "این فشار همین الان سبک‌تر شد",
            "حق داری مکث کنی و به خودت برسی",
            "شانه‌هایت را رها کن، جایت امن است",
            "آرامش قدم‌به‌قدم برمی‌گردد",
            "لازم نیست همه چیز را همین الان حل کنی"
        )
    }
    var currentAffirmation by remember { mutableStateOf("روی حباب‌های تنش بزن تا بترکند") }

    fun spawnBubbles(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return
        bubbles.clear()
        val labels = listOf("تنش", "عجله", "فشار", "خستگی", "دلخوری", "هیاهو", "خشم", "نگرانی", "بی‌صبری", "سخت‌گیری")
        val colors = listOf(
            Color(0xFFDF9278),
            Color(0xFF5E806E),
            Color(0xFF7C9299),
            Color(0xFFE5B874)
        )
        val rng = Random(System.currentTimeMillis())
        val minDim = minOf(size.width, size.height).toFloat()
        labels.forEachIndexed { idx, word ->
            val radius = (minDim * (0.095f + rng.nextFloat() * 0.035f)).coerceIn(64f, 118f)
            val safeW = (size.width - radius * 2).coerceAtLeast(10f)
            val safeH = (size.height - radius * 2).coerceAtLeast(10f)
            bubbles.add(
                TensionBubble(
                    id = idx,
                    x = radius + rng.nextFloat() * safeW,
                    y = radius + rng.nextFloat() * safeH,
                    vx = (rng.nextFloat() - 0.5f) * 3.2f,
                    vy = (rng.nextFloat() - 0.5f) * 3.2f,
                    radius = radius,
                    label = word,
                    color = colors[idx % colors.size]
                )
            )
        }
    }

    LaunchedEffect(canvasSize) {
        if (canvasSize.width > 0 && canvasSize.height > 0 && bubbles.isEmpty()) {
            spawnBubbles(canvasSize)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            if (canvasSize.width > 0 && canvasSize.height > 0) {
                for (b in bubbles) {
                    b.x += b.vx
                    b.y += b.vy
                    if (b.x - b.radius < 0f && b.vx < 0f) b.vx = -b.vx
                    if (b.x + b.radius > canvasSize.width && b.vx > 0f) b.vx = -b.vx
                    if (b.y - b.radius < 0f && b.vy < 0f) b.vy = -b.vy
                    if (b.y + b.radius > canvasSize.height && b.vy > 0f) b.vy = -b.vy
                }
            }
            val iter = bursts.iterator()
            while (iter.hasNext()) {
                val burst = iter.next()
                burst.progress += 0.07f
                if (burst.progress >= 1f) iter.remove()
            }
            frameTick += 1
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("حباب‌های تنش") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("bubble_pop_back")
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            ) {
                AnimatedContent(
                    targetState = currentAffirmation,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "affirmation_change"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .weight(1f)
                    .onSizeChanged { canvasSize = it }
                    .testTag("bubble_pop_canvas"),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { tap ->
                                    val hit = bubbles.lastOrNull { b ->
                                        hypot(tap.x - b.x, tap.y - b.y) <= b.radius * 1.15f
                                    }
                                    if (hit != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        bubbles.remove(hit)
                                        bursts.add(PopBurst(hit.x, hit.y, hit.color))
                                        poppedCount += 1
                                        currentAffirmation = affirmations[poppedCount % affirmations.size]
                                    }
                                }
                            }
                    ) {
                        // Read frameTick so Canvas invalidates at 60fps
                        val tick = frameTick
                        if (tick >= 0) {
                            bubbles.forEach { b ->
                                drawCircle(
                                    color = b.color.copy(alpha = 0.24f),
                                    radius = b.radius,
                                    center = Offset(b.x, b.y)
                                )
                                drawCircle(
                                    color = b.color.copy(alpha = 0.72f),
                                    radius = b.radius,
                                    center = Offset(b.x, b.y),
                                    style = Stroke(width = 4f)
                                )
                                drawBubbleLabel(textMeasurer, b)
                            }
                            bursts.forEach { burst ->
                                val r = 24f + burst.progress * 88f
                                val alpha = (1f - burst.progress).coerceIn(0f, 1f)
                                drawCircle(
                                    color = burst.color.copy(alpha = alpha),
                                    radius = r,
                                    center = Offset(burst.x, burst.y),
                                    style = Stroke(width = 6f * alpha)
                                )
                            }
                        }
                    }

                    if (bubbles.isEmpty() && poppedCount > 0) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "همه حباب‌های تنش ترکیدند!",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "می‌توانی دوباره حباب بسازی یا این لحظه آرامش را ثبت کنی.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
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
                    onClick = { spawnBubbles(canvasSize) },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("respawn_bubbles_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حباب‌های تازه")
                }

                Button(
                    onClick = {
                        val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000L)
                            .toInt()
                            .coerceAtLeast(10)
                        onCompleteExercise(
                            elapsedSec,
                            "${poppedCount.toPersianDigits()} حباب تنش رها شد"
                        )
                        onBack()
                    },
                    enabled = poppedCount > 0,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("finish_bubbles_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثبت (${poppedCount.toPersianDigits()})")
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBubbleLabel(
    textMeasurer: TextMeasurer,
    bubble: TensionBubble
) {
    val result = textMeasurer.measure(
        text = bubble.label,
        style = TextStyle(
            fontFamily = VazirmatnFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = bubble.color
        )
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(
            bubble.x - result.size.width / 2f,
            bubble.y - result.size.height / 2f
        )
    )
}
