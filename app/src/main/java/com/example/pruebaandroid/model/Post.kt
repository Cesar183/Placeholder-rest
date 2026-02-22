package com.example.pruebaandroid.model

data class Post(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String,
    val isLocallyCreated: Boolean = false
)
