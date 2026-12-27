package com.example.shoutbox

import kotlinx.serialization.Serializable

// Jeden wpis z serwisu. Opisujemy tylko pola, których aplikacja używa –
// nieznane klucze pomija Json { ignoreUnknownKeys = true } w ShoutboxApi.kt.
@Serializable
data class Message(
    val id: String,
    val content: String,
    val login: String,
    val date: String
)