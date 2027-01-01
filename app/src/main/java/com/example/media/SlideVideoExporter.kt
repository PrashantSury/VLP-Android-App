package com.example.media

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.LessonRules
import com.example.data.LessonSlide
import com.example.ui.theme.VideoThemeSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class ExportedVideoResult(
    val file: File,
    val width: Int,
    val height: Int,
    val durationSec: Int,
    val hasAudio: Boolean,
    val slideCount: Int,
)

/**
 * Native Android MP4 exporter replacing desktop Pillow/FFmpeg rendering.
 * Draws 1280x720 16:9 Chai/video-theme slides with bundled Mukta Devanagari fonts &
 * Fluent classroom icons, encodes H.264 video via MediaCodec InputSurface, and optionally
 * muxes synthesized offline TextToSpeech narration as AAC audio.
 */
object SlideVideoExporter {
    private const val WIDTH = 1280
    private const val HEIGHT = 720
    private const val FPS = 10
    private const val VIDEO_BITRATE = 2_400_000
    private const val AUDIO_MIME = MediaFormat.MIMETYPE_AUDIO_AAC
    private const val VIDEO_MIME = MediaFormat.MIMETYPE_VIDEO_AVC
    private const val AUDIO_BITRATE = 96_000

    suspend fun exportLessonMp4(
        context: Context,
        seriesKey: String,
        episodeId: String,
        seriesLabel: String,
        languageCode: String,
        slides: List<LessonSlide>,
        theme: VideoThemeSpec,
        iconAtlas: FluentIconAtlas,
        playbackSpeed: Float = 1.0f,
        includeAudio: Boolean = true,
        onProgress: (String, Float) -> Unit = { _, _ -> },
    ): ExportedVideoResult = withContext(Dispatchers.IO) {
        require(slides.isNotEmpty()) { "Lesson has no slides to export." }
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = "${seriesKey}_${episodeId}_${theme.id}".replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val outFile = File(exportDir, "$safeName.mp4")
        if (outFile.exists()) outFile.delete()

        val muktaReg = ResourcesCompat.getFont(context, R.font.mukta_regular) ?: Typeface.SANS_SERIF
        val muktaBold = ResourcesCompat.getFont(context, R.font.mukta_bold) ?: Typeface.DEFAULT_BOLD
        val mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE

        // 1. Optional offline TTS WAV synthesis per slide
        val wavFiles = mutableListOf<File?>()
        val slideDurationsSec = mutableListOf<Double>()
        var anyWav = false

        if (includeAudio) {
            onProgress("Synthesizing offline narration…", 0.05f)
            val tts = initTtsBlocking(context, languageCode, playbackSpeed)
            if (tts != null) {
                try {
                    slides.forEachIndexed { idx, slide ->
                        onProgress("Narrating slide ${idx + 1}/${slides.size}…", 0.05f + 0.25f * (idx.toFloat() / slides.size))
                        val text = slide.narration.ifBlank { slide.heading.ifBlank { slide.question } }
                        val wav = File(exportDir, "tmp_tts_$idx.wav")
                        val ok = if (text.isNotBlank()) synthesizeWav(tts, text, wav) else false
                        if (ok && wav.length() > 44) {
                            wavFiles += wav
                            val wavSec = readWavDurationSec(wav)
                            slideDurationsSec += maxOf(3.0, wavSec + 0.6)
                            anyWav = true
                        } else {
                            wav.delete()
                            wavFiles += null
                            slideDurationsSec += (slide.durationSec.coerceIn(3, 12)).toDouble()
                        }
                    }
                } finally {
                    tts.stop()
                    tts.shutdown()
                }
            } else {
                slides.forEach { slide ->
                    wavFiles += null
                    slideDurationsSec += slide.durationSec.coerceIn(3, 10).toDouble()
                }
            }
        } else {
            slides.forEach { slide ->
                wavFiles += null
                slideDurationsSec += slide.durationSec.coerceIn(3, 8).toDouble()
            }
        }

        // Determine consistent audio sample rate from first valid WAV
        val firstWav = wavFiles.firstOrNull { it != null }
        val pcmInfo = firstWav?.let { readWavHeader(it) }
        val useAudio = anyWav && pcmInfo != null && pcmInfo.sampleRate > 0 && pcmInfo.channels in 1..2

        // 2. Render each slide bitmap at 1280x720
        val slideBitmaps = slides.mapIndexed { idx, slide ->
            onProgress("Rendering frame ${idx + 1}/${slides.size}…", 0.30f + 0.25f * (idx.toFloat() / slides.size))
            renderSlideBitmap(
                slide = slide,
                theme = theme,
                seriesLabel = seriesLabel,
                slideIndex = idx,
                slideCount = slides.size,
                iconAtlas = iconAtlas,
                reg = muktaReg,
                bold = muktaBold,
                mono = mono,
            )
        }

        // 3. Encode H.264 (+ optional AAC) into MP4 via MediaMuxer
        onProgress("Encoding H.264 MP4…", 0.58f)
        val totalSec = slideDurationsSec.sum()
        encodeSlidesToMp4(
            outFile = outFile,
            slideBitmaps = slideBitmaps,
            slideDurationsSec = slideDurationsSec,
            wavFiles = if (useAudio) wavFiles else emptyList(),
            sampleRate = pcmInfo?.sampleRate ?: 16000,
            channelCount = pcmInfo?.channels ?: 1,
            onEncodeProgress = { frac ->
                onProgress("Encoding H.264 MP4… ${(frac * 100).toInt()}%", 0.58f + 0.40f * frac)
            },
        )

        // Cleanup temporary WAV & Bitmap memory
        wavFiles.forEach { it?.delete() }
        slideBitmaps.forEach { it.recycle() }

        onProgress("Export complete", 1.0f)
        ExportedVideoResult(
            file = outFile,
            width = WIDTH,
            height = HEIGHT,
            durationSec = totalSec.toInt().coerceAtLeast(1),
            hasAudio = useAudio,
            slideCount = slides.size,
        )
    }

