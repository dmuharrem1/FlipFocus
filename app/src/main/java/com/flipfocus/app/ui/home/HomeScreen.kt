package com.flipfocus.app.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flipfocus.app.ui.components.MountainScene
import com.flipfocus.app.ui.theme.*
import com.flipfocus.app.util.Mountains
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TR = Locale.forLanguageTag("tr-TR")

@Composable
fun HomeScreen(vm: HomeViewModel = viewModel()) {
    val ui by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showCustom by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { vm.start() }

    val onStart: () -> Unit = {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            vm.start()
        }
    }

    val today = remember {
        LocalDate.now()
            .format(DateTimeFormatter.ofPattern("EEEE, d MMMM", TR))
            .replaceFirstChar { it.titlecase(TR) }
    }

    Box(Modifier.fillMaxSize()) {
        MountainScene(Modifier.fillMaxSize())

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 28.dp)) {
                Text(today, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Bugün hangi\ndağa çıkıyoruz?",
                    color = Color.White,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.weight(1f))

            Column(
                Modifier
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Glass)
                    .border(0.8.dp, GlassBorder, RoundedCornerShape(26.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val goalMs = ui.dailyGoalMinutes * 60_000L
                val progress = if (goalMs == 0L) 0f else (ui.todayMs.toFloat() / goalMs).coerceIn(0f, 1f)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Label("Bugün")
                    Text(
                        "${ui.todayMs / 60_000} / ${ui.dailyGoalMinutes} dk",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
                ThinBar(progress)

                Spacer(Modifier.height(4.dp))
                Label("Ders")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ui.subjects, key = { it.id }) { subject ->
                        GlassChip(
                            text = subject.name,
                            selected = subject.id == ui.selected?.id,
                            dot = Color(subject.colorArgb),
                            onClick = { vm.selectSubject(subject.id) }
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Label("Süre")
                DurationStepper(
                    minutes = ui.targetMinutes,
                    onChange = { vm.setTarget(it) },
                    onEdit = { showCustom = true }
                )

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onStart,
                    enabled = ui.selected != null,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Sand, contentColor = Ground),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Tırmanışa başla", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }

    if (showCustom) {
        CustomDurationDialog(
            initial = ui.targetMinutes,
            onDismiss = { showCustom = false },
            onConfirm = {
                vm.setTarget(it)
                showCustom = false
            }
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(text, color = Mist, fontSize = 12.sp)
}

@Composable
fun ThinBar(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.18f))
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .clip(CircleShape)
                .background(Sand)
        )
    }
}

@Composable
fun GlassChip(text: String, selected: Boolean, onClick: () -> Unit, dot: Color? = null) {
    val shape = CircleShape
    Row(
        Modifier
            .clip(shape)
            .background(if (selected) Color.White else Color.White.copy(alpha = 0.06f))
            .border(0.8.dp, if (selected) Color.White else Color.White.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dot != null) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text,
            color = if (selected) Ground else Color.White,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
private fun DurationStepper(minutes: Int, onChange: (Int) -> Unit, onEdit: () -> Unit) {
    val lower = (if (minutes % 5 == 0) minutes - 5 else minutes - minutes % 5).coerceAtLeast(5)
    val upper = (minutes - minutes % 5 + 5).coerceAtMost(240)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepButton("−") { onChange(lower) }
        Column(
            Modifier
                .weight(1f)
                .clip(CircleShape)
                .clickable(onClick = onEdit)
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$minutes dk", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
            Text(
                "${minutes * Mountains.METERS_PER_MINUTE} m · düzenle",
                color = Mist,
                fontSize = 11.sp
            )
        }
        StepButton("+") { onChange(upper) }
    }
}

@Composable
private fun StepButton(symbol: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = Color.White, fontSize = 22.sp)
    }
}

@Composable
private fun CustomDurationDialog(initial: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var text by remember { mutableStateOf(initial.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Özel süre") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it.filter { c -> c.isDigit() }.take(3)
                    error = null
                },
                label = { Text("Dakika (1-240)") },
                singleLine = true,
                isError = error != null,
                supportingText = { error?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val value = text.toIntOrNull()
                if (value == null || value !in 1..240) {
                    error = "1 ile 240 arasında bir sayı gir"
                } else {
                    onConfirm(value)
                }
            }) { Text("Tamam") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}