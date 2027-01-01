package com.playerbox.app.player

import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import java.util.Locale

/** Uma faixa que o vídeo realmente oferece. */
internal class TrackOption(
    val group: Tracks.Group,
    val index: Int,
    val label: String,
) {
    val selected: Boolean get() = group.isTrackSelected(index)
}

private fun options(tracks: Tracks, type: Int): List<Pair<Tracks.Group, Int>> =
    tracks.groups.filter { it.type == type }.flatMap { group ->
        (0 until group.length).filter { group.isTrackSupported(it) }.map { group to it }
    }

/** Um item por resolução. Vídeos .mp4 costumam ter só uma. */
internal fun videoOptions(tracks: Tracks): List<TrackOption> =
    options(tracks, C.TRACK_TYPE_VIDEO)
        .map { (group, index) -> Triple(group, index, group.getTrackFormat(index).height) }
        .filter { it.third > 0 }
        .distinctBy { it.third }
        .sortedBy { it.third }
        .map { (group, index, height) -> TrackOption(group, index, "${height}p") }

internal fun audioOptions(tracks: Tracks): List<TrackOption> = named(tracks, C.TRACK_TYPE_AUDIO, "Áudio")

internal fun textOptions(tracks: Tracks): List<TrackOption> = named(tracks, C.TRACK_TYPE_TEXT, "Legenda")

private fun named(tracks: Tracks, type: Int, fallback: String): List<TrackOption> =
    options(tracks, type).mapIndexed { position, (group, index) ->
        val format = group.getTrackFormat(index)
        val language = format.language
            ?.takeIf { it != "und" }
            ?.let { Locale.forLanguageTag(it).getDisplayName(Locale.forLanguageTag("pt-BR")) }
        TrackOption(group, index, format.label ?: language ?: "$fallback ${position + 1}")
    }

private fun Player.choose(option: TrackOption, type: Int) {
    trackSelectionParameters = trackSelectionParameters.buildUpon()
        .setTrackTypeDisabled(type, false)
        .setOverrideForType(TrackSelectionOverride(option.group.mediaTrackGroup, option.index))
        .build()
}

internal fun qualityChoices(player: Player, tracks: Tracks): List<PlayerOption> {
    val automatic = player.trackSelectionParameters.overrides.keys.none { it.type == C.TRACK_TYPE_VIDEO }
    val auto = PlayerOption("Qualidade", "Automática", automatic) {
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            .build()
    }
    return listOf(auto) + videoOptions(tracks).map { option ->
        PlayerOption("Qualidade", option.label, !automatic && option.selected) {
            player.choose(option, C.TRACK_TYPE_VIDEO)
        }
    }
}

internal fun audioAndTextChoices(player: Player, tracks: Tracks): List<PlayerOption> {
    val audio = audioOptions(tracks).map { option ->
        PlayerOption("Áudio", option.label, option.selected) { player.choose(option, C.TRACK_TYPE_AUDIO) }
    }
    val texts = textOptions(tracks)
    if (texts.isEmpty()) return audio
    val off = PlayerOption("Legendas", "Desligadas", texts.none { it.selected }) {
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
    }
    return audio + off + texts.map { option ->
        PlayerOption("Legendas", option.label, option.selected) { player.choose(option, C.TRACK_TYPE_TEXT) }
    }
}
