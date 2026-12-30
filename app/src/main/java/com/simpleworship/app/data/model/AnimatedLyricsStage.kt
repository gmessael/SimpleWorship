package com.simpleworship.app.data.model


import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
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
    val alpha = remember { Animatable(1f) }
    val scaleX = remember { Animatable(1f) }
    val scaleY = remember { Animatable(1f) }
    val translationY = remember { Animatable(0f) }
    val translationX = remember { Animatable(0f) }
    val rotationZ = remember { Animatable(0f) }

    val motion = style.motion
    val preset = MotionRegistry.byId(motion.presetId)
    val duration = (preset.defaultDurationMs / motion.speed.coerceIn(0.6f, 1.6f)).toInt()
    val amp = motion.intensity.coerceIn(0.2f, 1f)

    LaunchedEffect(slideKey, motion.presetId, motion.speed, motion.intensity) {
        if (preset.id == "none" || duration == 0) {
            alpha.snapTo(1f)
            scaleX.snapTo(1f)
            scaleY.snapTo(1f)
            translationY.snapTo(0f)
            translationX.snapTo(0f)
            rotationZ.snapTo(0f)
            return@LaunchedEffect
        }

        // Reset sebelum mulai animasi baru
        rotationZ.snapTo(0f)
        translationX.snapTo(0f)

        when (preset.id) {
            "cartoon-beat-up" -> {
                alpha.snapTo(0f)
                scaleX.snapTo(1f - (0.18f * amp))
                scaleY.snapTo(1f + (0.20f * amp))
                translationY.snapTo(42f * amp)

                launch { alpha.animateTo(1f, tween((duration * 0.35f).toInt())) }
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
                    translationY.animateTo(-12f * amp, tween((duration * 0.42f).toInt()))
                    translationY.animateTo(0f, tween((duration * 0.58f).toInt()))
                }
            }

            "punch-pop", "spring-slam", "energetic-zoom" -> {
                alpha.snapTo(0f)
                scaleX.snapTo(0.84f)
                scaleY.snapTo(0.84f)
                translationY.snapTo(24f * amp)

                val overshoot = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
                launch { alpha.animateTo(1f, tween((duration * 0.4f).toInt())) }
                launch { scaleX.animateTo(1f, tween(duration, easing = overshoot)) }
                launch { scaleY.animateTo(1f, tween(duration, easing = overshoot)) }
                launch { translationY.animateTo(0f, tween(duration, easing = overshoot)) }
            }

            "tilt-pop", "rubber-flip" -> {
                alpha.snapTo(0f)
                scaleX.snapTo(0.92f)
                scaleY.snapTo(0.92f)
                rotationZ.snapTo(-4f * amp)
                translationY.snapTo(20f * amp)

                launch { alpha.animateTo(1f, tween((duration * 0.45f).toInt())) }
                launch { scaleX.animateTo(1f, tween(duration)) }
                launch { scaleY.animateTo(1f, tween(duration)) }
                launch { rotationZ.animateTo(0f, tween(duration)) }
                launch { translationY.animateTo(0f, tween(duration)) }
            }

            "horizon-glide", "page-turn-whisper" -> {
                alpha.snapTo(0f)
                scaleX.snapTo(1f)
                scaleY.snapTo(1f)
                translationX.snapTo(-32f * amp)
                translationY.snapTo(0f)

                val ease = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                launch { alpha.animateTo(1f, tween(duration, easing = ease)) }
                launch { translationX.animateTo(0f, tween(duration, easing = ease)) }
            }

            else -> {
                // Default halus untuk mayoritas preset Worship & fallback
                alpha.snapTo(0f)
                scaleX.snapTo(0.97f)
                scaleY.snapTo(0.97f)
                translationY.snapTo(18f * amp)

                val ease = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                launch { alpha.animateTo(1f, tween(duration, easing = ease)) }
                launch { scaleX.animateTo(1f, tween(duration, easing = ease)) }
                launch { scaleY.animateTo(1f, tween(duration, easing = ease)) }
                launch { translationY.animateTo(0f, tween(duration, easing = ease)) }
            }
        }
    }

    val shadow = when (style.font.shadowPreset) {
        ShadowPreset.NONE -> null
        ShadowPreset.SOFT -> Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 4f), 14f)
        ShadowPreset.STRONG -> Shadow(Color.Black.copy(alpha = 0.85f), Offset(0f, 6f), 20f)
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = textColor,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight(style.font.weight),
                fontSize = fontSize,
                letterSpacing = style.font.trackingEm.em,
                shadow = shadow
            ),
            modifier = Modifier.graphicsLayer {
                this.alpha = alpha.value
                this.scaleX = scaleX.value
                this.scaleY = scaleY.value
                this.translationX = translationX.value
                this.translationY = translationY.value
                this.rotationZ = rotationZ.value
            }
        )
    }
}