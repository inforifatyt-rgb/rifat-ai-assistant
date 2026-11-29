package com.rifat.aiassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.rifat.aiassistant.ui.navigation.AppNavGraph
import com.rifat.aiassistant.ui.theme.RifatAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RifatAITheme {
                AppNavGraph()
            }
        }
    }
}
