
package com.gamex.keyboard

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

object ClipboardLayout {

    fun create(
        context: Context,
        items: List<ClipboardItem>,
        onPaste: (String) -> Unit,
        onPin: (String) -> Unit,
        onDelete: (String) -> Unit,
        onClear: () -> Unit,
        onClose: () -> Unit
    ): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
            setBackgroundColor(Color.rgb(20, 22, 28))
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(context).apply {
            text = "Clipboard"
            textSize = 19f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val clearButton = makeButton(context, "Clear")
        clearButton.setOnClickListener { onClear() }

        val closeButton = makeButton(context, "✕")
        closeButton.setOnClickListener { onClose() }

        header.addView(title, LinearLayout.LayoutParams(0, dp(context, 42), 1f))
        header.addView(clearButton, buttonParams(context))
        header.addView(closeButton, buttonParams(context))
        root.addView(header)

        val divider = View(context).apply {
            setBackgroundColor(Color.rgb(65, 70, 82))
        }
        root.addView(
            divider,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 1)
            ).apply {
                topMargin = dp(context, 8)
                bottomMargin = dp(context, 8)
            }
        )

        val scrollView = ScrollView(context)
        val list = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        if (items.isEmpty()) {
            val empty = TextView(context).apply {
                text = "No clipboard history yet"
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(Color.LTGRAY)
                setPadding(8, dp(context, 28), 8, dp(context, 28))
            }
            list.addView(empty)
        } else {
            items.forEach { item ->
                list.addView(
                    createItem(
                        context,
                        item,
                        onPaste,
                        onPin,
                        onDelete
                    )
                )
            }
        }

        scrollView.addView(list)
        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        return root
    }

    private fun createItem(
        context: Context,
        item: ClipboardItem,
        onPaste: (String) -> Unit,
        onPin: (String) -> Unit,
        onDelete: (String) -> Unit
    ): View {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 8))
            background = roundedBackground(
                Color.rgb(36, 40, 50),
                dp(context, 9)
            )
        }

        val preview = TextView(context).apply {
            text = item.text
            textSize = 15f
            maxLines = 3
            setTextColor(Color.WHITE)
            setOnClickListener { onPaste(item.text) }
        }

        val actions = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
        }

        val pasteButton = makeButton(context, "Paste")
        pasteButton.setOnClickListener { onPaste(item.text) }

        val pinButton = makeButton(
            context,
            if (item.isPinned) "Unpin" else "Pin"
        )
        pinButton.setOnClickListener { onPin(item.text) }

        val deleteButton = makeButton(context, "Delete")
        deleteButton.setOnClickListener { onDelete(item.text) }

        actions.addView(pasteButton, buttonParams(context))
        actions.addView(pinButton, buttonParams(context))
        actions.addView(deleteButton, buttonParams(context))

        card.addView(preview)
        card.addView(actions)

        return card.apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = dp(context, 8)
            layoutParams = params
        }
    }

    private fun makeButton(context: Context, label: String): Button {
        return Button(context).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = roundedBackground(
                Color.rgb(55, 65, 85),
                dp(context, 7)
            )
            minHeight = dp(context, 36)
            minimumHeight = dp(context, 36)
            setPadding(dp(context, 8), 0, dp(context, 8), 0)
        }
    }

    private fun buttonParams(context: Context): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(context, 38)
        ).apply {
            marginStart = dp(context, 5)
        }
    }

    private fun roundedBackground(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    private fun dp(context: Context, value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }
}
