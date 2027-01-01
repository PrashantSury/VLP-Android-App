package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.VlpApplication
import com.example.ui.theme.VlpColors

/**
 * Searchable browser for all 1,588 bundled multilingual Fluent Classroom icons (EN/MR/HI).
 */
@Composable
fun FluentIconPickerDialog(
    selectedKey: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val context = LocalContext.current
    val atlas = remember(context) { (context.applicationContext as? VlpApplication)?.iconAtlas }
    val c = VlpColors.current
    var query by remember { mutableStateOf("") }
    val matches = remember(atlas, query) { atlas?.search(query, limit = 60).orEmpty() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Classroom Icons (${atlas?.size ?: 0})")
                Text(
                    text = "Search in English, Marathi, or Hindi",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("e.g. medal, पुस्तक, bird, सूरज") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search icons") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(matches, key = { it.key }) { entry ->
                        val bmp = remember(entry.key) { atlas?.getIconBitmap(entry.key) }
                        val isSel = entry.key == selectedKey
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) c.warningBg else c.bgElevated,
                            border = BorderStroke(1.dp, if (isSel) c.accent else c.border),
                            modifier = Modifier.clickable { onSelect(entry.key) },
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = entry.en,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = entry.mr.ifBlank { entry.en },
                                    fontSize = 9.sp,
                                    color = c.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedKey.isNotBlank()) {
                TextButton(onClick = { onSelect("") }) { Text("Clear Icon") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
