package com.example

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.TextView

object AppTheme {

    val purple = Color.rgb(103, 80, 164)

    val noteColors = listOf(
        Color.WHITE,
        Color.rgb(255, 243, 205),
        Color.rgb(221, 244, 231),
        Color.rgb(220, 235, 255),
        Color.rgb(243, 224, 255),
        Color.rgb(255, 224, 224),
        Color.rgb(255, 232, 210),
        Color.rgb(225, 245, 245)
    )

    fun dp(context: Context, value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }

    fun background(dark: Boolean): Int {
        return if (dark) Color.rgb(22, 23, 29)
        else Color.rgb(247, 247, 251)
    }

    fun surface(dark: Boolean): Int {
        return if (dark) Color.rgb(39, 40, 48)
        else Color.WHITE
    }

    fun text(dark: Boolean): Int {
        return if (dark) Color.WHITE
        else Color.rgb(35, 35, 43)
    }

    fun secondary(dark: Boolean): Int {
        return if (dark) Color.LTGRAY
        else Color.rgb(120, 120, 130)
    }

    fun rounded(
        context: Context,
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(context, radius).toFloat()
        }
    }

    fun label(
        context: Context,
        value: String,
        size: Float,
        dark: Boolean,
        bold: Boolean = false
    ): TextView {

        return TextView(context).apply {
            text = value
            textSize = size
            setTextColor(text(dark))

            if (bold) {
                setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            }
        }
    }

    fun button(
        context: Context,
        value: String,
        dark: Boolean,
        action: () -> Unit
    ): TextView {

        return TextView(context).apply {
            text = value
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(text(dark))

            setPadding(
                dp(context, 13),
                dp(context, 10),
                dp(context, 13),
                dp(context, 10)
            )

            background = rounded(
                context,
                surface(dark),
                14
            )

            setOnClickListener {
                performHapticFeedback(
                    android.view.HapticFeedbackConstants.VIRTUAL_KEY
                )
                action()
            }
        }
    }

    fun animate(view: View) {

        view.alpha = 0f
        view.translationY = dp(view.context, 12).toFloat()

        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(250)
            .start()
    }
}