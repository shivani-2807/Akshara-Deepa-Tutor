package com.example.aksharadeepatutor.model

data class Chapter(
    val chapterName: String,
    var completed: Boolean = false,
    var score: Int = 0
)