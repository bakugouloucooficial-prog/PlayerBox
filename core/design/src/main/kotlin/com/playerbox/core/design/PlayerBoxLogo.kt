package com.playerbox.core.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp

@Composable
fun PlayerBoxLogo(
    markSize: Dp,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(markSize / 4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Decorativo: o nome ao lado já é lido pelo leitor de tela.
        Image(
            painter = painterResource(R.drawable.pb_mark),
            contentDescription = null,
            modifier = Modifier.size(markSize),
        )
        BasicText(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = PbColors.OnDark)) { append("PLAYER ") }
                withStyle(SpanStyle(color = PbColors.PurpleLight)) { append("BOX") }
            },
            style = textStyle,
            maxLines = 1,
        )
    }
}
