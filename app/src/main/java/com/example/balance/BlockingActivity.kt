package com.example.balance

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class BlockingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blocking)

        val closeButton = findViewById<Button>(R.id.closeAppButton)
        closeButton.setOnClickListener {
            // Create an intent to go to the home screen
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_HOME)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish() // Close this blocking activity
        }
    }

    // Prevent the user from just pressing back to get to the blocked app
    override fun onBackPressed() {
        // Do nothing
    }
}
