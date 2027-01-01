package com.playerbox.ui.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PosterArt
import com.playerbox.core.model.MediaItem

private val CardShape = RoundedCornerShape(12.dp)

@Composable
internal fun TvMediaCard(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.width(140.dp),
        shape = ClickableSurfaceDefaults.shape(shape = CardShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = PbColors.Surface,
            contentColor = PbColors.OnDark,
            focusedContainerColor = PbColors.SurfaceVariant,
            focusedContentColor = PbColors.OnDark,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.08f),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(BorderStroke(3.dp, PbColors.PurpleLight), shape = CardShape),
        ),
    ) {
        Box(Modifier.fillMaxWidth().height(200.dp)) {
            PosterArt(item.id, Modifier.matchParentSize(), item.cover)
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color(0xCC000000)),
                ),
            )
            Text(
                item.title,
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Botão usado no menu lateral e nas ações. */
@Composable
internal fun TvButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(shape = CardShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) PbColors.PurpleDark else Color.Transparent,
            contentColor = PbColors.OnDark,
            focusedContainerColor = PbColors.Purple,
            focusedContentColor = PbColors.OnDark,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), fontSize = 16.sp)
    }
}
