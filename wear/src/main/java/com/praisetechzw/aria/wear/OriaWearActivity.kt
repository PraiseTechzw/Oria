package com.praisetechzw.aria.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class OriaWearActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OriaWearApp()
        }
    }
}

@Composable
fun OriaWearApp() {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            androidx.wear.compose.material3.TimeText(
                modifier = Modifier.fillMaxWidth(),
                content = { Text(text = "ORIA", modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)) }
            )
        }
    ) {
        Text(
            text = "Daily Verse",
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            style = androidx.compose.material3.MaterialTheme.typography.titleLarge
        )
    }
}
