package com.example.player

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import com.example.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MusicPlayerManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0)
    val currentPosition: StateFlow<Int> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0)
    val duration: StateFlow<Int> = _duration.asStateFlow()

    private val _isLooping = MutableStateFlow(false)
    val isLooping: StateFlow<Boolean> = _isLooping.asStateFlow()

    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    private var progressJob: Job? = null

    fun setQueue(songs: List<Song>, startIndex: Int = 0) {
        _queue.value = songs
        if (songs.isNotEmpty() && startIndex in songs.indices) {
            playSong(songs[startIndex])
        }
    }

    fun playSong(song: Song) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, Uri.parse(song.audioUrl))
                prepareAsync()
                setOnPreparedListener { mp ->
                    mp.start()
                    _duration.value = mp.duration
                    _isPlaying.value = true
                    _currentSong.value = song
                    startProgressTracker()
                }
                setOnCompletionListener {
                    playNext()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("MusicPlayer", "MediaPlayer error: $what, $extra")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e("MusicPlayer", "Error playing song", e)
        }
    }

    fun togglePlayPause() {
        mediaPlayer?.let { mp ->
            if (mp.isPlaying) {
                mp.pause()
                _isPlaying.value = false
                progressJob?.cancel()
            } else {
                mp.start()
                _isPlaying.value = true
                startProgressTracker()
            }
        } ?: run {
            _currentSong.value?.let { playSong(it) }
        }
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.seekTo(positionMs)
        _currentPosition.value = positionMs
    }

    fun playNext() {
        val q = _queue.value
        val current = _currentSong.value
        if (q.isNotEmpty() && current != null) {
            val currentIndex = q.indexOfFirst { it.id == current.id }
            val nextIndex = if (currentIndex != -1 && currentIndex < q.size - 1) currentIndex + 1 else 0
            playSong(q[nextIndex])
        } else if (q.isNotEmpty()) {
            playSong(q[0])
        }
    }

    fun playPrevious() {
        val q = _queue.value
        val current = _currentSong.value
        if (q.isNotEmpty() && current != null) {
            val currentIndex = q.indexOfFirst { it.id == current.id }
            val prevIndex = if (currentIndex > 0) currentIndex - 1 else q.size - 1
            playSong(q[prevIndex])
        }
    }

    fun toggleLoop() {
        val next = !_isLooping.value
        _isLooping.value = next
        mediaPlayer?.isLooping = next
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        try {
                            _currentPosition.value = mp.currentPosition
                        } catch (e: Exception) {
                            // Ignored if released
                        }
                    }
                }
                delay(500)
            }
        }
    }

    fun release() {
        progressJob?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
