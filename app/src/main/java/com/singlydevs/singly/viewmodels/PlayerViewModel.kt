package com.singlydevs.singly.viewmodels

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.singlydevs.data.repository.YtRepository
import com.singlydevs.singly.PlaybackService
import com.singlydevs.singly.models.Track
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.measureTimedValue

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val ytRepository: YtRepository
) : ViewModel() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

//    private val _uiState = MutableStateFlow(PlayerUiState())
//    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    // === Подключение к сервису ===
    fun connect(context: Context) {
        if (mediaController != null) return

        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )

        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener({
            mediaController = controllerFuture?.get()
            mediaController?.addListener(playerListener)
            // можно сразу обновить uiState
        }, ContextCompat.getMainExecutor(context))
    }

    fun disconnect() {
        mediaController?.removeListener(playerListener)
        if (controllerFuture != null) MediaController.releaseFuture(controllerFuture!!)
        mediaController = null
        controllerFuture = null
    }

    val currentTrack = MutableStateFlow<Track?>(null)

    // === Управление воспроизведением ===
    fun playAudio(track: Track) {
        currentTrack.value = track
        viewModelScope.launch {
            val item = MediaItem.Builder()
                .setUri(ytRepository.getBestAudioUrl(track.ytVideoUrl))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.artist)
                        .setArtworkUri(Uri.parse(track.thumbnailUrl))
                        .build()
                )
                .build()

            mediaController?.apply {
                setMediaItem(item)
                prepare()
                play()
            }
        }
    }

    fun togglePlayPause() {
        mediaController?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
    }

    // Listener для обновления UI
    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
//            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            // buffering, ready, ended...
        }

        // можно слушать position через отдельный ticker / onEvents
    }

    override fun onCleared() {
        disconnect()
    }
}