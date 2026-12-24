package com.example.ui.exercises

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ThoughtReframeScreen(
    onCompleteExercise: (durationSeconds: Int, note: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val haptic = LocalHapticFeedback.current
    var triggerText by remember { mutableStateOf("") }
    var selectedNeed by remember { mutableStateOf("نیاز به استراحت و سکوت") }
    var transformed by remember { mutableStateOf(false) }
    val startTimeMs = remember { System.currentTimeMillis() }

    val needsMap = mapOf(
        "نیاز به استراحت و سکوت" to "من الان خسته‌ام و ذهنم نیاز به مکث دارد؛ نیازی نیست با عجله واکنش نشان دهم.",
        "نیاز به شنیده‌شدن" to "می‌توانم با صدای آرام و جملات روشن خواسته خود را بگویم تا بهتر درک شوم.",
        "نیاز به احترام و مرز" to "مرزبندی محترمانه قدرت من است؛ با آرامش نه گفتن، ارزش من را بیشتر حفظ می‌کند.",
        "نگرانی از آینده" to "آنچه در کنترل من است فقط قدم آرام بعدی است؛ طوفان فکری را به زمان می‌سپارم.",
        "فشار بیش از حد" to "همه کارها قرار نیست هم‌زمان تمام شوند؛ یک کار کوچک انجام می‌دهم و نفسی تازه می‌کنم."
    )

    val compassionatePhrase = needsMap[selectedNeed].orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("کیمیای فکر") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("thought_reframe_back")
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (transformed) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    }
                )
            ) {
                AnimatedContent(
                    targetState = transformed,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "reframe_card_state"
                ) { isDone ->
                    if (!isDone) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "۱. چه چیزی الان خشم تو را بیدار کرد؟",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            OutlinedTextField(
                                value = triggerText,
                                onValueChange = { triggerText = it },
                                placeholder = { Text("مثلاً: حرف تند همکارم یا ترافیک سنگین...") },
                                minLines = 2,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reframe_trigger_input")
                            )

                            Text(
                                text = "۲. زیر این عصبانیت، نیاز واقعی تو چیست؟",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                needsMap.keys.forEach { need ->
                                    FilterChip(
                                        selected = selectedNeed == need,
                                        onClick = { selectedNeed = need },
                                        label = { Text(need) },
                                        modifier = Modifier.testTag("need_chip_$need")
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "جمله آرامش‌بخش پیشنهادی:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = compassionatePhrase,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    transformed = true
                                },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("transform_thought_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("تبدیل به جمله آرام")
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "فکر خشمگین به آرامش تبدیل شد",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            if (triggerText.isNotBlank()) {
                                Text(
                                    text = "محرک: $triggerText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "«$compassionatePhrase»",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000L)
                                        .toInt()
                                        .coerceAtLeast(15)
                                    val summary = if (triggerText.isBlank()) {
                                        "$selectedNeed ← $compassionatePhrase"
                                    } else {
                                        "$triggerText ← $compassionatePhrase"
                                    }
                                    onCompleteExercise(elapsedSec, summary)
                                    onBack()
                                },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("save_reframe_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ذخیره در دفترچه رهایی")
                            }
                        }
                    }
                }
            }
        }
    }
}
