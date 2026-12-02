
package com.gamex.keyboard

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

object RgbControls {

    fun create(
        context: Context,
        lighting: RgbLighting,
        onClose: () -> Unit
    ): View {

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                dp(context, 14),
                dp(context, 10),
                dp(context, 14),
                dp(context, 10)
            )
            setBackgroundColor(Color.rgb(15, 15, 28))
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(context).apply {
            text = "RGB LIGHTING"
            textSize = 18f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val close = makeButton(context, "✕")
        close.setOnClickListener { onClose() }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, dp(context, 44), 1f)
        )

        header.addView(close, buttonParams(context))
        root.addView(header)

        // EXISTING GLOW BUTTON

        addLabel(context, root, "EXISTING GLOW")

        val glowButton = makeButton(
            context,
            if (lighting.isEnabled()) {
                "EXISTING GLOW: ON"
            } else {
                "EXISTING GLOW: OFF"
            }
        )

        glowButton.setOnClickListener {

            val newState = !lighting.isEnabled()

            lighting.setEnabled(newState)

            glowButton.text =
                if (lighting.isEnabled()) {
                    "EXISTING GLOW: ON"
                } else {
                    "EXISTING GLOW: OFF"
                }

            waveButton.text =
                if (lighting.isTapWaveEnabled()) {
                    "RGB TAP WAVE: ON"
                } else {
                    "RGB TAP WAVE: OFF"
                }
        }

        root.addView(glowButton, fullWidthParams(context))

        // RGB TAP WAVE BUTTON

        addLabel(context, root, "TAP ANIMATION")

        val waveButton = makeButton(
            context,
            if (lighting.isTapWaveEnabled()) {
                "RGB TAP WAVE: ON"
            } else {
                "RGB TAP WAVE: OFF"
            }
        )

        waveButton.setOnClickListener {

            val newState = !lighting.isTapWaveEnabled()

            lighting.setTapWaveEnabled(newState)

            waveButton.text =
                if (lighting.isTapWaveEnabled()) {
                    "RGB TAP WAVE: ON"
                } else {
                    "RGB TAP WAVE: OFF"
                }

            glowButton.text =
                if (lighting.isEnabled()) {
                    "EXISTING GLOW: ON"
                } else {
                    "EXISTING GLOW: OFF"
                }
        }

        root.addView(waveButton, fullWidthParams(context))

        // LIGHTING EFFECT

        addLabel(context, root, "LIGHTING EFFECT")

        val effects = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val effectButtons = listOf(
            "Rainbow" to RgbEffect.RAINBOW,
            "Breathing" to RgbEffect.BREATHING,
            "Static" to RgbEffect.STATIC,
            "Mixed" to RgbEffect.MIXED
        )

        effectButtons.forEach { (label, effect) ->

            val button = makeButton(context, label)

            button.setOnClickListener {
                lighting.setEffect(effect)
            }

            effects.addView(
                button,
                LinearLayout.LayoutParams(
                    0,
                    dp(context, 42),
                    1f
                ).apply {
                    setMargins(
                        dp(context, 2),
                        0,
                        dp(context, 2),
                        0
                    )
                }
            )
        }

        root.addView(effects)

        // ANIMATION SPEED

        addLabel(context, root, "ANIMATION SPEED")

        val speedValue = TextView(context).apply {
            text = "${(lighting.getSpeed() * 100).toInt()}%"
            textSize = 13f
            setTextColor(Color.LTGRAY)
        }

        root.addView(speedValue)

        val speedBar = SeekBar(context).apply {

            max = 275

            progress = (
                (lighting.getSpeed() - 0.25f) * 100
            ).toInt()

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {

                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        val value = 0.25f + progress / 100f

                        lighting.setSpeed(value)

                        speedValue.text =
                            "${(value * 100).toInt()}%"
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {}
                }
            )
        }

        root.addView(speedBar)

        // BRIGHTNESS

        addLabel(context, root, "BRIGHTNESS")

        val brightnessValue = TextView(context).apply {
            text = "${(lighting.getBrightness() * 100).toInt()}%"
            textSize = 13f
            setTextColor(Color.LTGRAY)
        }

        root.addView(brightnessValue)

        val brightnessBar = SeekBar(context).apply {

            max = 90

            progress = (
                (lighting.getBrightness() - 0.1f) * 100
            ).toInt()

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {

                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        val value = 0.1f + progress / 100f

                        lighting.setBrightness(value)

                        brightnessValue.text =
                            "${(value * 100).toInt()}%"
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {}
                }
            )
        }

        root.addView(brightnessBar)

        // STATIC COLOR

        addLabel(context, root, "STATIC COLOR")

        val colors = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val colorOptions = listOf(
            "Red" to Color.RED,
            "Blue" to Color.BLUE,
            "Green" to Color.GREEN,
            "Purple" to Color.MAGENTA,
            "Cyan" to Color.CYAN,
            "White" to Color.WHITE
        )

        colorOptions.forEach { (label, color) ->

            val button = makeButton(context, label)

            button.setOnClickListener {
                lighting.setStaticColor(color)
                lighting.setEffect(RgbEffect.STATIC)
            }

            colors.addView(
                button,
                LinearLayout.LayoutParams(
                    0,
                    dp(context, 40),
                    1f
                ).apply {
                    setMargins(
                        dp(context, 2),
                        0,
                        dp(context, 2),
                        0
                    )
                }
            )
        }

        root.addView(colors)

        return root
    }

    private fun addLabel(
        context: Context,
        root: LinearLayout,
        text: String
    ) {
        root.addView(
            TextView(context).apply {
                this.text = text
                textSize = 12f
                setTextColor(Color.CYAN)
                typeface = Typeface.DEFAULT_BOLD
                setPadding(
                    0,
                    dp(context, 10),
                    0,
                    dp(context, 3)
                )
            }
        )
    }

    private fun makeButton(
        context: Context,
        label: String
    ): Button {

        return Button(context).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            setTextColor(Color.WHITE)

            background = GradientDrawable().apply {
                setColor(Color.rgb(48, 48, 75))
                cornerRadius = dp(context, 8).toFloat()
            }

            minHeight = dp(context, 38)
            minimumHeight = dp(context, 38)

            setPadding(
                dp(context, 4),
                0,
                dp(context, 4),
                0
            )
        }
    }

    private fun buttonParams(
        context: Context
    ): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            dp(context, 44),
            dp(context, 40)
        )
    }

    private fun fullWidthParams(
        context: Context
    ): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(context, 42)
        )
    }

    private fun dp(
        context: Context,
        value: Int
    ): Int {

        return (
            value * context.resources.displayMetrics.density
        ).toInt()
    }
}
