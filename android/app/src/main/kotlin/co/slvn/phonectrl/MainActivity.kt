package co.slvn.phonectrl

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import co.slvn.phonectrl.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initLogging()

        lifecycleScope.launch {
            val serverUrl = dataStore.data.map { prefs ->
                prefs[SERVER_URL_KEY] ?: ""
            }.first()
            binding.serverUrlInput.setText(serverUrl)
        }

        binding.saveButton.setOnClickListener {
            val url = binding.serverUrlInput.text.toString()
            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[SERVER_URL_KEY] = url
                }
                setServerUrl(url)
                Snackbar.make(binding.root, "Saved: $url", Snackbar.LENGTH_SHORT).show()
            }
        }

        val greeting = getGreeting()
        android.util.Log.i("phonectrl", "Rust greeting: $greeting")
    }

    companion object {
        private val SERVER_URL_KEY = stringPreferencesKey("server_url")
    }
}