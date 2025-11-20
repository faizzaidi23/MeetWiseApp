package com.example.meetwiseapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.meetwiseapp.data.AppDatabase
import com.example.meetwiseapp.data.Meeting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MeetingViewModel(application: Application) : AndroidViewModel(application) {
    private val meetingDao = AppDatabase.getDatabase(application).meetingDao()
    val allMeetings: Flow<List<Meeting>> = meetingDao.getAllMeetings()

    fun insertMeeting(meeting: Meeting) {
        viewModelScope.launch {
            meetingDao.insertMeeting(meeting)
        }
    }

    fun updateMeeting(meeting: Meeting) {
        viewModelScope.launch {
            meetingDao.updateMeeting(meeting)
        }
    }

    fun deleteMeeting(meeting: Meeting) {
        viewModelScope.launch {
            meetingDao.deleteMeeting(meeting)
        }
    }

    suspend fun getMeetingById(id: Long): Meeting? {
        return meetingDao.getMeetingById(id)
    }
}

