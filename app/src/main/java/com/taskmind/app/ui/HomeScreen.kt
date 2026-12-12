package com.taskmind.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taskmind.app.data.TaskEntity
import java.text.SimpleDateFormat
import java.util.*

private val fmt = SimpleDateFormat("d MMM, HH:mm", Locale("tr"))
val categories = listOf("Genel", "İş", "Okul", "Sağlık", "Kişisel", "Alışveriş")

private fun dayStart(offsetDays: Int = 0): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    add(Calendar.DAY_OF_YEAR, offsetDays)
}.timeInMillis

@Composable
fun HomeScreen(vm: TaskViewModel = viewModel()) {
    val all by vm.tasks.collectAsState()
    var editing by remember { mutableStateOf<TaskEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val start = dayStart(); val end = dayStart(1)
    val today = all.filter { t -> t.dueAt == null && !t.done || (t.dueAt != null && t.dueAt < end && (!t.done || t.dueAt >= start)) }
    val upcoming = all.filter { !it.done && it.dueAt != null && it.dueAt >= end }
    val doneCount = today.count { it.done }
    val progress = if (today.isEmpty()) 0f else doneCount.toFloat() / today.size

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showEditor = true }, containerColor = Purple, shape = RoundedCornerShape(20.dp)) {
                Icon(Icons.Filled.Add, "Görev ekle")
            }
        }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Text("Taskmind", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
            item { ProgressCard(doneCount, today.size, progress) }
            item { SectionTitle("Bugün") }
            if (today.isEmpty()) item { Empty("Bugün için görev yok. + ile ekleyebilirsin.") }
            items(today, key = { it.id }) { t -> TaskCard(t, vm, onEdit = { editing = t; showEditor = true }) }
            item { SectionTitle("Yaklaşan") }
            if (upcoming.isEmpty()) item { Empty("Yaklaşan görev yok.") }
            items(upcoming, key = { it.id }) { t -> TaskCard(t, vm, onEdit = { editing = t; showEditor = true }) }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showEditor) TaskEditor(editing, onDismiss = { showEditor = false }, onSave = { vm.save(it); showEditor = false })
}

@Composable private fun SectionTitle(s: String) =
    Text(s, style = MaterialTheme.typography.titleMedium, color = PurpleSoft, modifier = Modifier.padding(top = 8.dp))

@Composable private fun Empty(s: String) =
    Text(s, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)

@Composable
private fun ProgressCard(done: Int, total: Int, p: Float) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(20.dp)) {
            Text("Günlük ilerleme", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("%${(p * 100).toInt()}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = PurpleSoft)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { p }, Modifier.fillMaxWidth().height(8.dp), color = Purple, trackColor = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text("$done / $total görev tamamlandı", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TaskCard(t: TaskEntity, vm: TaskViewModel, onEdit: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Card(
        Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(t.done, onCheckedChange = { vm.toggle(t) }, colors = CheckboxDefaults.colors(checkedColor = Purple))
            Column(Modifier.weight(1f)) {
                Text(t.title, fontWeight = FontWeight.Medium, textDecoration = if (t.done) TextDecoration.LineThrough else null)
                val sub = buildList {
                    t.dueAt?.let { add(fmt.format(Date(it))) }
                    add(t.category)
                    when (t.repeat) { "DAILY" -> add("Her gün"); "WEEKLY" -> add("Her hafta") }
                }.joinToString(" · ")
                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (t.description.isNotBlank())
                    Text(t.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Menü") }
                DropdownMenu(menu, { menu = false }) {
                    DropdownMenuItem(text = { Text("Düzenle") }, onClick = { menu = false; onEdit() })
                    DropdownMenuItem(text = { Text("1 saat ertele") }, onClick = { menu = false; vm.snooze(t, 60L * 60 * 1000) })
                    DropdownMenuItem(text = { Text("Yarına ertele") }, onClick = { menu = false; vm.snooze(t, 24L * 60 * 60 * 1000) })
                    DropdownMenuItem(text = { Text("Sil") }, onClick = { menu = false; vm.delete(t) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditor(task: TaskEntity?, onDismiss: () -> Unit, onSave: (TaskEntity) -> Unit) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf(task?.title ?: "") }
    var desc by remember { mutableStateOf(task?.description ?: "") }
    var cat by remember { mutableStateOf(task?.category ?: "Genel") }
    var repeat by remember { mutableStateOf(task?.repeat ?: "NONE") }
    var due by remember { mutableStateOf(task?.dueAt) }

    fun pick() {
        val c = Calendar.getInstance().apply { due?.let { timeInMillis = it } }
        DatePickerDialog(ctx, { _, y, m, d ->
            TimePickerDialog(ctx, { _, h, min ->
                due = Calendar.getInstance().apply { set(y, m, d, h, min, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (task == null) "Yeni görev" else "Görevi düzenle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Görev adı") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("Açıklama") })
                OutlinedButton(onClick = { pick() }) {
                    Icon(Icons.Filled.Schedule, null); Spacer(Modifier.width(8.dp))
                    Text(due?.let { fmt.format(Date(it)) } ?: "Tarih ve saat seç")
                }
                if (due != null) TextButton(onClick = { due = null }) { Text("Tarihi kaldır") }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { c -> FilterChip(cat == c, { cat = c }, label = { Text(c) }) }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("NONE" to "Tekrarsız", "DAILY" to "Her gün", "WEEKLY" to "Her hafta")) { (k, v) ->
                        FilterChip(repeat == k, { repeat = k }, label = { Text(v) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = title.isNotBlank(), onClick = {
                val base = task ?: TaskEntity(title = "")
                onSave(base.copy(title = title.trim(), description = desc.trim(), category = cat, repeat = if (due == null) "NONE" else repeat, dueAt = due))
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}
