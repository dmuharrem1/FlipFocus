package com.flipfocus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flipfocus.app.data.OnboardingStore
import com.flipfocus.app.service.FocusService
import com.flipfocus.app.service.FocusState
import com.flipfocus.app.ui.AppRoot
import com.flipfocus.app.ui.onboarding.OnboardingScreen
import com.flipfocus.app.ui.session.SessionScreen
import com.flipfocus.app.ui.theme.FlipFocusTheme
import com.flipfocus.app.ui.theme.Ground
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val onboarding = OnboardingStore(applicationContext)

        setContent {
            FlipFocusTheme {
                val scope = rememberCoroutineScope()
                val done by onboarding.done.collectAsStateWithLifecycle(initialValue = null)
                val state by FocusService.state.collectAsStateWithLifecycle()

                when {
                    done == null -> Box(Modifier.fillMaxSize().background(Ground))
                    done == false -> OnboardingScreen(onFinish = { scope.launch { onboarding.markDone() } })
                    state is FocusState.Idle -> AppRoot()
                    else -> SessionScreen(state)
                }
            }
        }
    }
}