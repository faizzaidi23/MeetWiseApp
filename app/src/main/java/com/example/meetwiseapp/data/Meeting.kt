package com.example.meetwiseapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.util.Date

@Entity(tableName = "meetings")
@TypeConverters(Converters::class)
data class Meeting(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val dateTime: Date,
    val notes: List<String> = emptyList(),
    val isRecording: Boolean = false,
    val recordingPath: String = "",
    val recordingDuration: Long = 0 // in seconds
)

