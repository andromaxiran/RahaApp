package com.example.data

import kotlinx.coroutines.flow.Flow

class RahaRepository(private val dao: RahaDao) {
    val checkIns: Flow<List<CheckInEntity>> = dao.getAllCheckIns()
    val exerciseLogs: Flow<List<ExerciseLogEntity>> = dao.getAllExerciseLogs()
    val savedMessageIds: Flow<List<Int>> = dao.getSavedMessageIds()

    suspend fun logCheckIn(intensity: Int, underlyingFeeling: String, note: String) {
        dao.insertCheckIn(
            CheckInEntity(
                intensity = intensity,
                underlyingFeeling = underlyingFeeling,
                note = note.trim()
            )
        )
    }

    suspend fun deleteCheckIn(id: Int) {
        dao.deleteCheckIn(id)
    }

    suspend fun logExercise(
        exerciseId: String,
        exerciseTitle: String,
        durationSeconds: Int,
        calmNote: String
    ) {
        dao.insertExerciseLog(
            ExerciseLogEntity(
                exerciseId = exerciseId,
                exerciseTitle = exerciseTitle,
                durationSeconds = durationSeconds,
                calmNote = calmNote.trim()
            )
        )
    }

    suspend fun deleteExerciseLog(id: Int) {
        dao.deleteExerciseLog(id)
    }

    suspend fun toggleSavedMessage(messageId: Int, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.unsaveMessage(messageId)
        } else {
            dao.saveMessage(SavedMessageEntity(messageId = messageId))
        }
    }
}
