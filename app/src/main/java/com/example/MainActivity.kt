package com.example

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import android.view.inputmethod.InputMethodManager
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var repository: NotesRepository

    private var notes = mutableListOf<Note>()

    private var darkMode = false

    private var showingEditor = false

    private val settings by lazy {
        getSharedPreferences(
            "my_notes_settings",
            Context.MODE_PRIVATE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = NotesRepository(this)

        darkMode = settings.getBoolean("dark_mode", false)

        reloadNotes()
        showHome()
    }

    private fun reloadNotes() {
        notes = repository.getAll()
    }

    private fun showHome() {

        showingEditor = false

        val screen = HomeScreen(
            context = this,
            notes = notes,
            dark = darkMode,

            onAdd = {
                showEditor(null)
            },

            onOpen = { id ->
                showEditor(id)
            },

            onOptions = { note ->
                showNoteOptions(note)
            },

            onTheme = {
                darkMode = !darkMode

                settings.edit()
                    .putBoolean("dark_mode", darkMode)
                    .apply()

                showHome()
            },

            onSettings = {
                showSettings()
            }
        )

        setContentView(screen.create())
    }

    private fun showEditor(id: Long?) {

        showingEditor = true

        val note = notes.find { it.id == id }

        val editor = NoteEditor(
            context = this,
            note = note,
            dark = darkMode,

            onSave = { title, content, color ->

                val updated = if (note != null) {

                    note.apply {
                        this.title = title
                        this.content = content
                        this.color = color
                        this.updatedAt = System.currentTimeMillis()
                    }

                } else {

                    Note(
                        id = System.currentTimeMillis(),
                        title = title,
                        content = content,
                        color = color
                    )
                }

                repository.save(updated)
                reloadNotes()

                Toast.makeText(
                    this,
                    "تم حفظ المذكرة بنجاح",
                    Toast.LENGTH_SHORT
                ).show()
            },

            onBack = {
                hideKeyboard()
                reloadNotes()
                showHome()
            }
        )

        setContentView(editor.create())
    }

    private fun showNoteOptions(note: Note) {

        val options = arrayOf(
            if (note.pinned) "إلغاء التثبيت" else "تثبيت",
            "أرشفة المذكرة",
            "نسخ المحتوى",
            "حذف المذكرة"
        )

        AlertDialog.Builder(this)
            .setTitle("خيارات المذكرة")
            .setItems(options) { _, which ->

                when (which) {

                    0 -> {
                        repository.togglePin(note.id)
                        reloadNotes()
                        showHome()
                    }

                    1 -> {
                        repository.toggleArchive(note.id)
                        reloadNotes()
                        showHome()
                    }

                    2 -> {

                        val clipboard = getSystemService(
                            Context.CLIPBOARD_SERVICE
                        ) as ClipboardManager

                        clipboard.setPrimaryClip(
                            ClipData.newPlainText(
                                note.title,
                                note.content
                            )
                        )

                        Toast.makeText(
                            this,
                            "تم نسخ المحتوى",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    3 -> confirmDelete(note)
                }
            }
            .show()
    }

    private fun confirmDelete(note: Note) {

        AlertDialog.Builder(this)
            .setTitle("حذف المذكرة")
            .setMessage("هل تريد نقل هذه المذكرة إلى سلة المحذوفات؟")
            .setPositiveButton("حذف") { _, _ ->

                repository.delete(note.id)

                reloadNotes()
                showHome()

                Toast.makeText(
                    this,
                    "تم نقل المذكرة إلى سلة المحذوفات",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showSettings() {

        val options = arrayOf(
            "الوضع الليلي",
            "الوضع النهاري",
            "سلة المحذوفات",
            "عدد المذكرات",
            "حول التطبيق"
        )

        AlertDialog.Builder(this)
            .setTitle("إعدادات مذكرتي")
            .setItems(options) { _, which ->

                when (which) {

                    0 -> setThemeMode(true)

                    1 -> setThemeMode(false)

                    2 -> showTrash()

                    3 -> {

                        Toast.makeText(
                            this,
                            "إجمالي المذكرات: ${notes.count { !it.deleted }}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    4 -> {

                        AlertDialog.Builder(this)
                            .setTitle("مذكرتي")
                            .setMessage(
                                "تطبيق احترافي لإدارة المذكرات والأفكار.\n\nالإصدار الأول."
                            )
                            .setPositiveButton("حسنًا", null)
                            .show()
                    }
                }
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun showTrash() {

        val deleted = notes.filter { it.deleted }

        if (deleted.isEmpty()) {

            AlertDialog.Builder(this)
                .setTitle("سلة المحذوفات")
                .setMessage("سلة المحذوفات فارغة.")
                .setPositiveButton("إغلاق", null)
                .show()

            return
        }

        val names = deleted.map {
            it.title.ifBlank { "بدون عنوان" }
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("سلة المحذوفات")
            .setItems(names) { _, index ->

                val selected = deleted[index]

                AlertDialog.Builder(this)
                    .setTitle(selected.title)
                    .setItems(
                        arrayOf("استعادة المذكرة", "حذف نهائي")
                    ) { _, action ->

                        if (action == 0) {
                            repository.restore(selected.id)
                        } else {
                            repository.permanentlyDelete(selected.id)
                        }

                        reloadNotes()
                        showHome()
                    }
                    .show()
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun setThemeMode(dark: Boolean) {

        darkMode = dark

        settings.edit()
            .putBoolean("dark_mode", dark)
            .apply()

        showHome()
    }

    private fun hideKeyboard() {

        val imm = getSystemService(
            Context.INPUT_METHOD_SERVICE
        ) as InputMethodManager

        imm.hideSoftInputFromWindow(
            currentFocus?.windowToken,
            0
        )
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {

        if (showingEditor) {
            hideKeyboard()
            reloadNotes()
            showHome()
        } else {
            super.onBackPressed()
        }
    }
}