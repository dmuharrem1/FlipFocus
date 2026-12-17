package com.flipfocus.app.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flipfocus.app.ui.theme.*
import com.flipfocus.app.util.TimeFormat

private val TARGET_OPTIONS = listOf(1, 15, 25, 45, 60, 90)

@Composable
fun HomeScreen(vm: HomeViewModel = viewModel()) {
    val ui by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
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

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Box(Modifier.fillMaxWidth().height(220.dp)) {
            MountainHeader(Modifier.fillMaxSize())
            Text(
                "Bugün hangi\ndağa çıkıyoruz?",
                modifier = Modifier.statusBarsPadding().padding(20.dp),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                color = if (dark) Snow else SummitNight
            )
        }

        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DailyGoalCard(ui.todayMs, ui.dailyGoalMinutes)

            SectionLabel("Ders")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ui.subjects, key = { it.id }) { subject ->
                    FilterChip(
                        selected = subject.id == ui.selected?.id,
                        onClick = { vm.selectSubject(subject.id) },
                        label = { Text(subject.name) },
                        shape = CircleShape,
                        leadingIcon = {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(Color(subject.colorArgb), CircleShape)
                            )
                        }
                    )
                }
            }

            SectionLabel("Süre")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TARGET_OPTIONS) { min ->
                    FilterChip(
                        selected = min == ui.targetMinutes,
                        onClick = { vm.setTarget(min) },
                        label = { Text("$min dk") },
                        shape = CircleShape
                    )
                }
                item {
                    val isCustom = ui.targetMinutes !in TARGET_OPTIONS
                    FilterChip(
                        selected = isCustom,
                        onClick = { showCustom = true },
                        label = { Text(if (isCustom) "Özel: ${ui.targetMinutes} dk" else "Özel") },
                        shape = CircleShape
                    )
                }
            }

            Text(
                "${ui.targetMinutes} dakika = ${ui.targetMinutes * 10} m tırmanış",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = onStart,
                enabled = ui.selected != null,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (dark) Alpenglow else SummitNight,
                    contentColor = if (dark) SummitNight else Snow
                ),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Tırmanışa başla", style = MaterialTheme.typography.titleMedium)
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
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun DailyGoalCard(todayMs: Long, goalMinutes: Int) {
    val goalMs = goalMinutes * 60_000L
    val progress = if (goalMs == 0L) 0f else (todayMs.toFloat() / goalMs).coerceIn(0f, 1f)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Günlük hedef",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${TimeFormat.minutes(todayMs)} / ${TimeFormat.minutes(goalMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = Alpenglow,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                strokeCap = StrokeCap.Round
            )
            if (progress >= 1f) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Bugünün zirvesine ulaştın",
                    color = GoldenHour,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun MountainHeader(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val sky = if (dark) SummitNight else DawnPink
    val far = if (dark) GlacierBlue else Alpenglow
    val near = if (dark) NightSurface else GlacierBlue
    val cap = if (dark) DawnPink else Snow

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(sky)
        if (dark) {
            listOf(0.1f to 0.15f, 0.3f to 0.08f, 0.55f to 0.2f, 0.85f to 0.1f, 0.92f to 0.32f)
                .forEach { (x, y) -> drawCircle(Snow, radius = 2f, center = Offset(w * x, h * y)) }
        }
        drawCircle(GoldenHour, radius = h * 0.16f, center = Offset(w * 0.74f, h * 0.62f))

        val farPath = Path().apply {
            moveTo(0f, h * 0.80f)
            cubicTo(w * 0.12f, h * 0.68f, w * 0.22f, h * 0.72f, w * 0.33f, h * 0.60f)
            lineTo(w * 0.44f, h * 0.30f)
            lineTo(w * 0.52f, h * 0.48f)
            cubicTo(w * 0.65f, h * 0.62f, w * 0.80f, h * 0.55f, w, h * 0.66f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farPath, far)

        val capPath = Path().apply {
            moveTo(w * 0.44f, h * 0.30f)
            lineTo(w * 0.403f, h * 0.40f)
            lineTo(w * 0.44f, h * 0.37f)
            lineTo(w * 0.465f, h * 0.42f)
            lineTo(w * 0.483f, h * 0.395f)
            close()
        }
        drawPath(capPath, cap)

        val nearPath = Path().apply {
            moveTo(0f, h * 0.92f)
            cubicTo(w * 0.20f, h * 0.80f, w * 0.42f, h * 0.88f, w * 0.62f, h * 0.78f)
            cubicTo(w * 0.80f, h * 0.70f, w * 0.90f, h * 0.78f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(nearPath, near)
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