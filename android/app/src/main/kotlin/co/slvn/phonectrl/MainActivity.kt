package co.slvn.phonectrl

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import co.slvn.phonectrl.unbind.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Rust logging
        initLogging()

        val urlInput = findViewById<EditText>(R.id.serverUrlInput)
        val saveButton = findViewById<Button>(R.id.saveButton)

        // Load saved URL
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        urlInput.setText(prefs.getString("server_url", ""))

        saveButton.setOnClickListener {
            val url = urlInput.text.toString()
            prefs.edit().putString("server_url", url).apply()
            setServerUrl(url)
            Toast.makeText(this, "Saved: $url", Toast.LENGTH_SHORT).show()
        }

        // Prove the bridge works — log the greeting
        val greeting = getGreeting()
        android.util.Log.i("phonectrl", "Rust greeting: $greeting")
    }
}
