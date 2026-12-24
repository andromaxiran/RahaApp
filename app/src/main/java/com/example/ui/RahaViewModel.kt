package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CheckInEntity
import com.example.data.DailyMessage
import com.example.data.DailyMessageCatalog
import com.example.data.ExerciseLogEntity
import com.example.data.RahaDatabase
import com.example.data.RahaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab {
    HOME,
    EXERCISES,
    JOURNAL
}

enum class ExerciseType(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String
) {
    RELEASE_CANVAS(
        id = "release_canvas",
        title = "بوم رهایی",
        subtitle = "خط‌خطی کن و خشم را به برگ‌های شناور بسپار",
        durationLabel = "۱ تا ۳ دقیقه"
    ),
    WAVE_BREATHING(
        id = "wave_breathing",
        title = "تنفس موجی",
        subtitle = "هم‌نفس با موج اقیانوس و ریتم ۴-۷-۸ آرام شو",
        durationLabel = "۲ دقیقه"
    ),
    BUBBLE_POP(
        id = "bubble_pop",
        title = "حباب‌های تنش",
        subtitle = "با ترکاندن حباب‌های پاستلی تنش را خالی کن",
        durationLabel = "۱ دقیقه"
    ),
    THOUGHT_REFRAME(
        id = "thought_reframe",
        title = "کیمیای فکر",
        subtitle = "خشم پنهان را بشناس و به آرامش تبدیلش کن",
        durationLabel = "۲ دقیقه"
    )
}

data class RahaUiState(
    val currentTab: AppTab = AppTab.HOME,
    val activeExercise: ExerciseType? = null,
    val currentMessageIndex: Int = 0,
    val currentMessage: DailyMessage = DailyMessageCatalog.messages.first(),
    val isCurrentMessageSaved: Boolean = false,
    val savedMessageIds: List<Int> = emptyList(),
    val checkIns: List<CheckInEntity> = emptyList(),
    val exerciseLogs: List<ExerciseLogEntity> = emptyList(),
    val checkInIntensity: Int = 4,
    val selectedUnderlyingFeeling: String = "خستگی",
    val checkInNote: String = "",
    val snackbarMessage: String? = null
)

class RahaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RahaRepository(RahaDatabase.getInstance(application).rahaDao())

    private val initialDayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % DailyMessageCatalog.messages.size
    private val currentTab = MutableStateFlow(AppTab.HOME)
    private val activeExercise = MutableStateFlow<ExerciseType?>(null)
    private val messageIndex = MutableStateFlow(initialDayIndex)
    private val checkInIntensity = MutableStateFlow(4)
    private val selectedFeeling = MutableStateFlow("خستگی")
    private val checkInNote = MutableStateFlow("")
    private val snackbarMessage = MutableStateFlow<String?>(null)

    private data class NavigationState(
        val tab: AppTab,
        val exercise: ExerciseType?,
        val msgIdx: Int
    )

    private data class CheckInFormState(
        val intensity: Int,
        val feeling: String,
        val note: String,
        val snackbar: String?
    )

    private data class LocalFormState(
        val tab: AppTab,
        val exercise: ExerciseType?,
        val msgIdx: Int,
        val intensity: Int,
        val feeling: String,
        val note: String,
        val snackbar: String?
    )

    private val navStateFlow = combine(
        currentTab,
        activeExercise,
        messageIndex
    ) { tab, exercise, msgIdx ->
        NavigationState(tab = tab, exercise = exercise, msgIdx = msgIdx)
    }

    private val checkInFormFlow = combine(
        checkInIntensity,
        selectedFeeling,
        checkInNote,
        snackbarMessage
    ) { intensity, feeling, note, snackbar ->
        CheckInFormState(
            intensity = intensity,
            feeling = feeling,
            note = note,
            snackbar = snackbar
        )
    }

    private val formFlow = combine(navStateFlow, checkInFormFlow) { nav, checkIn ->
        LocalFormState(
            tab = nav.tab,
            exercise = nav.exercise,
            msgIdx = nav.msgIdx,
            intensity = checkIn.intensity,
            feeling = checkIn.feeling,
            note = checkIn.note,
            snackbar = checkIn.snackbar
        )
    }

    val uiState: StateFlow<RahaUiState> = combine(
        formFlow,
        repository.checkIns,
        repository.exerciseLogs,
        repository.savedMessageIds
    ) { form, checkIns, logs, savedIds ->
        val safeIdx = Math.floorMod(form.msgIdx, DailyMessageCatalog.messages.size)
        val msg = DailyMessageCatalog.messages[safeIdx]
        RahaUiState(
            currentTab = form.tab,
            activeExercise = form.exercise,
            currentMessageIndex = safeIdx,
            currentMessage = msg,
            isCurrentMessageSaved = savedIds.contains(msg.id),
            savedMessageIds = savedIds,
            checkIns = checkIns,
            exerciseLogs = logs,
            checkInIntensity = form.intensity,
            selectedUnderlyingFeeling = form.feeling,
            checkInNote = form.note,
            snackbarMessage = form.snackbar
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RahaUiState(
            currentMessageIndex = initialDayIndex,
            currentMessage = DailyMessageCatalog.messages[initialDayIndex]
        )
    )

    fun selectTab(tab: AppTab) {
        currentTab.value = tab
    }

    fun openExercise(exercise: ExerciseType) {
        activeExercise.value = exercise
    }

    fun closeExercise() {
        activeExercise.value = null
    }

    fun showNextDailyMessage() {
        messageIndex.value = (messageIndex.value + 1) % DailyMessageCatalog.messages.size
    }

    fun showPreviousDailyMessage() {
        messageIndex.value = Math.floorMod(messageIndex.value - 1, DailyMessageCatalog.messages.size)
    }

    fun toggleBookmarkCurrentMessage() {
        val current = uiState.value.currentMessage
        val isSaved = uiState.value.isCurrentMessageSaved
        viewModelScope.launch {
            repository.toggleSavedMessage(current.id, isSaved)
            snackbarMessage.value = if (isSaved) {
                "پیام از فهرست برگزیده‌ها برداشته شد"
            } else {
                "پیام در دفترچه برگزیده‌ها ذخیره شد"
            }
        }
    }

    fun toggleBookmarkMessageById(messageId: Int, currentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSavedMessage(messageId, currentlySaved)
        }
    }

    fun updateCheckInIntensity(intensity: Int) {
        checkInIntensity.value = intensity.coerceIn(1, 10)
    }

    fun updateSelectedFeeling(feeling: String) {
        selectedFeeling.value = feeling
    }

    fun updateCheckInNote(note: String) {
        checkInNote.value = note
    }

    fun saveCheckIn() {
        val intensity = checkInIntensity.value
        val feeling = selectedFeeling.value
        val note = checkInNote.value
        viewModelScope.launch {
            repository.logCheckIn(intensity, feeling, note)
            checkInNote.value = ""
            snackbarMessage.value = "حال‌وهوای شما در دفترچه ثبت شد"
        }
    }

    fun logCompletedExercise(
        exercise: ExerciseType,
        durationSeconds: Int,
        calmNote: String
    ) {
        viewModelScope.launch {
            repository.logExercise(
                exerciseId = exercise.id,
                exerciseTitle = exercise.title,
                durationSeconds = durationSeconds,
                calmNote = calmNote
            )
            snackbarMessage.value = "آفرین! تمرین «${exercise.title}» با موفقیت ثبت شد"
        }
    }

    fun deleteCheckIn(id: Int) {
        viewModelScope.launch {
            repository.deleteCheckIn(id)
        }
    }

    fun deleteExerciseLog(id: Int) {
        viewModelScope.launch {
            repository.deleteExerciseLog(id)
        }
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }
}
