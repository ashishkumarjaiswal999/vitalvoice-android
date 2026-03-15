package com.vitalvoice.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.vitalvoice.app.navigation.NavGraph
import com.vitalvoice.app.ui.theme.VitalVoiceTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ── Temporary API key debug log — REMOVE BEFORE RELEASE ───────────
        Log.d("APIKEY", "Gemini key = '${BuildConfig.GEMINI_API_KEY}'")
        Log.d("APIKEY", "ElevenLabs key = '${BuildConfig.ELEVEN_LABS_API_KEY}'")

        // Draws content behind system bars (edge-to-edge on Android 12+)
        enableEdgeToEdge()

        setContent {
            VitalVoiceTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController)
                }
            }
        }
    }
}