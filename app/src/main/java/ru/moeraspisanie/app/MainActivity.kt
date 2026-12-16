package ru.moeraspisanie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ScheduleScreen() }
    }
}

@Composable
private fun ScheduleScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var data by remember { mutableStateOf(ScheduleStore.load(context)) }
    var selected by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<Lesson?>(null) }
    var editingIndex by remember { mutableIntStateOf(-1) }
    var showDialog by remember { mutableStateOf(false) }
    val bg = Color(0xFF101010)
    val surface = Color(0xFF202020)
    val fg = Color(0xFFF4F4F4)

    MaterialTheme(colorScheme = darkColorScheme(background = bg, surface = surface, primary = Color.White, onPrimary = Color.Black, onSurface = fg)) {
        Surface(Modifier.fillMaxSize(), color = bg) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 22.dp)) {
                Text("МОЁ РАСПИСАНИЕ", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("Уроки", color = fg, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScheduleStore.days.forEachIndexed { index, day ->
                        val short = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ")[index]
                        Box(Modifier.weight(1f).background(if (selected == index) Color.White else surface, RoundedCornerShape(12.dp)).clickable { selected = index }.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                            Text(short, color = if (selected == index) Color.Black else fg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(ScheduleStore.days[selected], color = fg, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        Text("${data[selected].orEmpty().size} уроков", color = Color.Gray, fontSize = 12.sp)
                    }
                    TextButton(onClick = {
                        val copy = data.toMutableMap(); copy[selected] = emptyList(); data = copy; ScheduleStore.save(context, data)
                    }) { Text("Очистить", color = Color.LightGray) }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    itemsIndexed(data[selected].orEmpty()) { index, lesson ->
                        Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(15.dp)).clickable { editing = lesson; editingIndex = index; showDialog = true }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.width(64.dp)) {
                                Text(lesson.start, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(lesson.end, color = Color.Gray, fontSize = 11.sp)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(lesson.name, color = fg, fontWeight = FontWeight.Medium)
                                if (lesson.room.isNotBlank()) Text("Кабинет ${lesson.room}", color = Color.Gray, fontSize = 12.sp)
                            }
                            Text("···", color = Color.Gray, fontSize = 20.sp)
                        }
                    }
                    if (data[selected].orEmpty().isEmpty()) item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) { Text("Пока нет уроков", color = Color.Gray) }
                    }
                }
                Button(onClick = { editing = null; editingIndex = -1; showDialog = true }, Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black), shape = RoundedCornerShape(15.dp)) { Text("Добавить урок", fontWeight = FontWeight.SemiBold) }
            }
        }
    }

    if (showDialog) {
        LessonDialog(initial = editing, onDismiss = { showDialog = false }, onDelete = {
            val copy = data.toMutableMap(); val list = copy[selected].orEmpty().toMutableList(); if (editingIndex in list.indices) list.removeAt(editingIndex); copy[selected] = list; data = copy; ScheduleStore.save(context, data); showDialog = false
        }, onSave = { lesson ->
            val copy = data.toMutableMap(); val list = copy[selected].orEmpty().toMutableList()
            if (editingIndex in list.indices) list[editingIndex] = lesson else list.add(lesson)
            copy[selected] = list.sortedBy { it.start }; data = copy; ScheduleStore.save(context, data); showDialog = false
        })
    }
}

@Composable
private fun LessonDialog(initial: Lesson?, onDismiss: () -> Unit, onDelete: () -> Unit, onSave: (Lesson) -> Unit) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var start by remember { mutableStateOf(initial?.start ?: "08:30") }
    var end by remember { mutableStateOf(initial?.end ?: "09:15") }
    var room by remember { mutableStateOf(initial?.room.orEmpty()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Новый урок" else "Изменить урок") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Предмет") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(start, { start = it }, Modifier.weight(1f), label = { Text("Начало") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text))
                    OutlinedTextField(end, { end = it }, Modifier.weight(1f), label = { Text("Конец") }, singleLine = true)
                }
                OutlinedTextField(room, { room = it }, label = { Text("Кабинет (необязательно)") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank() && validTime(start) && validTime(end) && start < end) onSave(Lesson(name.trim(), start, end, room.trim())) }) { Text("Сохранить") } },
        dismissButton = { Row { if (initial != null) TextButton(onClick = onDelete) { Text("Удалить") }; TextButton(onClick = onDismiss) { Text("Отмена") } } })
}

private fun validTime(value: String): Boolean {
    if (!value.matches(Regex("\\d{2}:\\d{2}"))) return false
    val hour = value.substring(0, 2).toIntOrNull() ?: return false
    val minute = value.substring(3, 5).toIntOrNull() ?: return false
    return hour in 0..23 && minute in 0..59
}
