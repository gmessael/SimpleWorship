package com.simpleworship.app.ui.components

import android.graphics.Typeface
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.simpleworship.app.data.model.DisplaySettings
import com.simpleworship.app.data.model.FontStyleOption
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.data.model.TextPosition
import java.io.File
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import coil.request.videoFrameMillis

@Composable
fun SlideOutputCanvas(
    state: LivePresentationState,
    modifier: Modifier = Modifier,
    previewScaleFactor: Float = 1f,
    enableVideoPlayback: Boolean = true
) {
    val settings = state.displaySettings

    Box(
        modifier = modifier
            .background(Color.Black)
    ) {
        if (!state.isBlackScreen) {
            // 1. Background Layer
            MediaBackgroundLayer(
                uri = state.activeMediaUri,
                mediaType = state.activeMediaType,
                enableVideoPlayback = enableVideoPlayback,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Dimmer Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(
                            alpha = settings.backgroundDimmer.coerceIn(
                                0f,
                                0.92f
                            )
                        )
                    )
            )

            // 3. Lyrics / Bible Verse Text
            val displayText = if (state.isClearText) "" else state.currentText
            val transitionMs = settings.transitionDurationMs.coerceAtLeast(0)

            val contentAlignment = when (settings.textPosition) {
                TextPosition.CENTER -> Alignment.Center
                TextPosition.LOWER_THIRD -> Alignment.BottomCenter
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (settings.textPosition == TextPosition.LOWER_THIRD) {
                            Modifier.background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Black.copy(alpha = 0.65f)
                                    )
                                )
                            )
                        } else Modifier
                    )
                    .padding(
                        horizontal = (32f * previewScaleFactor).coerceAtLeast(12f).dp,
                        vertical = if (settings.textPosition == TextPosition.LOWER_THIRD) {
                            (28f * previewScaleFactor).coerceAtLeast(10f).dp
                        } else {
                            (20f * previewScaleFactor).coerceAtLeast(8f).dp
                        }
                    ),
                contentAlignment = contentAlignment
            ) {
                Crossfade(
                    targetState = displayText,
                    animationSpec = tween(durationMillis = transitionMs),
                    label = "slide_text_pure_crossfade"
                ) { targetText ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (targetText.isNotBlank()) {
                            StyledWorshipText(
                                text = targetText,
                                settings = settings,
                                scaleFactor = previewScaleFactor
                            )
                        }
                    }
                }
            }
        }



        // 4. Alert / Running Text Overlay
        AnimatedVisibility(
            visible = state.isAlertActive && state.alertText.isNotBlank(),
            enter = fadeIn(tween(220)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(220)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    horizontal = (24f * previewScaleFactor).coerceAtLeast(8f).dp,
                    vertical = (16f * previewScaleFactor).coerceAtLeast(6f).dp
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFE30613),
                                Color(0xFF301000),
                                Color(0xFFB30613)
                            )
                        ),
                        shape = RoundedCornerShape((12f * previewScaleFactor).coerceAtLeast(6f).dp)
                    )
                    .padding(
                        horizontal = (16f * previewScaleFactor).coerceAtLeast(8f).dp,
                        vertical = (10f * previewScaleFactor).coerceAtLeast(4f).dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((10f * previewScaleFactor).coerceAtLeast(4f).dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = null,
                    tint = Color(0xFFFACC15),
                    modifier = Modifier.size((22f * previewScaleFactor).coerceAtLeast(12f).dp)
                )
                Text(
                    text = state.alertText,
                    color = Color.White,
                    fontSize = (18f * previewScaleFactor).coerceAtLeast(9f).sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun MediaBackgroundLayer(
    uri: String,
    mediaType: MediaCategory,
    enableVideoPlayback: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    when {
        uri.startsWith("builtin://") -> {
            BuiltInWorshipBackground(id = uri, modifier = modifier)
        }
        mediaType == MediaCategory.VIDEO && enableVideoPlayback -> {
            LoopingVideoBackground(uri = uri, modifier = modifier)
        }
        mediaType == MediaCategory.VIDEO -> {
            val videoThumbRequest = remember(uri, context) {
                ImageRequest.Builder(context)
                    .data(uri)
                    .decoderFactory(VideoFrameDecoder.Factory())
                    .videoFrameMillis(0L) // ambil frame awal / thumbnail bawaan video
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = videoThumbRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        else -> {
            AsyncImage(
                model = uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
    }
}

@Composable
fun BuiltInWorshipBackground(
    id: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (id) {
            "builtin://sunset_hands" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A0E2E),
                            Color(0xFF6B2737),
                            Color(0xFFD97706),
                            Color(0xFF1F1209)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xAAFFEDD5),
                            Color(0x44F59E0B),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.45f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = size.maxDimension * 0.55f
                )
            }
            "builtin://blue_motion" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF020617),
                            Color(0xFF0F172A),
                            Color(0xFF0369A1),
                            Color(0xFF0C4A6E)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x7738BDF8), Color.Transparent),
                        center = Offset(size.width * 0.72f, size.height * 0.35f),
                        radius = size.maxDimension * 0.6f
                    ),
                    center = Offset(size.width * 0.72f, size.height * 0.35f),
                    radius = size.maxDimension * 0.6f
                )
            }
            "builtin://purple_ambient" -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0B0914),
                            Color(0xFF3B0764),
                            Color(0xFF7C3AED),
                            Color(0xFF1E103C)
                        ),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, 0f)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66C084FC), Color.Transparent),
                        center = Offset(size.width * 0.3f, size.height * 0.4f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.3f, size.height * 0.4f),
                    radius = size.maxDimension * 0.55f
                )
            }
            else -> {
                // builtin://cross_nature
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF064E3B),
                            Color(0xFF0F766E),
                            Color(0xFF1E293B),
                            Color(0xFF090D16)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66FDE68A), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.28f),
                        radius = size.maxDimension * 0.5f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.28f),
                    radius = size.maxDimension * 0.5f
                )
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun LoopingVideoBackground(
    uri: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
            volume = 0f
            playWhenReady = true
        }
    }

    LaunchedEffect(uri) {
        val parsed = runCatching { Uri.parse(uri) }.getOrNull()
        if (parsed != null) {
            exoPlayer.setMediaItem(MediaItem.fromUri(parsed))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                player = exoPlayer
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { view ->
            if (view.player != exoPlayer) {
                view.player = exoPlayer
            }
        },
        modifier = modifier
    )
}

