package com.playerbox.app.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playerbox.core.design.PbColors

internal data class ControlsState(
    val title: String,
    val visible: Boolean,
    val locked: Boolean,
    val playing: Boolean,
    val position: Long,
    val duration: Long,
    val buffered: Long,
    val speed: Float,
    val videoHeight: Int,
    val hasEpisodes: Boolean,
    val hasNext: Boolean,
    val fill: Boolean,
    val isTv: Boolean,
    val hasQualities: Boolean,
    val hasAudioOrText: Boolean,
    val brightness: Float,
    val volume: Float,
)

internal class PlayerOption(
    val section: String,
    val label: String,
    val selected: Boolean,
    val choose: () -> Unit,
)

private val White = TextStyle(color = Color.White, fontSize = 14.sp)

@Composable
internal fun BoxScope.PlayerControls(
    state: ControlsState,
    playFocus: FocusRequester,
    onToggleVisible: () -> Unit,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleFill: () -> Unit,
    onLock: (Boolean) -> Unit,
    onSpeed: () -> Unit,
    onEpisodes: () -> Unit,
    onNext: () -> Unit,
    onQuality: () -> Unit,
    onAudio: () -> Unit,
    onBrightness: (Float) -> Unit,
    onVolume: (Float) -> Unit,
) {
    // Toque no vídeo mostra ou esconde os controles.
    val toggle by rememberUpdatedState(onToggleVisible)
    Box(
        Modifier
            .fillMaxSize()
            .background(if (state.visible && !state.locked) Color(0x80000000) else Color.Transparent)
            .pointerInput(Unit) { detectTapGestures { toggle() } },
    )
    if (!state.visible) return

    if (state.locked) {
        IconControl(
            "Destravar",
            icon = { lockIcon(open = false) },
            onClick = { onLock(false) },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp),
        )
        return
    }

    // Barra de cima
    Row(
        modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 32.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundControl("Voltar", 44, onBack) {
            val w = size.width
            val h = size.height
            drawLine(Color.White, Offset(w * 0.60f, h * 0.28f), Offset(w * 0.38f, h * 0.5f), 3.dp.toPx(), StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.38f, h * 0.5f), Offset(w * 0.60f, h * 0.72f), 3.dp.toPx(), StrokeCap.Round)
        }
        BasicText(
            state.title,
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            style = White.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        IconControl(
            if (state.fill) "Ajustar" else "Preencher",
            icon = { fillIcon() },
            onClick = onToggleFill,
        )
    }

    // Centro
    Row(
        modifier = Modifier.align(Alignment.Center),
        horizontalArrangement = Arrangement.spacedBy(64.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SeekControl(forward = false) { onSeekBy(-10_000L) }
        RoundControl(
            if (state.playing) "Pausar" else "Tocar",
            80,
            onTogglePlay,
            Modifier.focusRequester(playFocus),
        ) {
            val w = size.width
            val h = size.height
            if (state.playing) {
                val bar = Size(w * 0.11f, h * 0.44f)
                drawRect(Color.White, Offset(w * 0.33f, h * 0.28f), bar)
                drawRect(Color.White, Offset(w * 0.56f, h * 0.28f), bar)
            } else {
                val triangle = Path().apply {
                    moveTo(w * 0.36f, h * 0.26f)
                    lineTo(w * 0.74f, h * 0.5f)
                    lineTo(w * 0.36f, h * 0.74f)
                    close()
                }
                drawPath(triangle, Color.White)
            }
        }
        SeekControl(forward = true) { onSeekBy(10_000L) }
    }

    // Brilho e volume, só no celular (na TV o controle remoto cuida do volume).
    if (!state.isTv) {
        LevelBar("Brilho", { sunIcon() }, state.brightness, onBrightness, Modifier.align(Alignment.CenterStart).padding(start = 32.dp))
        LevelBar("Volume", { speakerIcon(muted = state.volume <= 0f) }, state.volume, onVolume, Modifier.align(Alignment.CenterEnd).padding(end = 32.dp))
    }

    // Barra de baixo
    Column(
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 32.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(clock(state.position), style = White.copy(fontSize = 12.sp))
            Timeline(state, onSeekBy, onSeekTo, Modifier.weight(1f).padding(horizontal = 16.dp))
            BasicText(clock(state.duration), style = White.copy(fontSize = 12.sp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            val speed = if (state.speed == 1f) "" else " " + state.speed.toString().replace('.', ',') + "x"
            IconControl("Velocidade$speed", icon = { speedIcon() }, onClick = onSpeed)
            IconControl(qualityLabel(state.videoHeight), icon = { qualityIcon() }, onClick = onQuality)
            if (!state.isTv) IconControl("Travar", icon = { lockIcon(open = true) }, onClick = { onLock(true) })
            if (state.hasAudioOrText) IconControl("Áudio e legendas", icon = { subtitlesIcon() }, onClick = onAudio)
            if (state.hasEpisodes) IconControl("Episódios", icon = { episodesIcon() }, onClick = onEpisodes)
            if (state.hasNext) IconControl("Próximo", icon = { nextIcon() }, onClick = onNext)
        }
    }
}

private fun qualityLabel(height: Int): String = when {
    height <= 0 -> "Qualidade"
    height >= 1080 -> "FHD ${height}P"
    height >= 720 -> "HD ${height}P"
    else -> "SD ${height}P"
}

private fun clock(milliseconds: Long): String {
    val total = milliseconds / 1000
    return "%d:%02d:%02d".format(total / 3600, total / 60 % 60, total % 60)
}

/** Botão redondo desenhado; ganha contorno quando o controle remoto está sobre ele. */
@Composable
private fun RoundControl(
    description: String,
    sizeDp: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    draw: DrawScope.() -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Canvas(
        modifier
            .size(sizeDp.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(CircleShape)
            .background(if (focused) PbColors.Purple else Color.Transparent)
            .clickable(onClickLabel = description, onClick = onClick),
        onDraw = draw,
    )
}

@Composable
private fun SeekControl(forward: Boolean, onClick: () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        RoundControl(if (forward) "Avançar 10 segundos" else "Voltar 10 segundos", 60, onClick) {
            drawArc(
                color = Color.White,
                startAngle = if (forward) -40f else -80f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(size.width * 0.12f, size.height * 0.12f),
                size = Size(size.width * 0.76f, size.height * 0.76f),
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        BasicText(if (forward) "+10" else "-10", style = White.copy(fontSize = 13.sp))
    }
}

/** Botão com ícone e nome; destacado quando o controle remoto está sobre ele. */
@Composable
private fun IconControl(
    label: String,
    icon: DrawScope.() -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(8.dp))
            .background(if (focused) PbColors.Purple else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(22.dp), onDraw = icon)
        BasicText(label, style = White, maxLines = 1)
    }
}

/** Linha do tempo: toque, arraste ou use esquerda/direita no controle remoto. */
@Composable
private fun Timeline(state: ControlsState, onSeekBy: (Long) -> Unit, onSeekTo: (Long) -> Unit, modifier: Modifier) {
    var focused by remember { mutableStateOf(false) }
    val duration by rememberUpdatedState(state.duration)
    val seek by rememberUpdatedState(onSeekTo)

    fun target(x: Float, width: Int): Long = (duration * (x / width).coerceIn(0f, 1f)).toLong()

    Canvas(
        modifier
            .height(32.dp)
            .onFocusChanged { focused = it.isFocused }
            .onKeyEvent { event ->
                val step = when (event.key) {
                    Key.DirectionLeft -> -10_000L
                    Key.DirectionRight -> 10_000L
                    else -> return@onKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) onSeekBy(step)
                true
            }
            .focusable()
            .pointerInput(Unit) {
                detectTapGestures { if (duration > 0) seek(target(it.x, size.width)) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    if (duration > 0) seek(target(change.position.x, size.width))
                }
            },
    ) {
        val y = size.height / 2
        val stroke = 4.dp.toPx()
        fun fraction(value: Long) = if (state.duration > 0) (value.toFloat() / state.duration).coerceIn(0f, 1f) else 0f
        drawLine(Color(0x55FFFFFF), Offset(0f, y), Offset(size.width, y), stroke, StrokeCap.Round)
        drawLine(Color(0x88FFFFFF), Offset(0f, y), Offset(size.width * fraction(state.buffered), y), stroke, StrokeCap.Round)
        val x = size.width * fraction(state.position)
        drawLine(PbColors.PurpleLight, Offset(0f, y), Offset(x, y), stroke, StrokeCap.Round)
        drawCircle(Color.White, radius = (if (focused) 10.dp else 7.dp).toPx(), center = Offset(x, y))
    }
}

/** Barra vertical de arrastar, usada para brilho e volume. */
@Composable
private fun LevelBar(label: String, icon: DrawScope.() -> Unit, value: Float, onChange: (Float) -> Unit, modifier: Modifier) {
    val change by rememberUpdatedState(onChange)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(26.dp).semantics { contentDescription = label }, onDraw = icon)
        Spacer(Modifier.height(8.dp))
        Canvas(
            Modifier
                .width(40.dp)
                .height(130.dp)
                .pointerInput(Unit) {
                    detectTapGestures { change((1f - it.y / size.height).coerceIn(0f, 1f)) }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { pointer, _ ->
                        change((1f - pointer.position.y / size.height).coerceIn(0f, 1f))
                    }
                },
        ) {
            val width = 6.dp.toPx()
            val left = (size.width - width) / 2
            val radius = CornerRadius(width / 2)
            val level = size.height * value.coerceIn(0f, 1f)
            drawRoundRect(Color(0x55FFFFFF), Offset(left, 0f), Size(width, size.height), radius)
            drawRoundRect(Color.White, Offset(left, size.height - level), Size(width, level), radius)
        }
    }
}

