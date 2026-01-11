package com.example.conferenceapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "participants")
data class ParticipantEntity(
    @PrimaryKey val userId: Int,
    val fullName: String,
    val title: String,     // Prof, Dr, Student
    val regType: Int,      // 1 Full, 2 Student, 3 None
    val photoUri: String?  // "content://..." string
)
