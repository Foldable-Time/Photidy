package app.photidy

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import app.photidy.core.data.PhotidyGraph

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhotidyApp()
        }
    }

    override fun onResume() {
        super.onResume()
        // Photos can be added outside the app; MediaStore changes are observed while running,
        // and returning from system settings only needs a rescan when access itself changed.
        PhotidyGraph.photoRepository.refreshIfAccessChanged()
    }

    override fun onStop() {
        super.onStop()
        // Flush the debounced session and settings writes before the process can be killed.
        PhotidyGraph.photoRepository.flush()
        PhotidyGraph.settingsRepository.flushAsync()
    }
}
