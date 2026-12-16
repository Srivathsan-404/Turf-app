package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import com.example.ui.theme.SoftLavenderBg

@Composable
fun OptimizedTurfImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    targetWidth: Dp,
    targetHeight: Dp,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderColor: Color = SoftLavenderBg,
    crossfadeMillis: Int = 180
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val widthPx = with(density) { targetWidth.roundToPx().coerceAtLeast(1) }
    val heightPx = with(density) { targetHeight.roundToPx().coerceAtLeast(1) }

    val imageRequest = remember(context, drawableRes, widthPx, heightPx, crossfadeMillis) {
        ImageRequest.Builder(context)
            .data(drawableRes)
            .size(widthPx, heightPx)
            .scale(Scale.FILL)
            .crossfade(crossfadeMillis)
            .build()
    }

    val placeholder = remember(placeholderColor) { ColorPainter(placeholderColor) }

    AsyncImage(
        model = imageRequest,
        contentDescription = contentDescription,
        contentScale = contentScale,
        placeholder = placeholder,
        error = placeholder,
        modifier = modifier
    )
}