/** Painel lateral de opções (velocidade, qualidade, áudio e legendas). */
@Composable
internal fun BoxScope.OptionsPanel(options: List<PlayerOption>, onClose: () -> Unit) {
    val close by rememberUpdatedState(onClose)
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }

    // Toque fora do painel fecha.
    Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { close() } })
    Column(
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .fillMaxHeight()
            .width(300.dp)
            .background(Color(0xF214121F))
            .pointerInput(Unit) { detectTapGestures { } }
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        options.forEachIndexed { index, option ->
            if (index == 0 || options[index - 1].section != option.section) {
                BasicText(option.section, style = White.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold))
            }
            var focused by remember { mutableStateOf(false) }
            val shape = RoundedCornerShape(10.dp)
            BasicText(
                if (option.selected) "✓  ${option.label}" else option.label,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (index == 0) Modifier.focusRequester(first) else Modifier)
                    .onFocusChanged { focused = it.isFocused }
                    .clip(shape)
                    .background(if (focused) PbColors.Purple else Color(0xFF232130))
                    .border(1.dp, if (option.selected) PbColors.PurpleLight else Color.Transparent, shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        option.choose()
                        close()
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                style = White.copy(color = if (option.selected) PbColors.PurpleLight else Color.White),
            )
        }
    }
}
