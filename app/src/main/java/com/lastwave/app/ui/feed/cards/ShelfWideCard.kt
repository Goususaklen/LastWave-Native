/*
 * WideCard: 16:9 thumbnail + title + info line ("Channel • 73M views").
 */
package com.lastwave.app.ui.feed.cards

import com.lastwave.app.ui.skin.SkinCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest

/**
 * Wide 16:9 video card. Used when an item declares a rectangular aspect ratio.
 * Shares identical cover height and two-line text with square cards.
 */
@Composable
fun ShelfWideCard(
    title: String,
    infoLine: String,
    artworkUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onPlayClick: (() -> Unit)? = null,
    fallbackIcon: ImageVector = Icons.Rounded.PlayCircle,
    cardWidth: Dp = rememberWideCardWidth(),
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val coverHeight = rememberCoverHeight()
    val art = rememberArtworkCardWidth(artworkUrl, coverHeight, cardWidth)
    val widthPx = with(density) { art.width.roundToPx().coerceAtLeast(1) }
    val heightPx = with(density) { coverHeight.roundToPx().coerceAtLeast(1) }
    var loaded by remember(artworkUrl) { mutableStateOf(false) }
    var failed by remember(artworkUrl) { mutableStateOf(false) }
    val model = remember(artworkUrl, context, widthPx, heightPx) {
        ImageRequest.Builder(context)
            .data(artworkUrl?.let { if (it.startsWith("//")) "https:$it" else it })
            .size(widthPx, heightPx)
            .crossfade(300)
            .build()
    }
    Column(
        modifier = modifier
            .width(art.width)
            .cardPressable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Surface(
            shape = SkinCornerShape(CardTokens.coverCornerRadius),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 1.dp,
            modifier = Modifier.width(art.width).height(coverHeight),
        ) {
            // Album-art enrichment would replace this provider thumbnail with a square cover.
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!loaded) {
                    WideArtworkFallback(fallbackIcon, alpha = if (failed) 0.6f else 0.35f)
                }
                AsyncImage(
                    model = model,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    onSuccess = {
                        loaded = true
                        failed = false
                        val size = it.painter.intrinsicSize
                        if (size.width > 0f && size.height > 0f) art.onAspect(size.width / size.height)
                    },
                    onError = {
                        loaded = false
                        failed = true
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.height(CardTokens.coverToTextGap))
        CardTextArea(title = title, infoLine = infoLine)
    }
}

@Composable
private fun WideArtworkFallback(icon: ImageVector, alpha: Float) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
            modifier = Modifier.fillMaxSize(0.42f),
        )
    }
}
