package com.singlydevs.singly.viewmodels

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.singlydevs.data.repository.local.trackRepository.TrackRepository
import com.singlydevs.data.repository.remote.ytRepository.YtRepository
import com.singlydevs.singly.PlaybackService
import com.singlydevs.singly.models.Track
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.schabi.newpipe.extractor.timeago.patterns.`is`
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val ytRepository: YtRepository,
    private val trackRepository: TrackRepository
) : ViewModel() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val _mediaController = MutableStateFlow<MediaController?>(null)
    val mediaController = _mediaController.asStateFlow()
    val mediaMetadata = MutableStateFlow<MediaMetadata?>(null)

    val averageColorDarken = MutableStateFlow<Color?>(null)
    val averageColor = MutableStateFlow<Color?>(null)

    val currentTrackBitmap = MutableStateFlow<Bitmap?>(null)

    val currentTrackPosition = MutableStateFlow(0L)
    val currentTrackDuration = MutableStateFlow(0L)
    val isPlaying = MutableStateFlow(false)

    // === Подключение к сервису ===
    fun connect(context: Context) {
        if (_mediaController.value != null) return

        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )

        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener({
            _mediaController.value = controllerFuture?.get()
            _mediaController.value?.addListener(playerListener)
            // можно сразу обновить uiState
        }, ContextCompat.getMainExecutor(context))
    }

    fun disconnect() {
        _mediaController.value?.removeListener(playerListener)
        if (controllerFuture != null) MediaController.releaseFuture(controllerFuture!!)
        _mediaController.value = null
        controllerFuture = null
    }

    val currentTrack = MutableStateFlow<Track?>(null)

    // === Управление воспроизведением ===
    fun playAudio(track: Track) {
        Log.d("TEST","loading audio")
        currentTrack.value = track
        viewModelScope.launch {
            val item = MediaItem.Builder()
                .setUri(ytRepository.getBestAudioUrl(track.ytVideoUrl))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.artist)
                        .setDescription(track.bestThumbnailUrl) // нет, я не сошел с ума, просто так удобнее
                        .setArtworkUri(Uri.parse(track.smallestThumbnailUrl))
                        .build()
                )
                .build()

            _mediaController.value?.apply {
                setMediaItem(item)
                prepare()
                play()
            }
            Log.d("TEST","playing")
        }
    }

    // Listener для обновления UI
    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
//            _uiState.update { it.copy(isPlaying = isPlaying) }
            this@PlayerViewModel.isPlaying.value = isPlaying
        }

        override fun onEvents(player: Player, events: Player.Events) {
            currentTrackDuration.value  = player.duration.coerceAtLeast(0L)
            currentTrackPosition.value  = player.currentPosition.coerceAtLeast(0L)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            // buffering, ready, ended...
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            this@PlayerViewModel.mediaMetadata.value = mediaMetadata
        }

        // можно слушать position через отдельный ticker / onEvents
    }

    override fun onCleared() {
        disconnect()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val isCurrentTrackLiked: StateFlow<Boolean> = currentTrack
        .flatMapLatest { track ->
            if (track == null) {
                flowOf(false)
            } else {
                isTrackLiked(track)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )


    private fun isTrackLiked(track: Track): Flow<Boolean> {
        return trackRepository.isTrackLiked(track.toDatabaseEntity())
    }

    fun changeFavoriteStatus(track: Track) {
        viewModelScope.launch {
            trackRepository.addOrDeleteFromFavoritesTrack(track.toDatabaseEntity())
        }
    }
}