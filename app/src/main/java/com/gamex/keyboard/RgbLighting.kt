package com.gamex.keyboard

import android.animation.ValueAnimator
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.graphics.Color
import android.view.animation.LinearInterpolator
import kotlin.math.sin
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.math.exp

enum class RgbEffect {
    RAINBOW,
    BREATHING,
    STATIC,
    MIXED
}

class RgbLighting(
    private val onColorChanged: (Int) -> Unit
) {

    private var animator: ValueAnimator? = null
    private var waveAnimator: ValueAnimator? = null

    private var enabled = false
    private var tapWaveEnabled = false

    private var effect = RgbEffect.MIXED
    private var speed = 1f
    private var brightness = 1f
    private var staticColor = Color.CYAN
    private var phase = 0f

    private var onWaveChanged:
        ((Map<Int, Int>) -> Unit)? = null

    // Existing Glow

    fun start() {
        if (enabled) return

        setTapWaveEnabled(false)

        enabled = true
        startAnimation()
    }

    fun stop() {
        enabled = false
        animator?.cancel()
        animator = null
        showAlwaysOnGlow()
    }

    fun setEnabled(value: Boolean) {
        if (value) {
            setTapWaveEnabled(false)
            start()
        } else {
            stop()
        }
    }

    fun isEnabled(): Boolean = enabled

    // RGB Tap Wave

    fun setTapWaveEnabled(value: Boolean) {
        if (value) {
            enabled = false

            animator?.cancel()
            animator = null

            tapWaveEnabled = true
            stopTapWave()
            showAlwaysOnGlow()
        } else {
            tapWaveEnabled = false
            stopTapWave()
        }
    }

    fun isTapWaveEnabled(): Boolean = tapWaveEnabled

    fun setWaveCallback(
        callback: (Map<Int, Int>) -> Unit
    ) {
        onWaveChanged = callback
    }

    fun triggerTapWave(
        keyIndex: Int,
        positions: List<Pair<Int, Int>>
    ) {
        if (!tapWaveEnabled) return
        if (keyIndex !in positions.indices) return

        waveAnimator?.cancel()
        waveAnimator = null

        val origin = positions[keyIndex]

        // Maximum spread: approximately 3 key spaces
        val radius = 3.0f

        // Width of the moving light ring
        val ringWidth = 0.55f

        // Duration of the ripple
        waveAnimator = ValueAnimator.ofFloat(0f, 1f).apply {

            duration = 1200L
            interpolator = LinearInterpolator()

            addUpdateListener { animation ->

                val progress =
                    animation.animatedValue as Float

                val waveFront = progress * radius

                val waveColors = mutableMapOf<Int, Int>()

                positions.forEachIndexed { index, position ->

                    val dx =
                        (position.second - origin.second).toFloat()

                    val dy =
                        (position.first - origin.first).toFloat()

                    // Real circular distance
                    val distance = sqrt(
                        dx * dx + dy * dy
                    )

                    if (distance > radius) {
                        return@forEachIndexed
                    }

                    // Moving circular ring
                    val difference =
                        abs(distance - waveFront)

                    val ringIntensity = exp(
                        -(difference * difference) /
                            (2f * ringWidth * ringWidth)
                    )

                    // Soft light trail behind the ring
                    val age = waveFront - distance

                    val trailIntensity =
                        if (age >= 0f) {
                            exp(-age / 0.85f) * 0.42f
                        } else {
                            0f
                        }

                    val intensity = maxOf(
                        ringIntensity,
                        trailIntensity
                    ).coerceIn(0f, 1f)

                    if (intensity < 0.06f) {
                        return@forEachIndexed
                    }

                    // Blue -> Purple -> Pink gradient
                    val hue =
                        210f + (distance / radius) * 110f

                    val color = Color.HSVToColor(
                        floatArrayOf(
                            hue.coerceIn(210f, 320f),
                            0.95f,
                            (intensity * brightness)
                                .coerceIn(0f, 1f)
                        )
                    )

                    waveColors[index] = color
                }

                onWaveChanged?.invoke(waveColors)
            }

            addListener(object : AnimatorListenerAdapter() {

                override fun onAnimationEnd(animation: Animator) {
                    onWaveChanged?.invoke(emptyMap())
                    waveAnimator = null
                }
            })

            start()
        }
    }

    fun stopTapWave() {
        waveAnimator?.cancel()
        waveAnimator = null
        onWaveChanged?.invoke(emptyMap())
    }

    // Existing Glow Settings

    fun setEffect(newEffect: RgbEffect) {
        effect = newEffect
        phase = 0f

        if (enabled) {
            startAnimation()
        } else {
            showAlwaysOnGlow()
        }
    }

    fun getEffect(): RgbEffect = effect

    fun setSpeed(value: Float) {
        speed = value.coerceIn(0.25f, 3f)

        if (enabled) {
            startAnimation()
        }
    }

    fun getSpeed(): Float = speed

    fun setBrightness(value: Float) {
        brightness = value.coerceIn(0.1f, 1f)

        if (enabled) {
            onColorChanged(getAnimatedColor())
        } else {
            showAlwaysOnGlow()
        }
    }

    fun getBrightness(): Float = brightness

    fun setStaticColor(color: Int) {
        staticColor = color

        if (effect == RgbEffect.STATIC || !enabled) {
            showAlwaysOnGlow()
        }
    }

    private fun showAlwaysOnGlow() {
        onColorChanged(
            adjustBrightness(staticColor, brightness)
        )
    }

    private fun startAnimation() {
        animator?.cancel()

        if (!enabled) return

        animator = ValueAnimator.ofFloat(0f, 1f).apply {

            duration = (4000L / speed)
                .toLong()
                .coerceAtLeast(500L)

            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            interpolator = LinearInterpolator()

            addUpdateListener { animation ->

                phase = animation.animatedValue as Float

                onColorChanged(getAnimatedColor())
            }

            start()
        }
    }

    private fun getAnimatedColor(): Int {

        val hue = (phase * 360f) % 360f

        val pulse = (
            0.35f + 0.65f *
                ((sin(phase * Math.PI * 2).toFloat() + 1f) / 2f)
            ).coerceIn(0f, 1f)

        val color = when (effect) {

            RgbEffect.RAINBOW ->
                Color.HSVToColor(
                    floatArrayOf(hue, 1f, 1f)
                )

            RgbEffect.BREATHING ->
                Color.HSVToColor(
                    floatArrayOf(190f, 0.9f, pulse)
                )

            RgbEffect.STATIC -> staticColor

            RgbEffect.MIXED ->
                Color.HSVToColor(
                    floatArrayOf(hue, 1f, pulse)
                )
        }

        return adjustBrightness(color, brightness)
    }

    private fun adjustBrightness(
        color: Int,
        amount: Float
    ): Int {

        val red = (Color.red(color) * amount).toInt()
        val green = (Color.green(color) * amount).toInt()
        val blue = (Color.blue(color) * amount).toInt()

        return Color.rgb(red, green, blue)
    }

    fun release() {
        stopTapWave()
        stop()
        onWaveChanged = null
    }
}
