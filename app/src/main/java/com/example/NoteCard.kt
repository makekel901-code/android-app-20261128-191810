package com.example

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class NoteCard(private val context: Context) {

    fun create(
        note: Note,
        onOpen: () -> Unit,
        onOptions: () -> Unit
    ): LinearLayout {

        val card = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                AppTheme.dp(context, 16),
                AppTheme.dp(context, 15),
                AppTheme.dp(context, 16),
                AppTheme.dp(context, 12)
            )

            background = AppTheme.rounded(
                context,
                note.color,
                19
            )

            elevation = AppTheme.dp(context, 3).toFloat()

            setOnClickListener { onOpen() }
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        if (note.pinned) {

            header.addView(
                TextView(context).apply {
                    text = "📌"
                    textSize = 15f
                    setPadding(0, 0, AppTheme.dp(context, 8), 0)
                }
            )
        }

        header.addView(
            TextView(context).apply {
                text = note.title.ifBlank { "بدون عنوان" }
                textSize = 17f
                setTextColor(Color.rgb(35, 35, 40))
                setTypeface(null, android.graphics.Typeface.BOLD)
                maxLines = 2
            },
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        card.addView(header)

        if (note.content.isNotBlank()) {

            card.addView(
                TextView(context).apply {
                    text = note.content
                    textSize = 14f
                    setTextColor(Color.rgb(75, 75, 80))
                    maxLines = 5

                    setPadding(
                        0,
                        AppTheme.dp(context, 9),
                        0,
                        AppTheme.dp(context, 8)
                    )
                }
            )
        }

        val footer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        footer.addView(
            TextView(context).apply {

                text = java.text.SimpleDateFormat(
                    "dd/MM/yyyy",
                    java.util.Locale.getDefault()
                ).format(java.util.Date(note.updatedAt))

                textSize = 11f
                setTextColor(Color.DKGRAY)

            },
            LinearLayout.LayoutParams(0, AppTheme.dp(context, 32), 1f)
        )

        footer.addView(
            TextView(context).apply {
                text = "⋮"
                textSize = 24f
                gravity = Gravity.CENTER
                setTextColor(Color.DKGRAY)
                setPadding(AppTheme.dp(context, 12), 0, AppTheme.dp(context, 12), 0)
                setOnClickListener {
                    onOptions()
                }
            }
        )

        card.addView(footer)

        AppTheme.animate(card)

        return card
    }
}