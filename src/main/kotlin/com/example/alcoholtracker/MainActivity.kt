package com.example.alcoholtracker

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "Hello World"
            textSize = 24f
        }
        setContentView(tv)
    }
}


//C:\Users\EelcoTimmerman\AppData\Local\Android\Sdk\platform-tools\adb.exe pair 192.168.1.215:<port>