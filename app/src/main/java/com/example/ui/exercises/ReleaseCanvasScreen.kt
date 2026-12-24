package com.example.ui.exercises

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.toPersianDigits
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private data class DrawnStroke(
    val points: List<Offset>,
    val color: Color,
    val widthPx: Float
)

private data class DissolveParticle(
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val phaseOffset: Float
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReleaseCanvasScreen(
    onCompleteExercise: (durationSeconds: Int, note: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val haptic = LocalHapticFeedback.current
    val strokes = remember { mutableStateListOf<DrawnStroke>() }
    val activePoints = remember { mutableStateListOf<Offset>() }
    val particles = remember { mutableStateListOf<DissolveParticle>() }

    var isDissolving by remember { mutableStateOf(false) }
    var dissolveProgress by remember { mutableFloatStateOf(0f) }
    var releaseCount by remember { mutableIntStateOf(0) }
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    var selectedStrokeIndex by remember { mutableIntStateOf(1) }
    val startTimeMs = remember { System.currentTimeMillis() }

    val palette = listOf(
        Color(0xFFD96B52) to "خشم گرم",
        Color(0xFF3E4A42) to "فکر سنگین",
        Color(0xFF5E806E) to "آرامش مریم‌گلی"
    )
    val widths = listOf(10f to "باریک", 20f to "متوسط", 34f to "ضخیم")

    LaunchedEffect(isDissolving) {
        if (isDissolving) {
            dissolveProgress = 0f
            val steps = 48
            for (i in 1..steps) {
                dissolveProgress = i / steps.toFloat()
                delay(24L)
            }
            particles.clear()
            isDissolving = false
            releaseCount += 1
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("بوم رهایی") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("release_canvas_back")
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
            Text(
                text = "تمام تنش و عصبانیتت را بدون سانسور روی این بوم خط‌خطی کن، بعد با یک لمس به هوا بسپارش.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 560.dp)
            )

            // Color and stroke controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    palette.forEachIndexed { idx, (color, label) ->
                        val isSelected = selectedColorIndex == idx
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            3.dp,
                                            MaterialTheme.colorScheme.onBackground,
                                            CircleShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { selectedColorIndex = idx }
                                .testTag("brush_color_$idx")
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    widths.forEachIndexed { idx, (_, label) ->
                        FilterChip(
                            selected = selectedStrokeIndex == idx,
                            onClick = { selectedStrokeIndex = idx },
                            label = { Text(label) },
                            modifier = Modifier.testTag("brush_width_$idx")
                        )
                    }
                }
            }

            // Interactive Drawing Canvas
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .weight(1f)
                    .testTag("release_drawing_canvas"),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 1.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(selectedColorIndex, selectedStrokeIndex, isDissolving) {
                                if (isDissolving) return@pointerInput
                                detectDragGestures(
                                    onDragStart = { start ->
                                        activePoints.clear()
                                        activePoints.add(start)
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        activePoints.add(change.position)
                                    },
                                    onDragEnd = {
                                        if (activePoints.isNotEmpty()) {
                                            strokes.add(
                                                DrawnStroke(
                                                    points = activePoints.toList(),
                                                    color = palette[selectedColorIndex].first,
                                                    widthPx = widths[selectedStrokeIndex].first
                                                )
                                            )
                                            activePoints.clear()
                                        }
                                    },
                                    onDragCancel = {
                                        activePoints.clear()
                                    }
                                )
                            }
                    ) {
                        val activeColor = palette[selectedColorIndex].first
                        val activeWidth = widths[selectedStrokeIndex].first

                        fun drawPointList(pts: List<Offset>, color: Color, widthPx: Float) {
                            if (pts.size == 1) {
                                drawCircle(color = color, radius = widthPx / 2f, center = pts.first())
                            } else if (pts.size > 1) {
                                val path = Path().apply {
                                    moveTo(pts[0].x, pts[0].y)
                                    for (i in 1 until pts.size) {
                                        lineTo(pts[i].x, pts[i].y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = color,
                                    style = Stroke(
                                        width = widthPx,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }

                        if (!isDissolving) {
                            strokes.forEach { stroke ->
                                drawPointList(stroke.points, stroke.color, stroke.widthPx)
                            }
                            if (activePoints.isNotEmpty()) {
                                drawPointList(activePoints, activeColor, activeWidth)
                            }
                        } else {
                            particles.forEach { p ->
                                val t = dissolveProgress
                                val x = p.startX + p.vx * t + sin(t * 7f + p.phaseOffset) * 26f
                                val y = p.startY + p.vy * t - 180f * t
                                val alpha = (1f - t).coerceIn(0f, 1f)
                                val blendedColor = if (t > 0.45f) {
                                    Color(0xFF5E806E).copy(alpha = alpha)
                                } else {
                                    p.color.copy(alpha = alpha)
                                }
                                drawCircle(
                                    color = blendedColor,
                                    radius = p.radius * (1f - t * 0.45f),
                                    center = Offset(x, y)
                                )
                            }
                        }
                    }

                    // Helpful overlay prompt when empty
                    androidx.compose.animation.AnimatedVisibility(
                        visible = strokes.isEmpty() && activePoints.isEmpty() && !isDissolving,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (releaseCount == 0) {
                                    "با انگشتت اینجا بکش و خط‌خطی کن"
                                } else {
                                    "عالی بود! ذهن و بومت دوباره سبک و صاف شد"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Bottom Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (strokes.isEmpty() || isDissolving) return@Button
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        particles.clear()
                        val rng = Random(System.currentTimeMillis())
                        strokes.forEach { stroke ->
                            val step = (stroke.points.size / 14).coerceAtLeast(1)
                            for (i in stroke.points.indices step step) {
                                val pt = stroke.points[i]
                                particles.add(
                                    DissolveParticle(
                                        startX = pt.x,
                                        startY = pt.y,
                                        vx = rng.nextFloat() * 140f - 70f,
                                        vy = rng.nextFloat() * -120f - 20f,
                                        radius = (stroke.widthPx * 0.42f).coerceIn(5f, 16f),
                                        color = stroke.color,
                                        phaseOffset = rng.nextFloat() * 6.28f
                                    )
                                )
                            }
                        }
                        strokes.clear()
                        activePoints.clear()
                        isDissolving = true
                    },
                    enabled = strokes.isNotEmpty() && !isDissolving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("dissolve_canvas_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("رَها کن و محو کن")
                }

                if (releaseCount > 0) {
                    Button(
                        onClick = {
                            val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000L)
                                .toInt()
                                .coerceAtLeast(15)
                            onCompleteExercise(
                                elapsedSec,
                                "${releaseCount.toPersianDigits()} بار تنش روی بوم تخلیه و رها شد"
                            )
                            onBack()
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("finish_release_canvas_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ثبت رهایی")
                    }
                }
            }
        }
    }
}
