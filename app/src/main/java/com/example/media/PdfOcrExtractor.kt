package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import com.example.data.LessonRules
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Native Android replacement for desktop Tesseract 300 DPI PDF cropping:
 * uses PdfRenderer (zero extra dependencies) + ML Kit on-device OCR (Devanagari + Latin)
 * via zero-permission Document/Photo Picker URIs.
 */
object PdfOcrExtractor {

    suspend fun getPdfPageCount(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            PdfRenderer(pfd).use { renderer -> renderer.pageCount }
        } ?: 0
    }

    suspend fun renderPdfPage(
        context: Context,
        uri: Uri,
        pageIndex: Int,
        targetWidthPx: Int = 1400,
    ): Bitmap? = withContext(Dispatchers.IO) {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                if (renderer.pageCount == 0) return@use null
                val safeIndex = pageIndex.coerceIn(0, renderer.pageCount - 1)
                renderer.openPage(safeIndex).use { page ->
                    val scale = targetWidthPx.toFloat() / page.width.coerceAtLeast(1).toFloat()
                    val outW = targetWidthPx.coerceIn(480, 2200)
                    val outH = (page.height * scale).toInt().coerceIn(320, 3200)
                    val bitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }
        }
    }

    suspend fun loadImageBitmap(context: Context, uri: Uri, maxDim: Int = 1600): Bitmap? =
        withContext(Dispatchers.IO) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }

    fun cropBitmap(
        source: Bitmap,
        leftFrac: Float,
        topFrac: Float,
        rightFrac: Float,
        bottomFrac: Float,
    ): Bitmap {
        val l = leftFrac.coerceIn(0f, 0.9f)
        val t = topFrac.coerceIn(0f, 0.9f)
        val r = rightFrac.coerceIn(l + 0.08f, 1f)
        val b = bottomFrac.coerceIn(t + 0.08f, 1f)
        val x = (source.width * l).toInt().coerceIn(0, source.width - 1)
        val y = (source.height * t).toInt().coerceIn(0, source.height - 1)
        val w = ((source.width * (r - l)).toInt()).coerceIn(1, source.width - x)
        val h = ((source.height * (b - t)).toInt()).coerceIn(1, source.height - y)
        return Bitmap.createBitmap(source, x, y, w, h)
    }

    suspend fun recognizeText(
        bitmap: Bitmap,
        useDevanagari: Boolean = true,
        cleanArtifacts: Boolean = true,
    ): String {
        val raw = runMlKit(bitmap, useDevanagari)
        if (!cleanArtifacts) return raw
        return raw.lines()
            .map { line -> LessonRules.cleanOcrNoise(line, isOption = false) }
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }

    private suspend fun runMlKit(bitmap: Bitmap, useDevanagari: Boolean): String =
        suspendCancellableCoroutine { cont ->
            val options = if (useDevanagari) {
                DevanagariTextRecognizerOptions.Builder().build()
            } else {
                TextRecognizerOptions.DEFAULT_OPTIONS
            }
            val recognizer = TextRecognition.getClient(options)
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    recognizer.close()
                    if (cont.isActive) cont.resume(result.text.trim())
                }
                .addOnFailureListener { err ->
                    recognizer.close()
                    if (cont.isActive) cont.resumeWithException(err)
                }
            cont.invokeOnCancellation {
                runCatching { recognizer.close() }
            }
        }
}