@Composable
fun StyledWorshipText(
    text: String,
    settings: DisplaySettings,
    scaleFactor: Float = 1f
) {
    val fontFamily = remember(settings.fontStyle, settings.customFontPath) {
        resolveFontFamily(settings)
    }

    val fontWeight = when (settings.fontStyle) {
        FontStyleOption.SANS_SERIF_BOLD -> FontWeight.Bold
        FontStyleOption.SERIF_CLASSIC -> FontWeight.SemiBold
        FontStyleOption.CONDENSED -> FontWeight.Bold
        FontStyleOption.CUSTOM_TTF -> FontWeight.Normal
    }

    // Deteksi & pisahkan alamat ayat dari isi ayat
    val (bodyText, referenceText) = remember(text) {
        splitBibleReference(text)
    }

    val baseSize = settings.fontSizeSp.toFloat() * scaleFactor
    val scaledSize: TextUnit = if (settings.autoScaleText) {
        val lineCount = bodyText.lines().size
        val charCount = bodyText.length
        val factor = when {
            charCount > 180 || lineCount > 5 -> 0.72f
            charCount > 120 || lineCount > 4 -> 0.84f
            charCount > 80 -> 0.92f
            else -> 1f
        }
        (baseSize * factor).coerceAtLeast(10f).sp
    } else {
        baseSize.coerceAtLeast(10f).sp
    }

    val refSize: TextUnit = (scaledSize.value * 0.78f).coerceAtLeast(9f).sp

    val shadow = if (settings.dropShadow) {
        Shadow(
            color = Color.Black.copy(alpha = 0.88f),
            offset = Offset(
                2.5f * scaleFactor.coerceAtLeast(0.5f),
                3.5f * scaleFactor.coerceAtLeast(0.5f)
            ),
            blurRadius = 8f * scaleFactor.coerceAtLeast(0.5f)
        )
    } else null

    val lineHeight = (scaledSize.value * 1.28f).sp
    val textColor = Color(settings.textColorHex.toInt())
    val referenceColor = Color(0xFFFFD600) // Kuning emas cerah

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Teks Utama (Lirik Lagu atau Isi Ayat)
        Box(contentAlignment = Alignment.Center) {
            if (settings.blackOutline) {
                Text(
                    text = bodyText,
                    color = Color.Black,
                    fontSize = scaledSize,
                    lineHeight = lineHeight,
                    fontFamily = fontFamily,
                    fontWeight = fontWeight,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        drawStyle = Stroke(
                            width = (6f * scaleFactor).coerceAtLeast(2f),
                            join = StrokeJoin.Round
                        )
                    )
                )
            }
            Text(
                text = bodyText,
                color = textColor,
                fontSize = scaledSize,
                lineHeight = lineHeight,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                textAlign = TextAlign.Center,
                style = TextStyle(shadow = shadow)
            )
        }

        // 2. Alamat Ayat (hanya muncul jika terdeteksi sebagai ayat Alkitab)
        if (!referenceText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height((12f * scaleFactor).coerceAtLeast(4f).dp))

            Box(contentAlignment = Alignment.Center) {
                if (settings.blackOutline) {
                    Text(
                        text = referenceText,
                        color = Color.Black,
                        fontSize = refSize,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            drawStyle = Stroke(
                                width = (5f * scaleFactor).coerceAtLeast(1.5f),
                                join = StrokeJoin.Round
                            )
                        )
                    )
                }
                Text(
                    text = referenceText,
                    color = referenceColor,
                    fontSize = refSize,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    style = TextStyle(shadow = shadow)
                )
            }
        }
    }
}

