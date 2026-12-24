package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.data.model.UserProfile
import com.example.data.repository.MusicRepository
import com.example.player.MusicPlayerManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val firestoreDb: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance(application.getString(com.example.R.string.firestore_database_id))
    } catch (e: Exception) {
        null
    }

    private val repository = MusicRepository(firestoreDb)
    val playerManager = MusicPlayerManager(application)

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _likedSongIds = MutableStateFlow<Set<String>>(emptySet())
    val likedSongIds: StateFlow<Set<String>> = _likedSongIds.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _selectedMood = MutableStateFlow<String?>(null)
    val selectedMood: StateFlow<String?> = _selectedMood.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _currentScreen = MutableStateFlow("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _isPlayerFullScreen = MutableStateFlow(false)
    val isPlayerFullScreen: StateFlow<Boolean> = _isPlayerFullScreen.asStateFlow()

    init {
        loadData()
        checkAuth()
    }

    private fun loadData() {
        viewModelScope.launch {
            _songs.value = repository.fetchSongs()
            _playlists.value = repository.fetchPlaylists()
        }
    }

    private fun checkAuth() {
        val authUser = FirebaseAuth.getInstance().currentUser
        if (authUser != null) {
            _userProfile.value = UserProfile(
                uid = authUser.uid,
                displayName = authUser.displayName ?: "Music Fan",
                email = authUser.email ?: "user@mmood.com",
                photoURL = authUser.photoUrl?.toString() ?: ""
            )
        }
    }

    fun setScreen(screen: String) {
        _currentScreen.value = screen
    }

    fun setPlayerFullScreen(fullscreen: Boolean) {
        _isPlayerFullScreen.value = fullscreen
    }

    fun setSelectedMood(mood: String?) {
        _selectedMood.value = mood
        if (mood != null) {
            _currentScreen.value = "explore"
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleLike(songId: String) {
        val current = _likedSongIds.value.toMutableSet()
        if (current.contains(songId)) {
            current.remove(songId)
        } else {
            current.add(songId)
        }
        _likedSongIds.value = current
    }

    fun addNewSong(title: String, artist: String, album: String, audioUrl: String, mood: String, genre: String, language: String) {
        viewModelScope.launch {
            val newSong = Song(
                id = "song_${System.currentTimeMillis()}",
                title = title,
                artist = artist,
                album = album,
                artworkUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&auto=format&fit=crop&q=60",
                audioUrl = audioUrl,
                mood = mood,
                genre = genre,
                language = language
            )
            repository.addSongToFirestore(newSong)
            loadData()
        }
    }

    fun playSong(song: Song) {
        playerManager.playSong(song)
        playerManager.setQueue(_songs.value, _songs.value.indexOfFirst { it.id == song.id })
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
