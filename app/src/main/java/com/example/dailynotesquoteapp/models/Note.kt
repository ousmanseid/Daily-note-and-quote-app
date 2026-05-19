package com.example.dailynotesquoteapp.models

import java.io.Serializable

data class Note(
    val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: String
) : Serializable
