package com.playerbox.app.player

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.playerbox.core.model.Episode
import kotlinx.coroutines.delay

private const val SEEK_STEP_MS = 10_000L
private const val HIDE_AFTER_MS = 4_000L

private enum class Panel { SPEED, QUALITY, AUDIO, EPISODES }

/** Player de vídeo para celular e TV, com controles próprios. */
@Composable
fun PlayerScreen(startUrl: String, seriesTitle: String = "", episodes: List<Episode> = emptyList()) {
    // Episódio atual; em filmes a lista é vazia e o link não muda.
    var url by rememberSaveable(startUrl) { mutableStateOf(startUrl) }
    val current = episodes.indexOfFirst { it.videoUrl == url }
    val next = if (current >= 0) episodes.getOrNull(current + 1) else null
    val title = episodes.getOrNull(current)?.let { "$seriesTitle  T${it.season} E${it.number}" } ?: seriesTitle

    val context = LocalContext.current
    val activity = LocalActivity.current
    val isTv = LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK ==
        Configuration.UI_MODE_TYPE_TELEVISION
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    var failed by remember(url) { mutableStateOf(false) }
    val exo = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }

    var playing by remember(url) { mutableStateOf(true) }
    var position by remember(url) { mutableLongStateOf(0L) }
    var duration by remember(url) { mutableLongStateOf(0L) }
    var buffered by remember(url) { mutableLongStateOf(0L) }
    var tracks by remember(url) { mutableStateOf(Tracks.EMPTY) }
    var videoHeight by remember(url) { mutableIntStateOf(0) }
    var speed by remember(url) { mutableFloatStateOf(1f) }
    var visible by remember { mutableStateOf(true) }
    var locked by remember { mutableStateOf(false) }
    var fill by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf<Panel?>(null) }
    var interaction by remember { mutableIntStateOf(0) }
    var brightness by remember { mutableFloatStateOf(0.5f) }
    var volume by remember {
        mutableFloatStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume)
    }
    val rootFocus = remember { FocusRequester() }
    val playFocus = remember { FocusRequester() }

    DisposableEffect(exo) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                failed = true
            }

            override fun onTracksChanged(newTracks: Tracks) {
                tracks = newTracks
            }
        }
        exo.addListener(listener)
        onDispose {
            exo.removeListener(listener)
            exo.release()
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { exo.pause() }
    FullscreenLandscape()

    // Atualiza tempo e estado do botão de tocar.
    LaunchedEffect(exo) {
        while (true) {
            playing = exo.playWhenReady && exo.playbackState != Player.STATE_ENDED
            position = exo.currentPosition.coerceAtLeast(0L)
            duration = exo.duration.coerceAtLeast(0L) // desconhecida vira zero
            buffered = exo.bufferedPosition.coerceAtLeast(0L)
            videoHeight = exo.videoSize.height
            delay(300)
        }
    }
    // Esconde os controles durante a reprodução.
    LaunchedEffect(visible, playing, panel, interaction) {
        if (visible && playing && panel == null) {
            delay(HIDE_AFTER_MS)
            visible = false
        }
    }
    // No controle remoto, o foco precisa estar em algum lugar.
    LaunchedEffect(visible, panel) {
        if (panel == null) {
            runCatching { if (visible && !locked) playFocus.requestFocus() else rootFocus.requestFocus() }
        }
    }

    fun touched() {
        interaction++
    }

    fun togglePlay() {
        if (exo.playbackState == Player.STATE_ENDED) {
            exo.seekTo(0)
            exo.play()
        } else if (exo.playWhenReady) {
            exo.pause()
        } else {
            exo.play()
        }
        playing = exo.playWhenReady
        touched()
    }

    fun seekTo(target: Long) {
        val end = if (duration > 0) duration else Long.MAX_VALUE
        val bounded = target.coerceIn(0L, end)
        exo.seekTo(bounded)
        position = bounded
        touched()
    }

    BackHandler(enabled = panel != null || locked) {
        if (panel != null) panel = null else locked = false
        visible = true
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                touched()
                when {
                    event.key == Key.Back -> false
                    event.key == Key.MediaPlayPause -> {
                        togglePlay()
                        true
                    }
                    !visible && panel == null -> {
                        when (event.key) {
                            Key.DirectionLeft -> seekTo(exo.currentPosition - SEEK_STEP_MS)
                            Key.DirectionRight -> seekTo(exo.currentPosition + SEEK_STEP_MS)
                            else -> visible = true
                        }
                        true
                    }
                    else -> false
                }
            }
            .focusRequester(rootFocus)
            .focusable(),
    ) {
        AndroidView(
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    useController = false
                    keepScreenOn = true
                    isFocusable = false
                    descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                }
            },
            update = { view ->
                view.player = exo // muda quando troca de episódio
                view.resizeMode = if (fill) {
                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                } else {
                    AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        PlayerControls(
            state = ControlsState(
                title = title,
                visible = visible,
                locked = locked,
                playing = playing,
                position = position,
                duration = duration,
                buffered = buffered,
                speed = speed,
                hasEpisodes = episodes.size > 1,
                hasNext = next != null,
                videoHeight = videoHeight,
                fill = fill,
                isTv = isTv,
                hasQualities = videoOptions(tracks).size > 1,
                hasAudioOrText = audioOptions(tracks).size > 1 || textOptions(tracks).isNotEmpty(),
                brightness = brightness,
                volume = volume,
            ),
            playFocus = playFocus,
            onToggleVisible = { visible = !visible },
            onBack = { (activity as? androidx.activity.ComponentActivity)?.onBackPressedDispatcher?.onBackPressed() },
            onTogglePlay = { togglePlay() },
            onSeekBy = { seekTo(exo.currentPosition + it) },
            onSeekTo = { seekTo(it) },
            onToggleFill = {
                fill = !fill
                touched()
            },
            onLock = { value ->
                locked = value
                visible = true
                touched()
            },
            onSpeed = { panel = Panel.SPEED },
            onEpisodes = { panel = Panel.EPISODES },
            onNext = {
                next?.let { url = it.videoUrl }
                touched()
            },
            onQuality = { panel = Panel.QUALITY },
            onAudio = { panel = Panel.AUDIO },
            onBrightness = { value ->
                brightness = value
                activity?.window?.setBrightness(value.coerceAtLeast(0.02f))
                touched()
            },
            onVolume = { value ->
                volume = value
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, (value * maxVolume).toInt(), 0)
                touched()
            },
        )

        panel?.let { open ->
            val options = when (open) {
                Panel.SPEED -> listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).map { value ->
                    PlayerOption("Velocidade", "${speedLabel(value)}x", value == speed) {
                        speed = value
                        exo.setPlaybackSpeed(value)
                    }
                }
                Panel.QUALITY -> qualityChoices(exo, tracks)
                Panel.AUDIO -> audioAndTextChoices(exo, tracks)
                Panel.EPISODES -> episodes.map { episode ->
                    PlayerOption(
                        "Temporada ${episode.season}",
                        "E${episode.number}  ${episode.title}",
                        episode.videoUrl == url,
                    ) { url = episode.videoUrl }
                }
            }
            OptionsPanel(options, onClose = { panel = null })
        }

        if (failed) {
            BasicText(
                "Não foi possível reproduzir este vídeo. Confira o link.",
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
                style = TextStyle(color = Color.White, fontSize = 18.sp),
            )
        }
    }
}

private fun speedLabel(value: Float): String =
    if (value % 1f == 0f) value.toInt().toString() else value.toString().replace('.', ',')

private fun Window.setBrightness(value: Float) {
    attributes = attributes.apply { screenBrightness = value }
}

/** Enquanto o player está aberto: tela deitada e sem as barras do sistema. */
@Composable
private fun FullscreenLandscape() {
    val activity: Activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        val previousOrientation = activity.requestedOrientation
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        activity.window.setSystemBarsVisible(false)
        onDispose {
            activity.window.setBrightness(-1f) // volta ao brilho do aparelho
            activity.requestedOrientation = previousOrientation
            activity.window.setSystemBarsVisible(true)
        }
    }
}

@Suppress("DEPRECATION") // systemUiVisibility é o caminho no Android 10 ou anterior.
private fun Window.setSystemBarsVisible(visible: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val controller = insetsController ?: return
        if (visible) {
            controller.show(WindowInsets.Type.systemBars())
        } else {
            controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsets.Type.systemBars())
        }
    } else {
        decorView.systemUiVisibility = if (visible) {
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        } else {
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }
}
