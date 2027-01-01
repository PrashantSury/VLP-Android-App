package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SourceResourceEntity
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.MonospaceBadge
import com.example.ui.components.PdfOcrDialog
import com.example.ui.components.PillTone
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.VlpCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors

private val ResourceTabs = listOf(
    "all" to "All",
    "syllabus" to "Syllabus",
    "books" to "Textbooks",
    "previous-papers" to "Previous Papers",
    "answer-keys" to "Answer Keys",
    "visual" to "Visual Assets",
    "missing" to "Missing",
    "history" to "Fetch History",
)

@Composable
fun SourcesLibraryScreen(
    state: VlpUiState,
    viewModel: VlpViewModel,
) {
    val c = VlpColors.current
    var activeTab by remember { mutableStateOf("all") }
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showOcrDialog by remember { mutableStateOf(false) }

    val filtered = remember(state.resources, activeTab, search) {
        val q = search.trim().lowercase()
        state.resources.filter { res ->
            val matchTab = activeTab == "all" || res.kind == activeTab
            val matchSearch = q.isEmpty() ||
                res.name.lowercase().contains(q) ||
                res.exam.lowercase().contains(q) ||
                res.subject.lowercase().contains(q)
            matchTab && matchSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Resource Overview", style = MaterialTheme.typography.titleLarge, color = c.text)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { showOcrDialog = true },
                        modifier = Modifier.testTag("sources_ocr_btn"),
                    ) {
                        Icon(Icons.Outlined.DocumentScanner, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Scan OCR")
                    }
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
                        modifier = Modifier.testTag("sources_add_btn"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("Known", state.resources.size.toString(), modifier = Modifier.weight(1f))
                StatTile("Ready", state.resources.count { it.status == "ready" }.toString(), c.success, modifier = Modifier.weight(1f))
                StatTile("Gaps", state.resources.count { it.status == "gap" }.toString(), c.warning, modifier = Modifier.weight(1f))
                StatTile("Review", state.resources.count { it.status == "needs_review" }.toString(), c.danger, modifier = Modifier.weight(1f))
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search files, subjects or exams") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search sources") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ResourceTabs) { (key, label) ->
                    FilterChip(
                        selected = activeTab == key,
                        onClick = { activeTab = key },
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { res ->
            ResourceItemCard(res)
        }

        if (filtered.isEmpty()) {
            item {
                VlpCard {
                    Text(
                        text = if (activeTab == "missing") "No recorded gaps match this view." else "No matching resources.",
                        color = c.textMuted,
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddSourceDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, kind, exam, level, subject, medium ->
                viewModel.addSource(name, kind, exam, level, subject, medium)
                showAddDialog = false
            },
        )
    }

    if (showOcrDialog) {
        PdfOcrDialog(
            onDismiss = { showOcrDialog = false },
            onSaveSource = { name, kind, exam, level, subject, medium, pages, notes ->
                viewModel.addSource(name, kind, exam, level, subject, medium, pages, notes)
                showOcrDialog = false
            },
        )
    }
}

@Composable
private fun ResourceItemCard(res: SourceResourceEntity) {
    val c = VlpColors.current
    val badgeLabel = when (res.kind) {
        "history" -> "RUN"
        "missing" -> "GAP"
        else -> "PDF"
    }
    val statusTone = when (res.status) {
        "ready" -> PillTone.SUCCESS
        "needs_review", "gap" -> PillTone.WARNING
        "failed" -> PillTone.DANGER
        else -> PillTone.INFO
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = c.bgElevated,
        border = BorderStroke(1.dp, c.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                    MonospaceBadge(badgeLabel)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = res.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = c.text,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${res.exam} · ${res.classLevel} · ${res.subject} · ${res.medium}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                StatusPill(res.status.replace("_", " "), statusTone)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = res.path,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = c.textSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (res.pagesIndexed > 0 || res.visualsCount > 0 || res.reviewPages > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${res.pagesIndexed} pages indexed · ${res.visualsCount} visuals · ${res.reviewPages} to review",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
            if (res.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(res.notes, style = MaterialTheme.typography.bodySmall, color = c.warning)
            }
        }
    }
}

@Composable
private fun AddSourceDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("syllabus") }
    var exam by remember { mutableStateOf("msce-scholarship") }
    var level by remember { mutableStateOf("class-4") }
    var subject by remember { mutableStateOf("maths") }
    var medium by remember { mutableStateOf("marathi") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Source Metadata") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Filename") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = kind, onValueChange = { kind = it }, label = { Text("Kind") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = medium, onValueChange = { medium = it }, label = { Text("Medium") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = exam, onValueChange = { exam = it }, label = { Text("Exam") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, kind, exam, level, subject, medium) },
                enabled = name.isNotBlank(),
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
