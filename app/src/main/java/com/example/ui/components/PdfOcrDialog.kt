package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.media.PdfOcrExtractor
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors
import kotlinx.coroutines.launch

/**
 * Zero-permission PDF & Image picker with PdfRenderer page navigation, crop sliders,
 * and on-device ML Kit Devanagari/Latin OCR.
 */
@Composable
fun PdfOcrDialog(
    onDismiss: () -> Unit,
    onSaveSource: (name: String, kind: String, exam: String, classLevel: String, subject: String, medium: String, pagesIndexed: Int, notes: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val c = VlpColors.current

    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var isPdf by remember { mutableStateOf(false) }
    var fileName by remember { mutableStateOf("") }
    var pageCount by remember { mutableIntStateOf(0) }
    var pageIndex by remember { mutableIntStateOf(0) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var cropLeft by remember { mutableFloatStateOf(0.0f) }
    var cropTop by remember { mutableFloatStateOf(0.0f) }
    var cropRight by remember { mutableFloatStateOf(1.0f) }
    var cropBottom by remember { mutableFloatStateOf(1.0f) }

    var useDevanagari by remember { mutableStateOf(true) }
    var isBusy by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var extractedText by remember { mutableStateOf("") }

    var exam by remember { mutableStateOf("msce-scholarship") }
    var level by remember { mutableStateOf("class-4") }
    var subject by remember { mutableStateOf("marathi") }

    DisposableEffect(Unit) {
        onDispose { pageBitmap = null }
    }

    fun resolveDisplayName(uri: Uri): String {
        val cursor = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        }.getOrNull()
        cursor?.use {
            if (it.moveToFirst()) {
                val idx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return it.getString(idx).orEmpty()
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "imported-source"
    }

    fun loadPdfPage(uri: Uri, idx: Int) {
        scope.launch {
            isBusy = true
            statusMsg = "Rendering page ${idx + 1}…"
            val bmp = runCatching { PdfOcrExtractor.renderPdfPage(context, uri, idx) }.getOrNull()
            pageBitmap = bmp
            pageIndex = idx
            statusMsg = if (bmp != null) "Page ${idx + 1} / $pageCount ready." else "Could not render PDF page."
            isBusy = false
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pickedUri = uri
            isPdf = true
            fileName = resolveDisplayName(uri)
            extractedText = ""
            cropLeft = 0f; cropTop = 0f; cropRight = 1f; cropBottom = 1f
            scope.launch {
                isBusy = true
                val count = runCatching { PdfOcrExtractor.getPdfPageCount(context, uri) }.getOrDefault(0)
                pageCount = count
                if (count > 0) {
                    loadPdfPage(uri, 0)
                } else {
                    statusMsg = "PDF has no readable pages."
                    isBusy = false
                }
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pickedUri = uri
            isPdf = false
            fileName = resolveDisplayName(uri)
            pageCount = 1
            pageIndex = 0
            extractedText = ""
            cropLeft = 0f; cropTop = 0f; cropRight = 1f; cropBottom = 1f
            scope.launch {
                isBusy = true
                statusMsg = "Loading image…"
                pageBitmap = runCatching { PdfOcrExtractor.loadImageBitmap(context, uri) }.getOrNull()
                statusMsg = if (pageBitmap != null) "Image ready to crop & OCR." else "Could not load image."
                isBusy = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.DocumentScanner, contentDescription = null, tint = c.accent)
                Text("Scan PDF / Image (ML Kit OCR)")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f).testTag("ocr_pick_pdf_btn"),
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pick PDF", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f).testTag("ocr_pick_image_btn"),
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pick Image", maxLines = 1)
                    }
                }

                if (fileName.isNotBlank()) {
                    Text(
                        text = fileName,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = c.textMuted,
                        maxLines = 1,
                    )
                }

                val bmp = pageBitmap
                if (bmp != null) {
                    if (isPdf && pageCount > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = { pickedUri?.let { loadPdfPage(it, (pageIndex - 1).coerceAtLeast(0)) } },
                                enabled = pageIndex > 0 && !isBusy,
                            ) { Text("Prev") }
                            Text(
                                text = "Page ${pageIndex + 1} / $pageCount",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = c.text,
                            )
                            TextButton(
                                onClick = { pickedUri?.let { loadPdfPage(it, (pageIndex + 1).coerceAtMost(pageCount - 1)) } },
                                enabled = pageIndex < pageCount - 1 && !isBusy,
                            ) { Text("Next") }
                        }
                    }

                    // Page preview with live crop highlight box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .border(1.dp, c.border, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Source page preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                                .drawWithContent {
                                    drawContent()
                                    val x = size.width * cropLeft
                                    val y = size.height * cropTop
                                    val w = size.width * (cropRight - cropLeft).coerceAtLeast(0.08f)
                                    val h = size.height * (cropBottom - cropTop).coerceAtLeast(0.08f)
                                    drawRect(
                                        color = c.accent.copy(alpha = 0.14f),
                                        topLeft = Offset(x, y),
                                        size = Size(w, h),
                                    )
                                    drawRect(
                                        color = c.accent,
                                        topLeft = Offset(x, y),
                                        size = Size(w, h),
                                        style = Stroke(width = 3f),
                                    )
                                },
                        )
                    }

                    Text("Crop Region (Top / Bottom)", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                    Slider(value = cropTop, onValueChange = { cropTop = it.coerceAtMost(cropBottom - 0.1f) })
                    Slider(value = cropBottom, onValueChange = { cropBottom = it.coerceAtLeast(cropTop + 0.1f) })

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = useDevanagari,
                            onClick = { useDevanagari = true },
                            label = { Text("Marathi / Hindi") },
                        )
                        FilterChip(
                            selected = !useDevanagari,
                            onClick = { useDevanagari = false },
                            label = { Text("English") },
                        )
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                isBusy = true
                                statusMsg = "Running on-device ML Kit OCR…"
                                val cropped = runCatching {
                                    PdfOcrExtractor.cropBitmap(bmp, cropLeft, cropTop, cropRight, cropBottom)
                                }.getOrNull()
                                if (cropped != null) {
                                    val result = runCatching {
                                        PdfOcrExtractor.recognizeText(cropped, useDevanagari, cleanArtifacts = true)
                                    }
                                    if (cropped !== bmp) cropped.recycle()
                                    result.onSuccess { txt ->
                                        extractedText = txt
                                        statusMsg = if (txt.isBlank()) "No text found in crop area." else "Extracted ${txt.length} chars (OCR noise cleaned)."
                                    }.onFailure { err ->
                                        statusMsg = "OCR failed: ${err.message ?: "unknown error"}"
                                    }
                                }
                                isBusy = false
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
                        modifier = Modifier.fillMaxWidth().testTag("ocr_run_btn"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = c.onAccent)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (isBusy) "Processing…" else "Run OCR & Clean")
                    }
                }

                statusMsg?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = c.warning)
                }

                if (extractedText.isNotBlank() || pickedUri != null) {
                    OutlinedTextField(
                        value = extractedText,
                        onValueChange = { extractedText = it },
                        label = { Text("Extracted Passage / Notes") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = exam, onValueChange = { exam = it }, label = { Text("Exam") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val savedName = fileName.ifBlank { "scanned-source" }
                    val snippet = extractedText.take(260).replace("\n", " ").trim()
                    onSaveSource(
                        savedName,
                        if (isPdf) "books" else "visual",
                        exam,
                        level,
                        subject,
                        if (useDevanagari) "marathi" else "english",
                        pageCount.coerceAtLeast(1),
                        if (snippet.isNotBlank()) "OCR: $snippet" else "Imported from device via Android picker.",
                    )
                },
                enabled = pickedUri != null && !isBusy,
                modifier = Modifier.testTag("ocr_save_source_btn"),
            ) {
                Text("Save to Sources")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
