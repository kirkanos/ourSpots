package com.kirkanos.ourspots

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.kirkanos.ourspots.ui.navigation.OurSpotsApp
import com.kirkanos.ourspots.ui.theme.OurSpotsAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OurSpotsAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    OurSpotsApp()
                }
            }
        }
    }
}