    fun openOrShareMp4(context: Context, file: File, share: Boolean) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = if (share) {
            Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "video/mp4")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        val chooser = Intent.createChooser(intent, if (share) "Share lesson video" else "Open lesson video")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun renderSlideBitmap(
        slide: LessonSlide,
        theme: VideoThemeSpec,
        seriesLabel: String,
        slideIndex: Int,
        slideCount: Int,
        iconAtlas: FluentIconAtlas,
        reg: Typeface,
        bold: Typeface,
        mono: Typeface,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val w = WIDTH.toFloat()
        val h = HEIGHT.toFloat()

        // Vertical gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h, theme.bgTop.toArgb(), theme.bgBottom.toArgb(), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Warm radial top glow
        val glowArgb = theme.glowColor.toArgb()
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, -h * 0.08f, w * 0.55f,
                Color.argb(56, Color.red(glowArgb), Color.green(glowArgb), Color.blue(glowArgb)),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, glowPaint)

        // Notebook grid or hex lattice
        if (theme.hasGrid) {
            val gridPaint = Paint().apply { color = Color.parseColor("#EFECE2"); strokeWidth = 2f }
            var gx = 0f
            while (gx < w) { canvas.drawLine(gx, 0f, gx, h, gridPaint); gx += 54f }
            var gy = 0f
            while (gy < h) { canvas.drawLine(0f, gy, w, gy, gridPaint); gy += 54f }
        }
        if (theme.hasHexLattice) {
            val r = 46f
            val dx = 1.5f * r
            val dy = (sqrt(3.0) * r).toFloat()
            val path = Path()
            val hexPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            var col = -1
            while (col < (w / dx).toInt() + 2) {
                var row = -1
                while (row < (h * 0.6f / dy).toInt() + 2) {
                    val cx = col * dx
                    val cy = row * dy + if (col % 2 != 0) dy / 2f else 0f
                    val fy = (1f - (cy / (h * 0.62f))).coerceIn(0f, 1f)
                    val a = (24f * fy).toInt()
                    if (a > 2) {
                        path.reset()
                        for (k in 0..5) {
                            val ang = Math.toRadians((60 * k).toDouble())
                            val px = cx + r * cos(ang).toFloat()
                            val py = cy + r * sin(ang).toFloat()
                            if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        path.close()
                        hexPaint.color = Color.argb(a, Color.red(glowArgb), Color.green(glowArgb), Color.blue(glowArgb))
                        canvas.drawPath(path, hexPaint)
                    }
                    row++
                }
                col++
            }
        }

        val pad = 56f
        val headColor = theme.headColor.toArgb()
        val bodyColor = theme.bodyColor.toArgb()
        val mutedColor = theme.mutedColor.toArgb()
        val accentColor = theme.accentColor.toArgb()
        val successColor = theme.successColor.toArgb()
        val cardFill = theme.cardFill.toArgb()
        val cardStroke = theme.cardStroke.toArgb()
        val chipStroke = theme.chipStroke.toArgb()

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        // Top chapter chip
        val chipText = slide.chapter.ifBlank { seriesLabel }
        val chipTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = reg; textSize = 24f; color = mutedColor
        }
        val chipW = min(chipTp.measureText(chipText) + 40f, 640f)
        val chipRect = RectF(pad, 36f, pad + chipW, 82f)
        strokePaint.color = chipStroke
        canvas.drawRoundRect(chipRect, 23f, 23f, strokePaint)
        canvas.drawText(chipText, chipRect.left + 20f, chipRect.centerY() + 8f, chipTp)

