package com.example

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView

class NoteEditor(
    private val context: Context,
    private val note: Note?,
    private val dark: Boolean,
    private val onSave: (String, String, Int) -> Unit,
    private val onBack: () -> Unit
) {

    private lateinit var titleInput: EditText
    private lateinit var contentInput: EditText

    private var selectedColor = note?.color ?: Color.WHITE

    fun create(): View {

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                AppTheme.dp(context, 18),
                AppTheme.dp(context, 15),
                AppTheme.dp(context, 18),
                AppTheme.dp(context, 15)
            )

            setBackgroundColor(AppTheme.background(dark))
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        header.addView(
            AppTheme.button(context, "‹ رجوع", dark) {
                save()
                onBack()
            }
        )

        header.addView(
            AppTheme.label(
                context,
                "تحرير المذكرة",
                18f,
                dark,
                true
            ),
            LinearLayout.LayoutParams(0, -2, 1f).apply {
                marginStart = AppTheme.dp(context, 12)
            }
        )

        header.addView(
            AppTheme.button(context, "✓ حفظ", dark) {
                save()
                onBack()
            }
        )

        root.addView(header)

        titleInput = EditText(context).apply {
            hint = "عنوان المذكرة"
            textSize = 23f
            setTypeface(null, android.graphics.Typeface.BOLD)

            setTextColor(AppTheme.text(dark))
            setHintTextColor(AppTheme.secondary(dark))

            setText(note?.title ?: "")
            singleLine = true
            background = null
        }

        root.addView(
            titleInput,
            LinearLayout.LayoutParams(-1, AppTheme.dp(context, 70))
        )

        contentInput = EditText(context).apply {
            hint = "اكتب أفكارك وملاحظاتك هنا..."
            textSize = 17f
            gravity = Gravity.TOP

            setTextColor(AppTheme.text(dark))
            setHintTextColor(AppTheme.secondary(dark))

            setText(note?.content ?: "")
            background = null
            minLines = 10

            setPadding(
                0,
                AppTheme.dp(context, 12),
                0,
                AppTheme.dp(context, 12)
            )
        }

        val scroll = ScrollView(context)
        scroll.addView(contentInput)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        root.addView(
            AppTheme.label(
                context,
                "ألوان المذكرة",
                14f,
                dark,
                true
            )
        )

        val colors = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        AppTheme.noteColors.forEachIndexed { index, color ->

            val colorView = View(context).apply {

                background = AppTheme.rounded(
                    context,
                    color,
                    30
                )

                alpha = if (selectedColor == color) 1f else 0.55f

                setOnClickListener {

                    selectedColor = color

                    for (i in 0 until colors.childCount) {
                        colors.getChildAt(i).alpha =
                            if (i == index) 1f else 0.55f
                    }
                }
            }

            colors.addView(
                colorView,
                LinearLayout.LayoutParams(
                    AppTheme.dp(context, 34),
                    AppTheme.dp(context, 34)
                ).apply {
                    setMargins(
                        AppTheme.dp(context, 5),
                        AppTheme.dp(context, 10),
                        AppTheme.dp(context, 5),
                        AppTheme.dp(context, 10)
                    )
                }
            )
        }

        root.addView(colors)

        return root
    }

    private fun save() {

        val title = titleInput.text.toString().trim()
        val content = contentInput.text.toString()

        if (title.isBlank() && content.isBlank()) return

        onSave(title, content, selectedColor)
    }
}