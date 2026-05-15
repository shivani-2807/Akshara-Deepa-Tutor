package com.example.aksharadeepatutor.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class ChapterEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val chapterName: String,

    val subjectName: String,

    val completed: Boolean,

    val score: Int
)