package com.example

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.text.TextWatcher
import android.text.Editable

class HomeScreen(
    private val context: Context,
    private val notes: List<Note>,
    private val dark: Boolean,
    private val onAdd: () -> Unit,
    private val onOpen: (Long) -> Unit,
    private val onOptions: (Note) -> Unit,
    private val onTheme: () -> Unit,
    private val onSettings: () -> Unit
) {

    private lateinit var list: LinearLayout
    private var query = ""

    fun create(): View {

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                AppTheme.dp(context, 18),
                AppTheme.dp(context, 18),
                AppTheme.dp(context, 18),
                AppTheme.dp(context, 12)
            )

            setBackgroundColor(AppTheme.background(dark))
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(
            AppTheme.label(
                context,
                "مذكرتي",
                27f,
                dark,
                true
            )
        )

        brand.addView(
            AppTheme.label(
                context,
                "كل أفكارك في مكان واحد",
                12f,
                dark
            )
        )

        header.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        header.addView(
            AppTheme.button(
                context,
                if (dark) "☀" else "☾",
                dark,
                onTheme
            )
        )

        header.addView(
            AppTheme.button(
                context,
                "⚙",
                dark,
                onSettings
            )
        )

        root.addView(header)

        val search = EditText(context).apply {

            hint = "⌕  ابحث في مذكراتك"
            textSize = 15f

            setTextColor(AppTheme.text(dark))
            setHintTextColor(AppTheme.secondary(dark))

            background = AppTheme.rounded(
                context,
                AppTheme.surface(dark),
                15
            )

            setPadding(
                AppTheme.dp(context, 15),
                0,
                AppTheme.dp(context, 15),
                0
            )

            singleLine = true
        }

        root.addView(
            search,
            LinearLayout.LayoutParams(
                -1,
                AppTheme.dp(context, 52)
            ).apply {
                topMargin = AppTheme.dp(context, 22)
                bottomMargin = AppTheme.dp(context, 18)
            }
        )

        root.addView(
            AppTheme.label(
                context,
                "مذكراتي",
                19f,
                dark,
                true
            )
        )

        val scroll = ScrollView(context)

        list = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                AppTheme.dp(context, 2),
                AppTheme.dp(context, 16),
                AppTheme.dp(context, 2),
                AppTheme.dp(context, 16)
            )
        }

        scroll.addView(list)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val addButton = TextView(context).apply {

            text = "＋   إنشاء مذكرة جديدة"
            textSize = 16f
            gravity = Gravity.CENTER

            setTextColor(android.graphics.Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)

            background = AppTheme.rounded(
                context,
                AppTheme.purple,
                17
            )

            elevation = AppTheme.dp(context, 5).toFloat()

            setPadding(
                0,
                AppTheme.dp(context, 15),
                0,
                AppTheme.dp(context, 15)
            )

            setOnClickListener { onAdd() }
        }

        root.addView(
            addButton,
            LinearLayout.LayoutParams(-1, AppTheme.dp(context, 55))
        )

        search.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                query = s?.toString() ?: ""
                render()
            }

            override fun afterTextChanged(s: Editable?) {}

        })

        render()

        return root
    }

    private fun render() {

        list.removeAllViews()

        val filtered = notes
            .filter { !it.deleted && !it.archived }
            .filter {
                it.title.contains(query, true) ||
                it.content.contains(query, true)
            }
            .sortedWith(
                compareByDescending<Note> { it.pinned }
                    .thenByDescending { it.updatedAt }
            )

        if (filtered.isEmpty()) {

            val empty = AppTheme.label(
                context,
                if (query.isBlank())
                    "📝\n\nلسه مفيش مذكرات\nابدأ بكتابة أول مذكرة ليك"
                else
                    "لا توجد نتائج مطابقة",
                17f,
                dark,
                true
            )

            empty.gravity = Gravity.CENTER

            empty.setPadding(
                0,
                AppTheme.dp(context, 65),
                0,
                AppTheme.dp(context, 65)
            )

            list.addView(empty)
            return
        }

        filtered.forEach { note ->

            val card = NoteCard(context).create(
                note,
                { onOpen(note.id) },
                { onOptions(note) }
            )

            list.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = AppTheme.dp(context, 13)
                }
            )
        }
    }
}