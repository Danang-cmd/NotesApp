package com.example.notesapp.model

data class Note(
    val id: Int = 0,
    val title: String,
    val content: String,
    val category: String,
    val createdAt: String
)