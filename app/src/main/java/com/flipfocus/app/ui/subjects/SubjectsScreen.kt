package com.flipfocus.app.ui.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flipfocus.app.data.Subject
import com.flipfocus.app.ui.components.MountainScene
import com.flipfocus.app.ui.home.ThinBar
import com.flipfocus.app.ui.theme.*
import com.flipfocus.app.util.Mountains
import java.util.Locale

private val CardShape = RoundedCornerShape(22.dp)

private fun Modifier.glass(): Modifier = this
    .clip(CardShape)
    .background(Glass)
    .border(0.8.dp, GlassBorder, CardShape)

private fun meters(value: Int): String = String.format(Locale.forLanguageTag("tr-TR"), "%,d", value)

@Composable
fun SubjectsScreen(vm: SubjectsViewModel = viewModel()) {
    val ui by vm.uiState.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Subject?>(null) }

    Box(Modifier.fillMaxSize()) {
        MountainScene(Modifier.fillMaxSize(), dim = 0.55f)

        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 24.dp, bottom = 180.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text("Dağlarım", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                    Text(
                        "Her ders Uludağ'dan Everest'e uzanan bir rota. Dakikada ${Mountains.METERS_PER_MINUTE} m tırmanırsın.",
                        color = Mist,
                        fontSize = 13.sp
                    )
                }
            }

            item {
                GoalCard(ui.dailyGoalMinutes, onChange = vm::setDailyGoal)
            }

            items(ui.rows, key = { it.subject.id }) { row ->
                SubjectCard(row, onDelete = { toDelete = row.subject })
            }
        }

        FloatingActionButton(
            onClick = { showAdd = true },
            containerColor = Sand,
            contentColor = Ground,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 96.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Ders ekle")
        }
    }

    if (showAdd) {
        AddSubjectDialog(
            onDismiss = { showAdd = false },
            onConfirm = { name, color -> vm.addSubject(name, color) }
        )
    }

    toDelete?.let { subject ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("${subject.name} silinsin mi?") },
            text = { Text("Bu derse ait tüm tırmanışlar da silinecek. Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteSubject(subject)
                    toDelete = null
                }) { Text("Sil") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("İptal") } }
        )
    }
}

@Composable
private fun GoalCard(minutes: Int, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().glass().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Günlük hedef", color = Mist, fontSize = 12.sp)
            val h = minutes / 60
            val m = minutes % 60
            Text(
                when {
                    h > 0 && m > 0 -> "$h sa $m dk"
                    h > 0 -> "$h saat"
                    else -> "$m dk"
                },
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                "Günde ${meters(minutes * Mountains.METERS_PER_MINUTE)} m",
                color = Mist,
                fontSize = 11.sp
            )
        }
        RoundButton("−") { onChange((minutes - 15).coerceAtLeast(15)) }
        Spacer(Modifier.width(8.dp))
        RoundButton("+") { onChange((minutes + 15).coerceAtMost(600)) }
    }
}

@Composable
private fun RoundButton(symbol: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = Color.White, fontSize = 20.sp)
    }
}

@Composable
private fun SubjectCard(row: SubjectRow, onDelete: () -> Unit) {
    val climb = row.climb
    Column(Modifier.fillMaxWidth().glass().padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(row.subject.colorArgb)))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(row.subject.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(
                    if (climb.allDone) "Tüm dağlar fethedildi"
                    else "${climb.conqueredCount + 1}. dağ · ${climb.mountain.name}",
                    color = if (climb.allDone) Sand else Mist,
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Sil", tint = Mist)
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(Modifier.padding(end = 12.dp)) {
            ThinBar(climb.progress)
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${meters(climb.climbedOnMountain)} / ${meters(climb.mountain.heightM)} m",
                    color = Color.White,
                    fontSize = 12.sp
                )
                Text(
                    "${row.successCount} zirve · ${row.failCount} sis",
                    color = Mist,
                    fontSize = 12.sp
                )
            }
            if (climb.conqueredCount > 0) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Mountains.ladder.take(climb.conqueredCount).forEach { m ->
                        Text(
                            m.name,
                            color = Ground,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Sand)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddSubjectDialog(onDismiss: () -> Unit, onConfirm: (String, Int) -> Boolean) {
    var name by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(SubjectColors.first()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni ders") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = { Text("Ders adı") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = { error?.let { Text(it) } }
                )
                Spacer(Modifier.height(8.dp))
                Text("Renk", fontSize = 12.sp, color = Mist)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SubjectColors.forEach { c ->
                        Box(
                            Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(if (c == color) 3.dp else 0.dp, Color.White, CircleShape)
                                .clickable { color = c }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (onConfirm(name, color)) onDismiss()
                else error = if (name.isBlank()) "Ders adı boş olamaz" else "Bu ders zaten var"
            }) { Text("Ekle") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}