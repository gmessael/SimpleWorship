package com.simpleworship.app.data.model

import android.os.Build
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AnimatedLyricStage(
    text: String,
    slideKey: Any,
    style: SongVisualStyle,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 38.sp,
    textColor: Color = Color.White
) {
    val motion = style.motion
    val fontStyle = style.font
    val preset = MotionRegistry.byId(motion.presetId)
    val duration = (preset.defaultDurationMs / motion.speed.coerceIn(0.6f, 1.6f)).toInt()
    val amp = motion.intensity.coerceIn(0.2f, 1f)
    val lines = remember(text) { text.split("\n") }

    val baseTextColor = remember(fontStyle.textColorHex, textColor) {
        parseHexColor(fontStyle.textColorHex, textColor)
    }
    val accentTextColor = remember(fontStyle.accentColorHex) {
        parseHexColor(fontStyle.accentColorHex, Color(0xFFFFE047))
    }

    val isChunky3d = preset.id == "chunky-3d"
    val chunkyBreathColor = if (isChunky3d) {
        val infiniteTransition = rememberInfiniteTransition(label = "chunky3d_color")
        infiniteTransition.animateColor(
            initialValue = Color(0xFFFFE047),
            targetValue = Color.White,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "chunky3d_breathColor"
        ).value
    } else {
        Color(0xFFFFE047)
    }
    val chunkyBreathScale = if (isChunky3d) {
        val infiniteTransition = rememberInfiniteTransition(label = "chunky3d_scale")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "chunky3d_breathScale"
        ).value
    } else {
        1f
    }

    val shadow = when (preset.id) {
        "neon-night" -> Shadow(Color(0xFF00E5FF), Offset(0f, 0f), 22f)
        "retro-vhs" -> Shadow(Color(0xFFFF2A85), Offset(4f, 0f), 6f)
        "comic-boom" -> Shadow(Color(0xFF111111), Offset(6f, 6f), 0f)
        "spotlight-strobe" -> Shadow(Color.White.copy(alpha = 0.72f), Offset(0f, 0f), 24f)
        "aurora-drift" -> Shadow(Color(0xFF7CE8FF).copy(alpha = 0.65f), Offset(0f, 2f), 20f)
        "amber-hymnal" -> Shadow(Color(0xFFFFB74D).copy(alpha = 0.50f), Offset(0f, 4f), 18f)
        "halo-reveal", "modern-glow", "beat-pulse-glow" -> Shadow(Color(0xFFFFE8B4).copy(alpha = 0.52f), Offset(0f, 2f), 22f)
        "ember-glow", "candlelight-blur" -> Shadow(Color(0xFFFFAB66).copy(alpha = 0.45f), Offset(0f, 3f), 18f)
        else -> when (fontStyle.shadowPreset) {
            ShadowPreset.NONE -> null
            ShadowPreset.SOFT -> Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 4f), 14f)
            ShadowPreset.STRONG -> Shadow(Color.Black.copy(alpha = 0.85f), Offset(0f, 6f), 20f)
            ShadowPreset.HARD_OFFSET -> Shadow(Color(0xFF1A1A1A), Offset(5f, 5f), 0f)
        }
    }

    val spacingDp = when {
        preset.id == "pop-sticker" || fontStyle.boxPreset == TextBoxPreset.PILL_SOLID -> 8.dp
        preset.id == "banner-ribbon" || preset.id == "comic-boom" -> 7.dp
        preset.id == "glass-pill" -> 6.dp
        else -> 4.dp
    }

    if (preset.id == "pop-sticker") {
        PopStickerCutoutStage(
            lines = lines,
            slideKey = slideKey,
            speed = motion.speed.coerceIn(0.6f, 1.6f),
            baseStaggerMs = motion.lineStaggerMs.coerceIn(40, 180),
            durationMs = duration.coerceAtLeast(220),
            amp = amp,
            fontFamily = fontFamily,
            fontSize = fontSize,
            modifier = modifier
        )
        return
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacingDp)
        ) {
            lines.forEachIndexed { index, rawLine ->
                val displayLine = if (fontStyle.isAllCaps) rawLine.uppercase() else rawLine
                val alpha = remember(slideKey, index) { Animatable(1f) }
                val scaleX = remember(slideKey, index) { Animatable(1f) }
                val scaleY = remember(slideKey, index) { Animatable(1f) }
                val translationY = remember(slideKey, index) { Animatable(0f) }
                val translationX = remember(slideKey, index) { Animatable(0f) }
                val rotationX = remember(slideKey, index) { Animatable(0f) }
                val rotationY = remember(slideKey, index) { Animatable(0f) }
                val rotationZ = remember(slideKey, index) { Animatable(fontStyle.skewTiltDeg) }
                val blurPx = remember(slideKey, index) { Animatable(0f) }
                val reveal = remember(slideKey, index) { Animatable(1f) }
                val extraTrackingEm = remember(slideKey, index) { Animatable(0f) }

                val clipMode = when (preset.id) {
                    "typewriter-clip", "banner-ribbon", "type-snap-line", "silk-curtain" -> ClipRevealMode.LEFT_TO_RIGHT
                    "split-reveal", "curtain-wipe-center" -> ClipRevealMode.CENTER_OUT
                    else -> ClipRevealMode.NONE
                }

                val transformOrigin = when (preset.id) {
                    "swing-pendulum" -> TransformOrigin(0.5f, 0f)
                    "banner-ribbon" -> TransformOrigin(0f, 0.5f)
                    else -> TransformOrigin.Center
                }

                LaunchedEffect(slideKey, motion.presetId, motion.speed, motion.intensity, index) {
                    // Reset baseline cleanly
                    rotationX.snapTo(0f)
                    rotationY.snapTo(0f)
                    rotationZ.snapTo(fontStyle.skewTiltDeg)
                    translationX.snapTo(0f)
                    translationY.snapTo(0f)
                    scaleX.snapTo(1f)
                    scaleY.snapTo(1f)
                    blurPx.snapTo(0f)
                    reveal.snapTo(1f)
                    extraTrackingEm.snapTo(0f)

                    if (preset.id == "none" || duration == 0) {
                        alpha.snapTo(1f)
                        return@LaunchedEffect
                    }

                    val stagger = (index * motion.lineStaggerMs).toLong()
                    if (stagger > 0) {
                        alpha.snapTo(0f)
                        delay(stagger)
                    }

                    val smoothOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
                    val worshipEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    val bounceOut = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

                    when (preset.id) {
                        // === PRAISE STYLE BUNDLES ===
                        "pop-sticker", "cartoon-beat-up" -> {
                            val targetRot = if (preset.id == "pop-sticker") {
                                if (index % 2 == 0) -1.5f else 1.2f
                            } else 0f
                            alpha.snapTo(0f)
                            scaleX.snapTo(1f - (0.35f * amp))
                            scaleY.snapTo(1f + (0.20f * amp))
                            translationY.snapTo(38f * amp)
                            rotationZ.snapTo(targetRot - (4f * amp))

                            launch { alpha.animateTo(1f, tween((duration * 0.30f).toInt())) }
                            launch {
                                scaleX.animateTo(1f + (0.14f * amp), tween((duration * 0.42f).toInt()))
                                scaleX.animateTo(1f - (0.04f * amp), tween((duration * 0.28f).toInt()))
                                scaleX.animateTo(1f, tween((duration * 0.30f).toInt()))
                            }
                            launch {
                                scaleY.animateTo(1f - (0.12f * amp), tween((duration * 0.42f).toInt()))
                                scaleY.animateTo(1f + (0.05f * amp), tween((duration * 0.28f).toInt()))
                                scaleY.animateTo(1f, tween((duration * 0.30f).toInt()))
                            }
                            launch {
                                translationY.animateTo(-10f * amp, tween((duration * 0.42f).toInt()))
                                translationY.animateTo(0f, tween((duration * 0.58f).toInt()))
                            }
                            launch { rotationZ.animateTo(targetRot, tween(duration)) }
                        }

                        "street-italic" -> {
                            alpha.snapTo(0f)
                            translationX.snapTo(-64f * amp)
                            rotationY.snapTo(-18f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.45f).toInt(), easing = smoothOut)) }
                            launch { translationX.animateTo(0f, tween(duration, easing = smoothOut)) }
                            launch { rotationY.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "youth-playful" -> {
                            val targetRot = -1.8f
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.55f)
                            scaleY.snapTo(0.55f)
                            translationY.snapTo(34f * amp)
                            rotationZ.snapTo(targetRot - 6f * amp)

                            launch { alpha.animateTo(1f, tween((duration * 0.32f).toInt())) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = bounceOut)) }
                            launch { rotationZ.animateTo(targetRot, tween(duration, easing = bounceOut)) }
                        }

                        "chunky-3d" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.76f)
                            scaleY.snapTo(0.76f)
                            translationY.snapTo(42f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.35f).toInt())) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "neon-night" -> {
                            alpha.snapTo(0f)
                            launch {
                                alpha.animateTo(0.92f, tween((duration * 0.20f).toInt()))
                                alpha.animateTo(0.22f, tween((duration * 0.14f).toInt()))
                                alpha.animateTo(1f, tween((duration * 0.20f).toInt()))
                                alpha.animateTo(0.65f, tween((duration * 0.10f).toInt()))
                                alpha.animateTo(1f, tween((duration * 0.36f).toInt()))
                            }
                        }

                        "retro-vhs" -> {
                            alpha.snapTo(0f)
                            translationX.snapTo(-18f * amp)
                            scaleY.snapTo(1.18f)
                            launch {
                                alpha.animateTo(1f, tween(60))
                                translationX.animateTo(14f * amp, tween(60))
                                translationX.animateTo(-8f * amp, tween(55))
                                translationX.animateTo(4f * amp, tween(50))
                                translationX.animateTo(0f, tween((duration * 0.45f).toInt(), easing = smoothOut))
                            }
                            launch {
                                scaleY.animateTo(0.92f, tween(90))
                                scaleY.animateTo(1f, tween((duration * 0.55f).toInt(), easing = smoothOut))
                            }
                        }

                        "comic-boom" -> {
                            val targetRot = if (index % 2 == 0) -2.2f else 1.8f
                            alpha.snapTo(0f)
                            scaleX.snapTo(1.55f)
                            scaleY.snapTo(1.55f)
                            rotationZ.snapTo(targetRot + 9f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.25f).toInt())) }
                            launch {
                                scaleX.animateTo(0.90f, tween((duration * 0.45f).toInt(), easing = FastOutSlowInEasing))
                                scaleX.animateTo(1f, tween((duration * 0.55f).toInt(), easing = bounceOut))
                            }
                            launch {
                                scaleY.animateTo(0.90f, tween((duration * 0.45f).toInt(), easing = FastOutSlowInEasing))
                                scaleY.animateTo(1f, tween((duration * 0.55f).toInt(), easing = bounceOut))
                            }
                            launch { rotationZ.animateTo(targetRot, tween(duration, easing = bounceOut)) }
                        }

                        "banner-ribbon" -> {
                            alpha.snapTo(0.15f)
                            reveal.snapTo(0f)
                            translationX.snapTo(-28f * amp)
                            rotationZ.snapTo(-1.2f)
                            launch { alpha.animateTo(1f, tween((duration * 0.30f).toInt())) }
                            launch { reveal.animateTo(1f, tween(duration, easing = smoothOut)) }
                            launch { translationX.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "spotlight-strobe" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(1.26f)
                            scaleY.snapTo(1.26f)
                            launch {
                                alpha.animateTo(1f, tween(70))
                                alpha.animateTo(0.32f, tween(55))
                                alpha.animateTo(1f, tween(80))
                                alpha.animateTo(0.75f, tween(50))
                                alpha.animateTo(1f, tween(120))
                            }
                            launch { scaleX.animateTo(1f, tween(duration, easing = smoothOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = smoothOut)) }
                        }

                        // === NEW PRAISE KINETIC MOTIONS ===
                        "flip-3d-x" -> {
                            alpha.snapTo(0f)
                            rotationX.snapTo(-88f * amp)
                            translationY.snapTo(18f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.40f).toInt())) }
                            launch { rotationX.animateTo(0f, tween(duration, easing = bounceOut)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "swing-pendulum" -> {
                            alpha.snapTo(0f)
                            rotationZ.snapTo(-22f * amp)
                            translationY.snapTo(-14f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.30f).toInt())) }
                            launch { translationY.animateTo(0f, tween((duration * 0.40f).toInt(), easing = smoothOut)) }
                            launch {
                                rotationZ.animateTo(11f * amp, tween((duration * 0.36f).toInt(), easing = FastOutSlowInEasing))
                                rotationZ.animateTo(-5f * amp, tween((duration * 0.28f).toInt(), easing = FastOutSlowInEasing))
                                rotationZ.animateTo(fontStyle.skewTiltDeg, tween((duration * 0.36f).toInt(), easing = smoothOut))
                            }
                        }

                        "whip-pan-right" -> {
                            alpha.snapTo(0f)
                            translationX.snapTo(96f * amp)
                            scaleX.snapTo(1.18f)
                            launch { alpha.animateTo(1f, tween((duration * 0.35f).toInt())) }
                            launch { translationX.animateTo(0f, tween(duration, easing = smoothOut)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = smoothOut)) }
                        }

                        "rubber-stretch" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(1f + (0.65f * amp))
                            scaleY.snapTo(1f - (0.32f * amp))
                            launch { alpha.animateTo(1f, tween((duration * 0.28f).toInt())) }
                            launch {
                                scaleX.animateTo(0.88f, tween((duration * 0.45f).toInt(), easing = FastOutSlowInEasing))
                                scaleX.animateTo(1f, tween((duration * 0.55f).toInt(), easing = bounceOut))
                            }
                            launch {
                                scaleY.animateTo(1.12f, tween((duration * 0.45f).toInt(), easing = FastOutSlowInEasing))
                                scaleY.animateTo(1f, tween((duration * 0.55f).toInt(), easing = bounceOut))
                            }
                        }

                        "spiral-pop" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.32f)
                            scaleY.snapTo(0.32f)
                            rotationZ.snapTo(-18f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.35f).toInt())) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { rotationZ.animateTo(fontStyle.skewTiltDeg, tween(duration, easing = smoothOut)) }
                        }

                        "domino-drop" -> {
                            val dir = if (index % 2 == 0) -1f else 1f
                            alpha.snapTo(0f)
                            translationY.snapTo(-52f * amp)
                            rotationZ.snapTo(10f * dir * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.32f).toInt())) }
                            launch { translationY.animateTo(0f, tween(duration, easing = bounceOut)) }
                            launch { rotationZ.animateTo(fontStyle.skewTiltDeg, tween(duration, easing = bounceOut)) }
                        }

                        // === CLASSIC PRAISE MOTIONS ===
                        "kinetic-slide-up" -> {
                            alpha.snapTo(0f)
                            translationY.snapTo(58f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.45f).toInt(), easing = smoothOut)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "beat-pulse-glow" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.88f)
                            scaleY.snapTo(0.88f)
                            launch { alpha.animateTo(1f, tween((duration * 0.35f).toInt())) }
                            launch {
                                scaleX.animateTo(1f + 0.10f * amp, tween((duration * 0.42f).toInt(), easing = smoothOut))
                                scaleX.animateTo(1f, tween((duration * 0.58f).toInt(), easing = smoothOut))
                            }
                            launch {
                                scaleY.animateTo(1f + 0.10f * amp, tween((duration * 0.42f).toInt(), easing = smoothOut))
                                scaleY.animateTo(1f, tween((duration * 0.58f).toInt(), easing = smoothOut))
                            }
                        }

                        "type-snap-line" -> {
                            alpha.snapTo(1f)
                            reveal.snapTo(0f)
                            translationX.snapTo(-10f * amp)
                            launch { reveal.animateTo(1f, tween(duration, easing = smoothOut)) }
                            launch { translationX.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "split-reveal" -> {
                            alpha.snapTo(0.3f)
                            reveal.snapTo(0f)
                            scaleX.snapTo(0.92f)
                            launch { alpha.animateTo(1f, tween((duration * 0.50f).toInt())) }
                            launch { reveal.animateTo(1f, tween(duration, easing = smoothOut)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = smoothOut)) }
                        }

                        "staircase-cascade" -> {
                            alpha.snapTo(0f)
                            translationX.snapTo((-44f - index * 12f) * amp)
                            translationY.snapTo(30f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.42f).toInt())) }
                            launch { translationX.animateTo(0f, tween(duration, easing = smoothOut)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "zoom-whip" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(1.42f)
                            scaleY.snapTo(1.42f)
                            translationX.snapTo(-46f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.36f).toInt())) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = smoothOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = smoothOut)) }
                            launch { translationX.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "eq-bounce" -> {
                            alpha.snapTo(0f)
                            translationY.snapTo(24f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.30f).toInt())) }
                            launch {
                                translationY.animateTo(-12f * amp, tween((duration * 0.38f).toInt(), easing = smoothOut))
                                translationY.animateTo(6f * amp, tween((duration * 0.28f).toInt(), easing = FastOutSlowInEasing))
                                translationY.animateTo(0f, tween((duration * 0.34f).toInt(), easing = smoothOut))
                            }
                        }

                        "elastic-slide" -> {
                            alpha.snapTo(0f)
                            translationX.snapTo(-68f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.40f).toInt())) }
                            launch { translationX.animateTo(0f, tween(duration, easing = bounceOut)) }
                        }

                        "hop-in", "drop-squash" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.75f)
                            scaleY.snapTo(if (preset.id == "drop-squash") 1.18f else 0.75f)
                            translationY.snapTo(if (preset.id == "drop-squash") -48f * amp else 36f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.35f).toInt())) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = bounceOut)) }
                        }

                        "punch-pop", "spring-slam", "energetic-zoom", "stamp-hit" -> {
                            alpha.snapTo(0f)
                            val startScale = when (preset.id) {
                                "stamp-hit" -> 1.45f
                                "energetic-zoom" -> 0.58f
                                "spring-slam" -> 1.25f
                                else -> 0.78f
                            }
                            scaleX.snapTo(startScale)
                            scaleY.snapTo(startScale)
                            translationY.snapTo(if (preset.id == "punch-pop") 22f * amp else 0f)
                            val ease = if (preset.id == "spring-slam") bounceOut else smoothOut
                            launch { alpha.animateTo(1f, tween((duration * 0.32f).toInt())) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = ease)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = ease)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = ease)) }
                        }

                        "tilt-pop" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.84f)
                            scaleY.snapTo(0.84f)
                            rotationZ.snapTo(-8f * amp)
                            translationY.snapTo(20f * amp)
                            launch { alpha.animateTo(1f, tween((duration * 0.42f).toInt())) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { rotationZ.animateTo(fontStyle.skewTiltDeg, tween(duration, easing = bounceOut)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = smoothOut)) }
                        }

                        "rubber-flip" -> {
                            alpha.snapTo(0f)
                            rotationY.snapTo(68f * amp)
                            scaleX.snapTo(0.88f)
                            scaleY.snapTo(0.88f)
                            launch { alpha.animateTo(1f, tween((duration * 0.40f).toInt())) }
                            launch { rotationY.animateTo(0f, tween(duration, easing = bounceOut)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = bounceOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = bounceOut)) }
                        }

                        "flash-accent" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(1.06f)
                            scaleY.snapTo(1.06f)
                            launch {
                                alpha.animateTo(1f, tween(90))
                                alpha.animateTo(0.28f, tween(70))
                                alpha.animateTo(1f, tween(140))
                            }
                            launch { scaleX.animateTo(1f, tween(duration, easing = smoothOut)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = smoothOut)) }
                        }

                        // === WORSHIP STYLE BUNDLES ===
                        "modern-glow", "gold-luxury", "amber-hymnal" -> {
                            alpha.snapTo(0f)
                            blurPx.snapTo(10f * amp)
                            scaleX.snapTo(0.96f)
                            scaleY.snapTo(0.96f)
                            translationY.snapTo(if (preset.id == "amber-hymnal") 14f * amp else 20f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { blurPx.animateTo(0f, tween((duration * 0.85f).toInt(), easing = worshipEase)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "silk-serif" -> {
                            alpha.snapTo(0f)
                            blurPx.snapTo(14f * amp)
                            translationY.snapTo(10f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { blurPx.animateTo(0f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "bilingual-clean" -> {
                            alpha.snapTo(0f)
                            translationY.snapTo(14f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "typewriter-clip" -> {
                            alpha.snapTo(1f)
                            reveal.snapTo(0f)
                            launch { reveal.animateTo(1f, tween(duration, easing = LinearEasing)) }
                        }

                        "minimal-cinema" -> {
                            alpha.snapTo(0f)
                            extraTrackingEm.snapTo(0.24f * amp)
                            scaleX.snapTo(1.04f)
                            scaleY.snapTo(1.04f)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { extraTrackingEm.animateTo(0f, tween(duration, easing = worshipEase)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = worshipEase)) }
                        }

                        "glass-pill" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.95f)
                            scaleY.snapTo(0.95f)
                            translationY.snapTo(18f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "editorial-quote" -> {
                            alpha.snapTo(0f)
                            translationX.snapTo(-22f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationX.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "aurora-drift" -> {
                            alpha.snapTo(0f)
                            blurPx.snapTo(10f * amp)
                            extraTrackingEm.snapTo(0.16f * amp)
                            translationY.snapTo(14f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { blurPx.animateTo(0f, tween(duration, easing = worshipEase)) }
                            launch { extraTrackingEm.animateTo(0f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        // === NEW WORSHIP KINETIC MOTIONS ===
                        "curtain-wipe-center" -> {
                            alpha.snapTo(0.15f)
                            reveal.snapTo(0f)
                            launch { alpha.animateTo(1f, tween((duration * 0.50f).toInt(), easing = worshipEase)) }
                            launch { reveal.animateTo(1f, tween(duration, easing = worshipEase)) }
                        }

                        "letter-breathe" -> {
                            alpha.snapTo(0f)
                            extraTrackingEm.snapTo(0.32f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { extraTrackingEm.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "dusk-descent" -> {
                            alpha.snapTo(0f)
                            translationY.snapTo(-22f * amp)
                            blurPx.snapTo(6f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                            launch { blurPx.animateTo(0f, tween((duration * 0.85f).toInt(), easing = worshipEase)) }
                        }

                        "floating-horizon" -> {
                            alpha.snapTo(0f)
                            translationX.snapTo(34f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationX.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "soft-tilt-rise" -> {
                            alpha.snapTo(0f)
                            rotationZ.snapTo(2.4f * amp)
                            translationY.snapTo(18f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { rotationZ.animateTo(fontStyle.skewTiltDeg, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "halo-reveal" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(1.09f)
                            scaleY.snapTo(1.09f)
                            blurPx.snapTo(10f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { blurPx.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        // === CLASSIC WORSHIP MOTIONS ===
                        "candlelight-blur" -> {
                            alpha.snapTo(0f)
                            blurPx.snapTo(12f * amp)
                            scaleX.snapTo(0.98f)
                            scaleY.snapTo(0.98f)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { blurPx.animateTo(0f, tween(duration, easing = worshipEase)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = worshipEase)) }
                        }

                        "horizon-glide", "page-turn-whisper" -> {
                            alpha.snapTo(0f)
                            translationX.snapTo(if (preset.id == "horizon-glide") -36f * amp else -18f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationX.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "ken-burns-lyric", "warm-vignette-drift" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.93f)
                            scaleY.snapTo(0.93f)
                            launch { alpha.animateTo(1f, tween((duration * 0.72f).toInt(), easing = worshipEase)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = worshipEase)) }
                        }

                        "silk-curtain" -> {
                            alpha.snapTo(0.25f)
                            reveal.snapTo(0f)
                            launch { alpha.animateTo(1f, tween((duration * 0.55f).toInt(), easing = worshipEase)) }
                            launch { reveal.animateTo(1f, tween(duration, easing = worshipEase)) }
                        }

                        "soft-zoom-out" -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(1.08f)
                            scaleY.snapTo(1.08f)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = worshipEase)) }
                        }

                        "gentle-drop" -> {
                            alpha.snapTo(0f)
                            translationY.snapTo(-18f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "cloud-rise", "morning-mist", "echo-verse-stack", "hymn-float" -> {
                            val dist = when (preset.id) {
                                "cloud-rise" -> 28f
                                "morning-mist" -> 22f
                                "hymn-float" -> 12f
                                else -> 18f
                            }
                            alpha.snapTo(0f)
                            translationY.snapTo(dist * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        "still-waters", "sanctuary-hold", "quiet-line-swap", "veil-dissolve", "ember-glow" -> {
                            alpha.snapTo(0f)
                            translationY.snapTo(if (preset.id == "ember-glow") 8f * amp else 0f)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }

                        else -> {
                            alpha.snapTo(0f)
                            scaleX.snapTo(0.97f)
                            scaleY.snapTo(0.97f)
                            translationY.snapTo(16f * amp)
                            launch { alpha.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleX.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { scaleY.animateTo(1f, tween(duration, easing = worshipEase)) }
                            launch { translationY.animateTo(0f, tween(duration, easing = worshipEase)) }
                        }
                    }
                }

                // Tentukan warna per baris khusus style bundle
                val lineColor = when (preset.id) {
                    "pop-sticker", "comic-boom" -> if (index % 2 == 0) accentTextColor else Color.White
                    "chunky-3d" -> chunkyBreathColor
                    "retro-vhs" -> if (index % 2 == 0) Color(0xFF80F5FF) else Color.White
                    "banner-ribbon" -> Color.White
                    "bilingual-clean" -> if (index == 1) Color(0xFFE6B86A) else Color.White
                    "gold-luxury" -> Color(0xFFFFE082)
                    "amber-hymnal" -> Color(0xFFFFD59E)
                    "aurora-drift" -> Color(0xFFE8FBFF)
                    else -> baseTextColor
                }

                val lineFontSize = if (preset.id == "bilingual-clean" && index == 1) fontSize * 0.62f else fontSize

                val lineBoxModifier = Modifier
                    .graphicsLayer {
                        this.alpha = alpha.value
                        this.scaleX = scaleX.value * (if (isChunky3d) chunkyBreathScale else 1f)
                        this.scaleY = scaleY.value * (if (isChunky3d) chunkyBreathScale else 1f)
                        this.translationX = translationX.value
                        this.translationY = translationY.value
                        this.rotationX = rotationX.value
                        this.rotationY = rotationY.value
                        this.rotationZ = rotationZ.value
                        this.cameraDistance = 12f * density
                        this.transformOrigin = transformOrigin
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx.value > 0.4f) {
                            this.renderEffect = BlurEffect(blurPx.value, blurPx.value, TileMode.Decal)
                        }
                    }
                    .let { mod ->
                        when (clipMode) {
                            ClipRevealMode.LEFT_TO_RIGHT -> mod.drawWithContent {
                                clipRect(right = size.width * reveal.value.coerceIn(0f, 1f)) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                            ClipRevealMode.CENTER_OUT -> mod.drawWithContent {
                                val f = reveal.value.coerceIn(0f, 1f)
                                val pad = size.width * (1f - f) / 2f
                                clipRect(left = pad, right = size.width - pad) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                            ClipRevealMode.NONE -> mod
                        }
                    }
                    .let { mod ->
                        when {
                            preset.id == "pop-sticker" || fontStyle.boxPreset == TextBoxPreset.PILL_SOLID -> {
                                val bg = if (index % 2 == 0) Color(0xFF0D47A1) else Color(0xFFE53935)
                                mod
                                    .background(bg, RoundedCornerShape(8.dp))
                                    .border(2.5.dp, Color.White, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                            }
                            preset.id == "comic-boom" -> {
                                val bg = if (index % 2 == 0) Color(0xFF1F1B2E) else Color(0xFFC62828)
                                mod
                                    .background(bg, RoundedCornerShape(6.dp))
                                    .border(3.dp, Color(0xFFFFE047), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 14.dp, vertical = 3.dp)
                            }
                            preset.id == "banner-ribbon" -> {
                                val bg = if (index % 2 == 0) Color(0xFFD32F2F) else Color(0xFF1565C0)
                                mod
                                    .background(bg, RoundedCornerShape(3.dp))
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            }
                            preset.id == "glass-pill" -> {
                                mod
                                    .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 18.dp, vertical = 5.dp)
                            }
                            preset.id == "typewriter-clip" || fontStyle.boxPreset == TextBoxPreset.TAPE_DARK -> {
                                mod
                                    .background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            }
                            else -> mod
                        }
                    }

                val isItalic = fontStyle.isItalic || preset.id == "street-italic" || preset.id == "banner-ribbon"

                Box(modifier = lineBoxModifier, contentAlignment = Alignment.Center) {
                    if (preset.id == "editorial-quote") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height((lineFontSize.value * 1.15f).dp)
                                    .background(Color(0xFFE6B86A), RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = displayLine,
                                color = lineColor,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight(fontStyle.weight),
                                    fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal,
                                    fontSize = lineFontSize,
                                    letterSpacing = (fontStyle.trackingEm + extraTrackingEm.value).em,
                                    shadow = shadow
                                )
                            )
                        }
                    } else {
                        Text(
                            text = displayLine,
                            color = lineColor,
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = FontWeight(fontStyle.weight),
                                fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal,
                                fontSize = lineFontSize,
                                letterSpacing = (fontStyle.trackingEm + extraTrackingEm.value).em,
                                shadow = shadow
                            )
                        )
                    }
                }
            }
        }
    }
}

private val POP_STICKER_PALETTES = listOf(
    Triple(Color(0xFFFFFFFF), Color(0xFFE63946), Color(0xFF111111)), // A: Putih + Merah + Border Hitam
    Triple(Color(0xFF1D3557), Color(0xFFFFE047), Color(0xFFFFFFFF)), // B: Biru Tua + Kuning + Border Putih
    Triple(Color(0xFFFFFFFF), Color(0xFF0077B6), Color(0xFF111111))  // C: Putih + Biru/Teal + Border Hitam
)

private val POP_STICKER_TILTS = listOf(-2.5f, 1.5f, -1.5f, 2.0f)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PopStickerCutoutStage(
    lines: List<String>,
    slideKey: Any,
    speed: Float,
    baseStaggerMs: Int,
    durationMs: Int,
    amp: Float,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val stickerLines = remember(lines) {
        lines.map { splitIntoStickerChunks(it.uppercase()) }.filter { it.isNotEmpty() }
    }

    val stickerGapH = (fontSize.value * 0.24f).coerceIn(5f, 14f).dp
    val stickerGapV = (fontSize.value * 0.22f).coerceIn(5f, 12f).dp
    val padH = (fontSize.value * 0.28f).coerceIn(6f, 16f).dp
    val padV = (fontSize.value * 0.12f).coerceIn(2f, 8f).dp
    val borderWidth = (fontSize.value * 0.085f).coerceIn(2f, 3.5f).dp
    val cornerRadius = (fontSize.value * 0.15f).coerceIn(4f, 6f).dp
    val shadowOffset = (fontSize.value * 0.11f).coerceIn(2.5f, 5f).dp

    val slapEasing = remember { CubicBezierEasing(0.22f, 1.4f, 0.36f, 1f) }
    val stepDelayMs = (baseStaggerMs / speed).toLong().coerceAtLeast(45L)

    Box(
        modifier = modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(stickerGapV)
        ) {
            var globalIndex = 0
            stickerLines.forEach { chunks ->
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(stickerGapH, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(stickerGapV, Alignment.CenterVertically)
                ) {
                    chunks.forEach { word ->
                        val stickerIdx = globalIndex++
                        val (stickerBg, stickerFg, stickerBorder) = POP_STICKER_PALETTES[stickerIdx % POP_STICKER_PALETTES.size]
                        val targetRot = POP_STICKER_TILTS[stickerIdx % POP_STICKER_TILTS.size]
                        val dir = if (stickerIdx % 2 == 0) -1f else 1f

                        val alpha = remember(slideKey, stickerIdx) { Animatable(0f) }
                        val scale = remember(slideKey, stickerIdx) { Animatable(0.6f) }
                        val translationX = remember(slideKey, stickerIdx) { Animatable(dir * 24f * amp) }
                        val rotationZ = remember(slideKey, stickerIdx) { Animatable(targetRot * 2.2f) }

                        LaunchedEffect(slideKey, stickerIdx, speed, amp) {
                            alpha.snapTo(0f)
                            scale.snapTo(0.6f)
                            translationX.snapTo(dir * 24f * amp)
                            rotationZ.snapTo(targetRot * 2.2f)

                            delay(stickerIdx * stepDelayMs)

                            launch { alpha.animateTo(1f, tween((durationMs * 0.32f).toInt())) }
                            launch { scale.animateTo(1f, tween(durationMs, easing = slapEasing)) }
                            launch { translationX.animateTo(0f, tween(durationMs, easing = slapEasing)) }
                            launch { rotationZ.animateTo(targetRot, tween(durationMs, easing = slapEasing)) }
                        }

                        val shape = RoundedCornerShape(cornerRadius)
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    this.alpha = alpha.value
                                    this.scaleX = scale.value
                                    this.scaleY = scale.value
                                    this.translationX = translationX.value * density
                                    this.rotationZ = rotationZ.value
                                }
                                .drawBehind {
                                    val ox = shadowOffset.toPx()
                                    val cr = cornerRadius.toPx()
                                    drawRoundRect(
                                        color = Color(0xFF111111),
                                        topLeft = Offset(ox, ox),
                                        size = size,
                                        cornerRadius = CornerRadius(cr, cr)
                                    )
                                }
                                .background(stickerBg, shape)
                                .border(borderWidth, stickerBorder, shape)
                                .padding(horizontal = padH, vertical = padV),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = word,
                                color = stickerFg,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = fontSize,
                                    letterSpacing = 0.02.em
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun splitIntoStickerChunks(line: String): List<String> {
    val words = line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return emptyList()
    if (words.size <= 4) return words

    val chunks = mutableListOf<String>()
    var i = 0
    while (i < words.size) {
        val current = words[i]
        if (i + 1 < words.size && current.length <= 3) {
            chunks.add("$current ${words[i + 1]}")
            i += 2
        } else {
            chunks.add(current)
            i += 1
        }
    }
    return chunks
}

private enum class ClipRevealMode {
    NONE,
    LEFT_TO_RIGHT,
    CENTER_OUT
}

private fun parseHexColor(hex: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    fallback
}
