package com.example

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView

class HomeScreen : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        val title = TextView(this)
        title.text = "الشاشة الرئيسية"
        root.addView(title)
        setContentView(root)
    }
}
