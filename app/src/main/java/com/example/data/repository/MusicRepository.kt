package com.example.data.repository

import com.example.data.model.Playlist
import com.example.data.model.Song
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class MusicRepository(private val db: FirebaseFirestore?) {

    val sampleSongs = listOf(
        Song(
            id = "song_1",
            title = "Blinding Lights Neon",
            artist = "The Weeknd Vibe",
            album = "Liquid Glass Sessions",
            artworkUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500&auto=format&fit=crop&q=60",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            duration = "3:20",
            genre = "Synthwave",
            language = "English",
            mood = "Workout",
            playbackSource = "M Mood",
            rightsStatus = "Licensed"
        ),
        Song(
            id = "song_2",
            title = "Shiva Tandav Stotram",
            artist = "Bhakti Special Choir",
            album = "Divine Power Vol 1",
            artworkUrl = "https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=500&auto=format&fit=crop&q=60",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            duration = "4:45",
            genre = "Devotional",
            language = "Sanskrit",
            mood = "Bhakti",
            playbackSource = "M Mood",
            rightsStatus = "Licensed"
        ),
        Song(
            id = "song_3",
            title = "Tum Hi Ho Romantic Acoustic",
            artist = "Arijit Style",
            album = "Bollywood Love Melodies",
            artworkUrl = "https://images.unsplash.com/photo-1494232410401-ad00d5433cfa?w=500&auto=format&fit=crop&q=60",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            duration = "4:12",
            genre = "Romantic",
            language = "Hindi",
            mood = "Romantic",
            playbackSource = "M Mood",
            rightsStatus = "Licensed"
        ),
        Song(
            id = "song_4",
            title = "Desi Party Anthem",
            artist = "Badshah Vibe",
            album = "Club Mumbai 2026",
            artworkUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=500&auto=format&fit=crop&q=60",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            duration = "3:05",
            genre = "Dance",
            language = "Hindi",
            mood = "Party",
            playbackSource = "M Mood",
            rightsStatus = "Licensed"
        ),
        Song(
            id = "song_5",
            title = "Lo-Fi Rain & Coffee",
            artist = "Chill Study Club",
            album = "Midnight Focus",
            artworkUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&auto=format&fit=crop&q=60",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            duration = "3:50",
            genre = "Lo-Fi",
            language = "Instrumental",
            mood = "Relaxing",
            playbackSource = "M Mood",
            rightsStatus = "Licensed"
        ),
        Song(
            id = "song_6",
            title = "Meditation Om Chant",
            artist = "Zen Master",
            album = "Inner Peace",
            artworkUrl = "https://images.unsplash.com/photo-1506126613408-eca07ce68773?w=500&auto=format&fit=crop&q=60",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
            duration = "5:00",
            genre = "Meditation",
            language = "Sanskrit",
            mood = "Meditation",
            playbackSource = "M Mood",
            rightsStatus = "Licensed"
        ),
        Song(
            id = "song_7",
            title = "Happy Summer Vibes",
            artist = "Sunshine Band",
            album = "Joyful Morning",
            artworkUrl = "https://images.unsplash.com/photo-1526478806334-5fd488fcaabc?w=500&auto=format&fit=crop&q=60",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
            duration = "3:15",
            genre = "Pop",
            language = "English",
            mood = "Happy",
            playbackSource = "M Mood",
            rightsStatus = "Licensed"
        ),
        Song(
            id = "song_8",
            title = "Melancholy Piano",
            artist = "Sadie Stream",
            album = "Solitude",
            artworkUrl = "https://images.unsplash.com/photo-1520523839891-508fc8261c6a?w=500&auto=format&fit=crop&q=60",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            duration = "4:00",
            genre = "Classical",
            language = "Instrumental",
            mood = "Sad",
            playbackSource = "M Mood",
            rightsStatus = "Licensed"
        )
    )

    val samplePlaylists = listOf(
        Playlist(
            id = "pl_1",
            name = "Bollywood Hits 2026",
            description = "Top chartbusters and fresh romantic anthems",
            coverUrl = "https://images.unsplash.com/photo-1494232410401-ad00d5433cfa?w=500&auto=format&fit=crop&q=60",
            songIds = listOf("song_3", "song_4")
        ),
        Playlist(
            id = "pl_2",
            name = "Bhakti Special Divine",
            description = "Soulful bhajans and powerful stotras",
            coverUrl = "https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=500&auto=format&fit=crop&q=60",
            songIds = listOf("song_2", "song_6")
        ),
        Playlist(
            id = "pl_3",
            name = "Workout Energy Boost",
            description = "High tempo beats to crush your goals",
            coverUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500&auto=format&fit=crop&q=60",
            songIds = listOf("song_1", "song_4")
        )
    )

    suspend fun fetchSongs(): List<Song> {
        return try {
            if (db != null) {
                val snapshot = db.collection("songs").get().await()
                val firestoreSongs = snapshot.toObjects(Song::class.java)
                if (firestoreSongs.isNotEmpty()) firestoreSongs else sampleSongs
            } else {
                sampleSongs
            }
        } catch (e: Exception) {
            sampleSongs
        }
    }

    suspend fun fetchPlaylists(): List<Playlist> {
        return try {
            if (db != null) {
                val snapshot = db.collection("playlists").get().await()
                val firestorePlaylists = snapshot.toObjects(Playlist::class.java)
                if (firestorePlaylists.isNotEmpty()) firestorePlaylists else samplePlaylists
            } else {
                samplePlaylists
            }
        } catch (e: Exception) {
            samplePlaylists
        }
    }

    suspend fun addSongToFirestore(song: Song): Boolean {
        return try {
            if (db != null) {
                db.collection("songs").document(song.id.ifEmpty { "song_${System.currentTimeMillis()}" }).set(song).await()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