/**
 * Memisahkan alamat ayat (contoh: "Yohanes 3:16", "1 Korintus 13:4-7", "— Yohanes 3:16")
 * jika berada di baris pertama atau baris terakhir.
 */
private fun splitBibleReference(rawText: String): Pair<String, String?> {
    val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.size < 2) return rawText to null

    // Regex untuk pola kitab + pasal:ayat (misal: "Yohanes 3:16", "1 Korintus 13:4-7", "Mazmur 23:1")
    val refRegex = Regex("""^[\s—–\-\(]*([1-3]\s+)?[A-Za-zÀ-ÿ\s\.]+\s+\d+:\d+(?:-\d+)?[\s\)\]]*$""")

    val firstLine = lines.first()
    val lastLine = lines.last()

    return when {
        // Jika alamat ayat ada di baris pertama -> pindahkan ke bawah
        refRegex.matches(firstLine) -> {
            val body = lines.drop(1).joinToString("\n")
            val ref = firstLine.trim(' ', '—', '–', '-', '(', ')')
            body to ref
        }
        // Jika alamat ayat sudah di baris terakhir -> tetap di bawah, tapi warnai kuning
        refRegex.matches(lastLine) -> {
            val body = lines.dropLast(1).joinToString("\n")
            val ref = lastLine.trim(' ', '—', '–', '-', '(', ')')
            body to ref
        }
        // Bukan ayat Alkitab (lirik lagu biasa) -> biarkan utuh seperti semula
        else -> rawText to null
    }
}

private fun resolveFontFamily(settings: DisplaySettings): FontFamily {
    return when (settings.fontStyle) {
        FontStyleOption.SANS_SERIF_BOLD -> FontFamily.SansSerif
        FontStyleOption.SERIF_CLASSIC -> FontFamily.Serif
        FontStyleOption.CONDENSED -> {
            val condensed = runCatching {
                Typeface.create("sans-serif-condensed", Typeface.BOLD)
            }.getOrNull()
            if (condensed != null) FontFamily(condensed) else FontFamily.SansSerif
        }
        FontStyleOption.CUSTOM_TTF -> {
            val path = settings.customFontPath
            if (!path.isNullOrBlank()) {
                val file = File(path)
                if (file.exists()) {
                    val tf = runCatching { Typeface.createFromFile(file) }.getOrNull()
                    if (tf != null) return FontFamily(tf)
                }
            }
            FontFamily.SansSerif
        }
    }
}
