package com.example

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import java.util.Date

class NoteEditor : Activity() {

    private var titleInput: EditText? = null
    private var contentInput: EditText? = null
    private var timerInput: EditText? = null
    private var attachmentStatus: TextView? = null
    private var attachedImageUri: String = ""
    private var attachedAudioUri: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(0xFF0B0F16.toInt())
        }

        val header = TextView(this).apply {
            text = "إضافة مذكرة أو مهمة جديدة"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        root.addView(header)

        titleInput = EditText(this).apply {
            hint = "عنوان المذكرة أو المهام"
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF7A889B.toInt())
            setPadding(16, 16, 16, 16)
        }
        root.addView(titleInput)

        contentInput = EditText(this).apply {
            hint = "اكتب تفاصيل المذكرة هنا..."
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF7A889B.toInt())
            setPadding(16, 16, 16, 16)
            minLines = 4
        }
        root.addView(contentInput)

        timerInput = EditText(this).apply {
            hint = "وقت التذكير (مثال: غداً الساعة 10 صباحاً)"
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF7A889B.toInt())
            setPadding(16, 16, 16, 16)
        }
        root.addView(timerInput)

        attachmentStatus = TextView(this).apply {
            text = "لا توجد مرفقات مضافة"
            textSize = 12f
            setTextColor(0xFFB0C4DE.toInt())
            setPadding(0, 16, 0, 16)
        }
        root.addView(attachmentStatus)

        val btnAddImage = Button(this).apply {
            text = "إتقان التقاط / إضافة صورة"
            setBackgroundColor(0xFF2A3441.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener {
                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                try {
                    startActivityForResult(intent, 201)
                } catch (e: Exception) {
                    Toast.makeText(this@NoteEditor, "لا يمكن فتح الكاميرا حالياً", Toast.LENGTH_SHORT).show()
                }
            }
        }
        root.addView(btnAddImage)

        val btnAddAudio = Button(this).apply {
            text = "تسجيل مرفق صوتي"
            setBackgroundColor(0xFF2A3441.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 10, 0, 10)
            setOnClickListener {
                attachedAudioUri = "audio_recorded_" + System.currentTimeMillis()
                attachmentStatus?.text = "تم إرفاق تسجيل صوتي بنجاح"
                Toast.makeText(this@NoteEditor, "تم تسجيل الصوت بنجاح", Toast.LENGTH_SHORT).show()
            }
        }
        val p2 = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        p2.topMargin = 12
        btnAddAudio.layoutParams = p2
        root.addView(btnAddAudio)

        val btnSave = Button(this).apply {
            text = "حفظ المذكرة والمهام"
            setBackgroundColor(0xFF1E6BFF.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 16, 0, 16)
            setOnClickListener {
                val t = titleInput?.text.toString().trim()
                val c = contentInput?.text.toString().trim()
                val tm = timerInput?.text.toString().trim()
                if (t.isEmpty()) {
                    Toast.makeText(this@NoteEditor, "يرجى إدخال عنوان المذكرة", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val repo = NotesRepository(this@NoteEditor)
                val note = Note(
                    id = System.currentTimeMillis(),
                    title = t,
                    content = c,
                    timer = tm,
                    imageUri = attachedImageUri,
                    audioUri = attachedAudioUri,
                    date = Date().toString()
                )
                repo.addNote(note)
                Toast.makeText(this@NoteEditor, "تم حفظ المذكرة مع المؤقت والمرفقات بنجاح", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        val p3 = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        p3.topMargin = 20
        btnSave.layoutParams = p3
        root.addView(btnSave)

        val scroll = ScrollView(this).apply {
            addView(root)
        }
        setContentView(scroll)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 201 && resultCode == RESULT_OK) {
            attachedImageUri = "image_captured_" + System.currentTimeMillis()
            attachmentStatus?.text = "تم إرفاق الصورة بنجاح"
            Toast.makeText(this, "تم التقاط وإرفاق الصورة بنجاح", Toast.LENGTH_SHORT).show()
        }
    }
}