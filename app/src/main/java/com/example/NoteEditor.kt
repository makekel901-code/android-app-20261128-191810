package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

public class NoteEditor : Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView titleView = new TextView(this);
        titleView.setText("محرر المذكرات والمهام");
        titleView.setTextSize(18f);
        root.addView(titleView);

        final EditText titleInput = new EditText(this);
        titleInput.setHint("عنوان المذكرة أو المهمة");
        root.addView(titleInput);

        final EditText contentInput = new EditText(this);
        contentInput.setHint("اكتب التفاصيل هنا...");
        root.addView(contentInput);

        Button saveBtn = new Button(this);
        saveBtn.setText("حفظ المذكرة");
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String t = titleInput.getText().toString();
                String c = contentInput.getText().toString();
                if (t.trim().isEmpty()) {
                    Toast.makeText(NoteEditor.this, "يرجى إدخال العنوان", Toast.LENGTH_SHORT).show();
                } else {
                    NotesRepository.addNote(NoteEditor.this, t, c);
                    Toast.makeText(NoteEditor.this, "تم الحفظ بنجاح", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });
        root.addView(saveBtn);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }
}
