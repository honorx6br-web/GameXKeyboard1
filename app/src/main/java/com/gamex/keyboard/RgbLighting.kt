
package com.gamex.keyboard

import android.animation.ValueAnimator
import android.graphics.Color
import android.view.animation.LinearInterpolator
import kotlin.math.sin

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
    private var enabled = false
    private var effect = RgbEffect.MIXED
    private var speed = 1f
    private var brightness = 1f
    private var staticColor = Color.CYAN

    private var phase = 0f

    fun start() {
        if (enabled) return

        enabled = true
        startAnimation()
    }

    fun stop() {
        enabled = false
        animator?.cancel()
        animator = null
    }

    fun setEnabled(value: Boolean) {
        if (value) {
            start()
        } else {
            stop()
        }
    }

    fun isEnabled(): Boolean = enabled

    fun setEffect(newEffect: RgbEffect) {
        effect = newEffect
        phase = 0f

        if (enabled) {
            startAnimation()
        } else {
            onColorChanged(getCurrentColor())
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
        onColorChanged(getCurrentColor())
    }

    fun getBrightness(): Float = brightness

    fun setStaticColor(color: Int) {
        staticColor = color
        if (effect == RgbEffect.STATIC) {
            onColorChanged(getCurrentColor())
        }
    }

    private fun startAnimation() {
        animator?.cancel()

        if (!enabled) return

        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = (4000L / speed).toLong().coerceAtLeast(500L)
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            interpolator = LinearInterpolator()

            addUpdateListener { animation ->
                phase = animation.animatedValue as Float
                onColorChanged(getCurrentColor())
            }

            start()
        }
    }

    private fun getCurrentColor(): Int {
        val hue = (phase * 360f) % 360f

        val pulse = (
            0.35f + 0.65f *
                ((sin(phase * Math.PI * 2).toFloat() + 1f) / 2f)
            ).coerceIn(0f, 1f)

        val color = when (effect) {
            RgbEffect.RAINBOW -> {
                Color.HSVToColor(
                    floatArrayOf(hue, 1f, 1f)
                )
            }

            RgbEffect.BREATHING -> {
                Color.HSVToColor(
                    floatArrayOf(190f, 0.9f, pulse)
                )
            }

            RgbEffect.STATIC -> staticColor

            RgbEffect.MIXED -> {
                Color.HSVToColor(
                    floatArrayOf(hue, 1f, pulse)
                )
            }
        }

        return adjustBrightness(color, brightness)
    }

    private fun adjustBrightness(color: Int, amount: Float): Int {
        val red = (Color.red(color) * amount).toInt()
        val green = (Color.green(color) * amount).toInt()
        val blue = (Color.blue(color) * amount).toInt()

        return Color.rgb(red, green, blue)
    }

    fun release() {
        stop()
    }
}