        // Top-right kind chip
        val kindLabel = when (slide.kind) {
            "hook" -> "सुरुवात · Hook"
            "steps" -> "समजून घ्या · Concept"
            "flow" -> "पद्धत · Method"
            "mcq" -> "प्रश्न · MCQ"
            "practice" -> "सराव · Practice"
            "recap" -> "उजळणी · Recap"
            "text" -> "उतारा · Passage"
            else -> slide.kind.uppercase(Locale.ROOT)
        }
        val kindTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = reg; textSize = 24f; color = bodyColor
        }
        val kindW = kindTp.measureText(kindLabel) + 64f
        val kindRect = RectF(w - pad - kindW, 36f, w - pad, 82f)
        canvas.drawRoundRect(kindRect, 23f, 23f, strokePaint)
        fillPaint.color = successColor
        canvas.drawCircle(kindRect.left + 22f, kindRect.centerY(), 7f, fillPaint)
        canvas.drawText(kindLabel, kindRect.left + 40f, kindRect.centerY() + 8f, kindTp)

        // Fluent classroom icon tile (from bundled 1,588-icon WebP atlas!)
        val iconEntry = iconAtlas.catalog[slide.iconKey]
            ?: iconAtlas.matchText("${slide.heading} ${slide.question} ${slide.narration}")
        val iconBmp = iconEntry?.let { iconAtlas.getIconBitmap(it.key) }
        if (iconBmp != null) {
            val dest = RectF(w - pad - kindW - 104f, 22f, w - pad - kindW - 22f, 104f)
            canvas.drawBitmap(iconBmp, Rect(0, 0, iconBmp.width, iconBmp.height), dest, Paint(Paint.FILTER_BITMAP_FLAG))
        }

        // Body content
        when (slide.kind) {
            "hook" -> {
                val hTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 68f; color = headColor }
                drawWrapped(canvas, slide.heading, hTp, pad, 200f, w - pad * 2f)
                fillPaint.color = accentColor
                canvas.drawRect(pad, 310f, pad + 180f, 318f, fillPaint)
                if (slide.subtitle.isNotBlank()) {
                    val sTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = reg; textSize = 36f; color = bodyColor }
                    drawWrapped(canvas, slide.subtitle, sTp, pad, 356f, w - pad * 2f)
                }
                if (slide.badge.isNotBlank()) {
                    val bTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 28f; color = headColor }
                    val bW = min(bTp.measureText(slide.badge) + 48f, w - pad * 2f)
                    val bRect = RectF(pad, 448f, pad + bW, 506f)
                    fillPaint.color = Color.argb(38, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                    canvas.drawRoundRect(bRect, 14f, 14f, fillPaint)
                    strokePaint.color = accentColor
                    canvas.drawRoundRect(bRect, 14f, 14f, strokePaint)
                    canvas.drawText(slide.badge, bRect.left + 24f, bRect.centerY() + 10f, bTp)
                }
            }

            "mcq", "practice" -> {
                var curY = 148f
                if (slide.tag.isNotBlank()) {
                    val tTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = mono; textSize = 22f; color = accentColor }
                    canvas.drawText(slide.tag, pad, curY, tTp)
                    curY += 28f
                }
                val qTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 40f; color = headColor }
                curY = drawWrapped(canvas, slide.question, qTp, pad, curY, w - pad * 2f) + 28f

                val opts = slide.options.take(4)
                val gap = 22f
                val cellW = (w - pad * 2f - gap) / 2f
                val cellH = 82f
                opts.forEachIndexed { i, opt ->
                    val col = i % 2
                    val row = i / 2
                    val left = pad + col * (cellW + gap)
                    val top = curY + row * (cellH + 18f)
                    val rect = RectF(left, top, left + cellW, top + cellH)
                    val isRight = slide.isCorrectOption(i + 1)
                    fillPaint.color = if (isRight) {
                        Color.argb(56, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                    } else {
                        cardFill
                    }
                    canvas.drawRoundRect(rect, 14f, 14f, fillPaint)
                    strokePaint.color = if (isRight) accentColor else cardStroke
                    strokePaint.strokeWidth = if (isRight) 4f else 2f
                    canvas.drawRoundRect(rect, 14f, 14f, strokePaint)
                    strokePaint.strokeWidth = 2f
                    val oTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        typeface = if (isRight) bold else reg
                        textSize = 30f
                        color = if (isRight) headColor else bodyColor
                    }
                    canvas.drawText("${i + 1}. $opt", rect.left + 22f, rect.centerY() + 10f, oTp)
                }
                if (slide.why.isNotBlank()) {
                    val wTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 26f; color = successColor }
                    drawWrapped(canvas, "स्पष्टीकरण: ${slide.why}", wTp, pad, curY + 218f, w - pad * 2f)
                }
            }

            else -> {
                val hTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 44f; color = headColor }
                var curY = if (slide.heading.isNotBlank()) {
                    drawWrapped(canvas, slide.heading, hTp, pad, 142f, w - pad * 2f) + 26f
                } else 142f
                val cardTop = curY
                val cardH = min(310f, (slide.rows.take(4).size * 64f + 36f).coerceAtLeast(140f))
                val cardRect = RectF(pad, cardTop, w - pad, cardTop + cardH)
                fillPaint.color = cardFill
                canvas.drawRoundRect(cardRect, 18f, 18f, fillPaint)
                strokePaint.color = cardStroke
                canvas.drawRoundRect(cardRect, 18f, 18f, strokePaint)
                val rTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = reg; textSize = 30f; color = bodyColor }
                var ry = cardTop + 52f
                slide.rows.take(4).forEachIndexed { i, row ->
                    val prefix = if (slide.kind == "flow") "${i + 1}. " else "• "
                    canvas.drawText(prefix + row, pad + 28f, ry, rTp)
                    ry += 62f
                }
                curY = cardTop + cardH + 22f

                // concept_flow diagram strip if present
                val flow = if (slide.diagramNodes.size >= 2) {
                    slide.diagramTitle.ifBlank { "Key Sequence" } to slide.diagramNodes
                } else {
                    LessonRules.autoSourceFlowDiagram(slide, if (slide.heading.any { it in '\u0900'..'\u097F' }) "mr" else "en")
                }
                if (flow != null) {
                    val nodes = flow.second.take(4)
                    val nodeGap = 24f
                    val nodeW = (w - pad * 2f - nodeGap * (nodes.size - 1)) / nodes.size
                    val nTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 21f; color = headColor }
                    nodes.forEachIndexed { idx, label ->
                        val lx = pad + idx * (nodeW + nodeGap)
                        val nr = RectF(lx, curY, lx + nodeW, curY + 52f)
                        fillPaint.color = Color.argb(38, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                        canvas.drawRoundRect(nr, 10f, 10f, fillPaint)
                        strokePaint.color = accentColor
                        canvas.drawRoundRect(nr, 10f, 10f, strokePaint)
                        canvas.drawText(label.take(18), nr.left + 14f, nr.centerY() + 7f, nTp)
                    }
                    curY += 68f
                }
                val note = slide.tip.ifBlank { slide.nextLesson }
                if (note.isNotBlank()) {
                    val tipTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 26f; color = accentColor }
                    canvas.drawText("★ $note", pad, min(curY + 24f, h - 92f), tipTp)
                }
            }
        }

        // Bottom footer progress bar
        val fTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = mono; textSize = 22f; color = mutedColor }
        val countText = "${(slideIndex + 1).toString().padStart(2, '0')} / ${slideCount.toString().padStart(2, '0')}"
        canvas.drawText(countText, pad, h - 32f, fTp)
        val durText = "${slide.durationSec}s"
        canvas.drawText(durText, w - pad - fTp.measureText(durText), h - 32f, fTp)
        val barLeft = pad + 110f
        val barRight = w - pad - 80f
        val barY = h - 42f
        fillPaint.color = cardStroke
        canvas.drawRoundRect(RectF(barLeft, barY, barRight, barY + 8f), 4f, 4f, fillPaint)
        val frac = ((slideIndex + 1).toFloat() / slideCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        fillPaint.color = accentColor
        canvas.drawRoundRect(RectF(barLeft, barY, barLeft + (barRight - barLeft) * frac, barY + 8f), 4f, 4f, fillPaint)

        return bmp
    }

    private fun drawWrapped(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Float,
    ): Float {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.05f)
            .setMaxLines(3)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    private fun encodeSlidesToMp4(
        outFile: File,
        slideBitmaps: List<Bitmap>,
        slideDurationsSec: List<Double>,
        wavFiles: List<File?>,
        sampleRate: Int,
        channelCount: Int,
        onEncodeProgress: (Float) -> Unit,
    ) {
        val vFormat = MediaFormat.createVideoFormat(VIDEO_MIME, WIDTH, HEIGHT).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
        }
        val vCodec = MediaCodec.createEncoderByType(VIDEO_MIME)
        vCodec.configure(vFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val inputSurface = vCodec.createInputSurface()
        vCodec.start()

        val hasAudio = wavFiles.isNotEmpty()
        var aCodec: MediaCodec? = null
        if (hasAudio) {
            val aFormat = MediaFormat.createAudioFormat(AUDIO_MIME, sampleRate, channelCount).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
            }
            aCodec = MediaCodec.createEncoderByType(AUDIO_MIME).apply {
                configure(aFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                start()
            }
        }

        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var vTrack = -1
        var aTrack = -1
        var muxerStarted = false
        val vBufInfo = MediaCodec.BufferInfo()
        val aBufInfo = MediaCodec.BufferInfo()

        fun startMuxerIfReady() {
            if (!muxerStarted && vTrack >= 0 && (!hasAudio || aTrack >= 0)) {
                muxer.start()
                muxerStarted = true
            }
        }

        fun drainVideo(eos: Boolean) {
            if (eos) vCodec.signalEndOfInputStream()
            while (true) {
                val outIdx = vCodec.dequeueOutputBuffer(vBufInfo, if (eos) 10_000 else 0)
                when {
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> if (!eos) break
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        vTrack = muxer.addTrack(vCodec.outputFormat)
                        startMuxerIfReady()
                    }
                    outIdx >= 0 -> {
                        val buf = vCodec.getOutputBuffer(outIdx)
                        if (buf != null && vBufInfo.size > 0 && muxerStarted && (vBufInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            buf.position(vBufInfo.offset)
                            buf.limit(vBufInfo.offset + vBufInfo.size)
                            muxer.writeSampleData(vTrack, buf, vBufInfo)
                        }
                        vCodec.releaseOutputBuffer(outIdx, false)
                        if ((vBufInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                    }
                }
            }
        }

        fun drainAudio(eos: Boolean) {
            val codec = aCodec ?: return
            while (true) {
                val outIdx = codec.dequeueOutputBuffer(aBufInfo, if (eos) 10_000 else 0)
                when {
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> if (!eos) break
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        aTrack = muxer.addTrack(codec.outputFormat)
                        startMuxerIfReady()
                    }
                    outIdx >= 0 -> {
                        val buf = codec.getOutputBuffer(outIdx)
                        if (buf != null && aBufInfo.size > 0 && muxerStarted && (aBufInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            buf.position(aBufInfo.offset)
                            buf.limit(aBufInfo.offset + aBufInfo.size)
                            muxer.writeSampleData(aTrack, buf, aBufInfo)
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((aBufInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                    }
                }
            }
        }

        fun queuePcm(pcm: ByteArray, length: Int, ptsUs: Long) {
            val codec = aCodec ?: return
            var offset = 0
            var curPts = ptsUs
            val bytesPerSec = sampleRate * channelCount * 2
            while (offset < length) {
                val inIdx = codec.dequeueInputBuffer(10_000)
                if (inIdx >= 0) {
                    val inBuf = codec.getInputBuffer(inIdx) ?: break
                    inBuf.clear()
                    val toWrite = min(inBuf.remaining(), length - offset)
                    inBuf.put(pcm, offset, toWrite)
                    codec.queueInputBuffer(inIdx, 0, toWrite, curPts, 0)
                    offset += toWrite
                    curPts += (toWrite.toLong() * 1_000_000L) / bytesPerSec.coerceAtLeast(1)
                }
                drainAudio(false)
            }
        }

        try {
            val totalFrames = slideDurationsSec.sumOf { (it * FPS).toInt().coerceAtLeast(FPS) }
            var writtenFrames = 0
            val bytesPerSample = channelCount * 2
            var audioPtsUs = 0L

            slideBitmaps.forEachIndexed { idx, bmp ->
                val frames = (slideDurationsSec[idx] * FPS).toInt().coerceAtLeast(FPS)
                if (hasAudio && aCodec != null) {
                    val wav = wavFiles.getOrNull(idx)
                    val targetBytes = (slideDurationsSec[idx] * sampleRate * bytesPerSample).toInt()
                    var wroteBytes = 0
                    if (wav != null && wav.exists()) {
                        val header = readWavHeader(wav)
                        val dataOffset = header?.dataOffset ?: 44
                        val raw = wav.readBytes()
                        if (raw.size > dataOffset) {
                            val pcmLen = min(raw.size - dataOffset, targetBytes)
                            val chunk = ByteArray(pcmLen)
                            System.arraycopy(raw, dataOffset, chunk, 0, pcmLen)
                            queuePcm(chunk, pcmLen, audioPtsUs)
                            audioPtsUs += (pcmLen.toLong() * 1_000_000L) / (sampleRate * bytesPerSample).coerceAtLeast(1)
                            wroteBytes += pcmLen
                        }
                    }
                    // Pad remaining slide duration with silence so audio/video stay synced
                    val remain = targetBytes - wroteBytes
                    if (remain > 0) {
                        val silence = ByteArray(min(remain, sampleRate * bytesPerSample))
                        var left = remain
                        while (left > 0) {
                            val n = min(left, silence.size)
                            queuePcm(silence, n, audioPtsUs)
                            audioPtsUs += (n.toLong() * 1_000_000L) / (sampleRate * bytesPerSample).coerceAtLeast(1)
                            left -= n
                        }
                    }
                    drainAudio(false)
                }
                for (f in 0 until frames) {
                    val surfaceCanvas = inputSurface.lockCanvas(null)
                    surfaceCanvas.drawBitmap(bmp, 0f, 0f, null)
                    inputSurface.unlockCanvasAndPost(surfaceCanvas)
                    drainVideo(false)
                    writtenFrames++
                    if (writtenFrames % FPS == 0) {
                        onEncodeProgress(writtenFrames.toFloat() / totalFrames.coerceAtLeast(1).toFloat())
                    }
                }
            }

            if (hasAudio && aCodec != null) {
                val inIdx = aCodec.dequeueInputBuffer(10_000)
                if (inIdx >= 0) {
                    aCodec.queueInputBuffer(inIdx, 0, 0, audioPtsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                }
                drainAudio(true)
            }
            drainVideo(true)
        } finally {
            runCatching { vCodec.stop() }
            runCatching { vCodec.release() }
            runCatching { inputSurface.release() }
            runCatching { aCodec?.stop() }
            runCatching { aCodec?.release() }
            runCatching { if (muxerStarted) muxer.stop() }
            runCatching { muxer.release() }
        }
    }

    private data class WavHeader(val sampleRate: Int, val channels: Int, val dataOffset: Int, val dataSize: Int)

    private fun readWavHeader(file: File): WavHeader? = runCatching {
        val bytes = file.readBytes()
        if (bytes.size < 44) return null
        val bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val channels = bb.getShort(22).toInt()
        val sampleRate = bb.getInt(24)
        var pos = 12
        while (pos + 8 <= bytes.size) {
            val tag = String(bytes, pos, 4, Charsets.US_ASCII)
            val size = bb.getInt(pos + 4)
            if (tag == "data") {
                return WavHeader(sampleRate, channels, pos + 8, size)
            }
            pos += 8 + size
        }
        WavHeader(sampleRate, channels, 44, (bytes.size - 44).coerceAtLeast(0))
    }.getOrNull()

    private fun readWavDurationSec(file: File): Double {
        val h = readWavHeader(file) ?: return 3.0
        val bps = h.sampleRate * h.channels * 2
        return if (bps > 0) h.dataSize.toDouble() / bps.toDouble() else 3.0
    }

    private suspend fun initTtsBlocking(
        context: Context,
        languageCode: String,
        speed: Float,
    ): TextToSpeech? = suspendCancellableCoroutine { cont ->
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            val engine = instance
            if (status == TextToSpeech.SUCCESS && engine != null) {
                val locale = when (languageCode) {
                    "mr" -> Locale("mr", "IN")
                    "hi" -> Locale("hi", "IN")
                    else -> Locale("en", "IN")
                }
                val r = engine.setLanguage(locale)
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale("en", "IN"))
                }
                engine.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
                if (cont.isActive) cont.resume(engine)
            } else {
                engine?.shutdown()
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    private suspend fun synthesizeWav(
        tts: TextToSpeech,
        text: String,
        outFile: File,
    ): Boolean = suspendCancellableCoroutine { cont ->
        val uid = "vlp_export_${System.nanoTime()}"
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                if (utteranceId == uid && cont.isActive) cont.resume(true)
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (utteranceId == uid && cont.isActive) cont.resume(false)
            }
            override fun onError(utteranceId: String?, errorCode: Int) {
                if (utteranceId == uid && cont.isActive) cont.resume(false)
            }
        })
        val res = tts.synthesizeToFile(text, Bundle(), outFile, uid)
        if (res != TextToSpeech.SUCCESS && cont.isActive) cont.resume(false)
    }
}
