package com.flipfocus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flipfocus.app.service.FocusService
import com.flipfocus.app.service.FocusState
import com.flipfocus.app.ui.home.HomeScreen
import com.flipfocus.app.ui.session.SessionScreen
import com.flipfocus.app.ui.theme.FlipFocusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlipFocusTheme {
                val state by FocusService.state.collectAsStateWithLifecycle()
                if (state is FocusState.Idle) HomeScreen() else SessionScreen(state)
            }
        }
    }
}