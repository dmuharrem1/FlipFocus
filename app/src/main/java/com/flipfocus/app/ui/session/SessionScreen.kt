package com.flipfocus.app.ui.session

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipfocus.app.service.FocusService
import com.flipfocus.app.service.FocusState
import com.flipfocus.app.ui.theme.Alpenglow
import com.flipfocus.app.util.TimeFormat

@Composable
fun SessionScreen(state: FocusState) {
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (state) {
            is FocusState.Waiting -> {
                Text(
                    "Telefonu ters çevirip masaya koy",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text("${state.subjectName} · ${state.targetMs / 60_000} dk")
                Spacer(Modifier.height(32.dp))
                OutlinedButton(onClick = { FocusService.cancel(context) }) { Text("Vazgeç") }
            }

            is FocusState.Running -> {
                Text(state.subjectName, style = MaterialTheme.typography.titleMedium)
                Text(TimeFormat.clock(state.remainingMs + 999), fontSize = 56.sp)
                Text("${state.altitudeM} m")
                if (state.liftWarning) {
                    Spacer(Modifier.height(16.dp))
                    Text("Sis yaklaşıyor! Telefonu geri koy", color = Alpenglow)
                }
            }

            is FocusState.Finished -> {
                Text(
                    if (state.success) "Zirvedesin" else "Sis bastırdı",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (state.success) "${state.subjectName} · +${state.durationMs / 6_000} m"
                    else "${TimeFormat.minutes(state.durationMs)} tırmandın, zirveye ulaşamadın",
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))
                Button(onClick = { FocusService.dismissResult() }) {
                    Text(if (state.success) "Kampa dön" else "Tekrar dene")
                }
            }

            FocusState.Idle -> Unit
        }
    }
}