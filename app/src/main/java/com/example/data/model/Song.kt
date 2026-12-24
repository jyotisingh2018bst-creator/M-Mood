package com.example.data.model

import com.google.firebase.firestore.DocumentId

data class Song(
    @DocumentId val id: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val artworkUrl: String = "",
    val audioUrl: String = "",
    val duration: String = "3:30",
    val genre: String = "Pop",
    val language: String = "English",
    val mood: String = "Happy",
    val playbackSource: String = "M Mood",
    val rightsStatus: String = "Licensed",
    var isLiked: Boolean = false
)

data class Playlist(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val createdBy: String = "M Mood Official",
    val songIds: List<String> = emptyList(),
    val isPublic: Boolean = true
)

data class UserProfile(
    @DocumentId val uid: String = "",
    val displayName: String = "Music Lover",
    val email: String = "user@mmood.com",
    val photoURL: String = "",
    val listeningTimeMinutes: Int = 142,
    val favoriteGenres: List<String> = listOf("Pop", "Bollywood", "Lo-Fi", "Bhakti")
)
