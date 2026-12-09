package com.bafigueiredo.greenly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.bafigueiredo.greenly.ui.GreenlyApp
import com.bafigueiredo.greenly.ui.GreenlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GreenlyTheme { GreenlyApp() } }
    }
}