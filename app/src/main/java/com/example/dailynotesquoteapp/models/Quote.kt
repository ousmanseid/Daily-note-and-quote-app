package com.example.dailynotesquoteapp.models

import java.io.Serializable

data class Quote(
    val content: String,
    val author: String
) : Serializable
