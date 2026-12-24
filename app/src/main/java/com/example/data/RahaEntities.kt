package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "check_ins")
data class CheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val intensity: Int,
    val underlyingFeeling: String,
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercise_logs")
data class ExerciseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exerciseId: String,
    val exerciseTitle: String,
    val durationSeconds: Int,
    val calmNote: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_messages")
data class SavedMessageEntity(
    @PrimaryKey val messageId: Int,
    val savedAt: Long = System.currentTimeMillis()
)
