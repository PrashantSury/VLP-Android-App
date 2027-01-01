package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.VlpApplication
import com.example.data.LessonRules
import com.example.data.LessonSlide
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MuktaFontFamily
import com.example.ui.theme.VideoThemeSpec
import kotlin.math.cos
import kotlin.math.sin

/**
 * 16:9 Compose slide canvas mirroring src/vlp/render/chai.py backdrop, header chips,
 * hairline cards, MCQ answer highlight, and footer progress bar.
 */
@Composable
fun SlidePreviewCard(
    slide: LessonSlide,
    theme: VideoThemeSpec,
    seriesLabel: String,
    slideIndex: Int,
    slideCount: Int,
    revealAnswer: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val kindLabel = when (slide.kind) {
        "hook" -> "सुरुवात · Hook"
        "steps" -> "समजून घ्या · Concept"
        "flow" -> "पद्धत · Method"
        "mcq" -> "प्रश्न · MCQ"
        "practice" -> "सराव · Practice"
        "recap" -> "उजळणी · Recap"
        "text" -> "उतारा · Passage"
        else -> slide.kind.uppercase()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)),
            )
            .border(1.dp, theme.cardStroke, RoundedCornerShape(10.dp)),
    ) {
        // Backdrop decoration (hex lattice for chai_dark/hybrid, notebook grid for light_whiteboard)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Top warm radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.glowColor.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.5f, -h * 0.08f),
                    radius = w * 0.55f,
                ),
                center = Offset(w * 0.5f, -h * 0.08f),
                radius = w * 0.55f,
            )
            if (theme.hasGrid) {
                val step = 18.dp.toPx()
                val gridColor = Color(0xFFEFECE2)
                var x = 0f
                while (x < w) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < h) {
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    y += step
                }
            }
            if (theme.hasHexLattice) {
                val r = 16.dp.toPx()
                val dx = 1.5f * r
                val dy = (kotlin.math.sqrt(3.0) * r).toFloat()
                val path = Path()
                var col = -1
                while (col < (w / dx).toInt() + 2) {
                    var row = -1
                    while (row < (h * 0.58f / dy).toInt() + 2) {
                        val cx = col * dx
                        val cy = row * dy + if (col % 2 != 0) dy / 2f else 0f
                        val fy = (1f - (cy / (h * 0.62f))).coerceIn(0f, 1f)
                        val alpha = 0.09f * fy
                        if (alpha > 0.01f) {
                            path.reset()
                            for (k in 0..5) {
                                val ang = Math.toRadians((60 * k).toDouble())
                                val px = cx + r * cos(ang).toFloat()
                                val py = cy + r * sin(ang).toFloat()
                                if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
                            }
                            path.close()
                            drawPath(path, color = theme.glowColor.copy(alpha = alpha), style = Stroke(width = 1f))
                        }
                        row++
                    }
                    col++
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top chips row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, theme.chipStroke, RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = slide.chapter.ifBlank { seriesLabel },
                        fontFamily = MuktaFontFamily,
                        fontSize = 9.sp,
                        color = theme.mutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val context = LocalContext.current
                    val atlas = remember(context) { (context.applicationContext as? VlpApplication)?.iconAtlas }
                    val fluentEntry = remember(atlas, slide.iconKey, slide.heading, slide.question, slide.narration) {
                        if (atlas == null) null
                        else atlas.catalog[slide.iconKey]
                            ?: atlas.matchText("${slide.heading} ${slide.question} ${slide.narration}")
                    }
                    val fluentBmp = remember(atlas, fluentEntry?.key) {
                        fluentEntry?.let { atlas?.getIconBitmap(it.key) }
                    }
                    if (fluentBmp != null && fluentEntry != null) {
                        Image(
                            bitmap = fluentBmp.asImageBitmap(),
                            contentDescription = fluentEntry.en,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        val iconMatch = LessonRules.matchClassroomIcon(slide)
                        if (iconMatch != null) {
                            val vector = when (slide.iconKey.ifBlank { iconMatch.key }) {
                                "medal" -> Icons.Outlined.EmojiEvents
                                "calendar" -> Icons.Outlined.CalendarToday
                                "abacus" -> Icons.Outlined.Calculate
                                "book" -> Icons.Outlined.AutoStories
                                "bulb" -> Icons.Outlined.Lightbulb
                                "pencil" -> Icons.Outlined.Edit
                                "target" -> Icons.Outlined.TrackChanges
                                else -> Icons.Outlined.CheckCircle
                            }
                            Box(
                                modifier = Modifier
                                    .size(19.dp)
                                    .clip(CircleShape)
                                    .background(theme.accentColor.copy(alpha = 0.14f))
                                    .border(1.dp, theme.accentColor.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = vector,
                                    contentDescription = iconMatch.label,
                                    tint = theme.accentColor,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .border(1.dp, theme.chipStroke, RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(theme.successColor),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = kindLabel,
                            fontFamily = MuktaFontFamily,
                            fontSize = 9.sp,
                            color = theme.bodyColor,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Center slide content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                when (slide.kind) {
                    "hook" -> {
                        Text(
                            text = slide.heading,
                            fontFamily = MuktaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = theme.headColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp, bottom = 6.dp)
                                .width(56.dp)
                                .height(2.5.dp)
                                .background(theme.accentColor),
                        )
                        if (slide.subtitle.isNotBlank()) {
                            Text(
                                text = slide.subtitle,
                                fontFamily = MuktaFontFamily,
                                fontSize = 11.5.sp,
                                color = theme.bodyColor,
                                maxLines = 2,
                            )
                        }
                        if (slide.badge.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(theme.accentColor.copy(alpha = 0.14f))
                                    .border(1.dp, theme.accentColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = slide.badge,
                                    fontFamily = MuktaFontFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = theme.headColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    "mcq", "practice" -> {
                        if (slide.tag.isNotBlank()) {
                            Text(
                                text = slide.tag,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 8.5.sp,
                                color = theme.accentColor,
                            )
                        }
                        Text(
                            text = slide.question,
                            fontFamily = MuktaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp,
                            color = theme.headColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(6.dp))
                        val opts = slide.options.take(4)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            opts.chunked(2).forEachIndexed { rowIdx, pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    pair.forEachIndexed { colIdx, opt ->
                                        val optNumber = rowIdx * 2 + colIdx + 1
                                        val isCorrect = revealAnswer && slide.isCorrectOption(optNumber)
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isCorrect) theme.accentColor.copy(alpha = 0.22f) else theme.cardFill)
                                                .border(
                                                    width = if (isCorrect) 1.5.dp else 1.dp,
                                                    color = if (isCorrect) theme.accentColor else theme.cardStroke,
                                                    shape = RoundedCornerShape(6.dp),
                                                )
                                                .padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "$optNumber. $opt",
                                                fontFamily = MuktaFontFamily,
                                                fontSize = 9.5.sp,
                                                color = if (revealAnswer && !isCorrect) theme.mutedColor else theme.headColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            if (isCorrect) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Correct option",
                                                    tint = theme.successColor,
                                                    modifier = Modifier.size(11.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (revealAnswer && slide.why.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "स्पष्टीकरण: ${slide.why}",
                                fontFamily = MuktaFontFamily,
                                fontSize = 8.5.sp,
                                color = theme.successColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    else -> {
                        if (slide.heading.isNotBlank()) {
                            Text(
                                text = slide.heading,
                                fontFamily = MuktaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = theme.headColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.cardFill)
                                .border(1.dp, theme.cardStroke, RoundedCornerShape(8.dp))
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            slide.rows.take(4).forEachIndexed { idx, rowText ->
                                Text(
                                    text = if (slide.kind == "flow") "${idx + 1}. $rowText" else "• $rowText",
                                    fontFamily = MuktaFontFamily,
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    color = theme.bodyColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        val flowPair = if (slide.diagramNodes.size >= 2) {
                            slide.diagramTitle.ifBlank { "Key Sequence" } to slide.diagramNodes
                        } else {
                            LessonRules.autoSourceFlowDiagram(slide, if (slide.heading.any { it in '\u0900'..'\u097F' }) "mr" else "en")
                        }
                        if (flowPair != null) {
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = flowPair.first,
                                    fontFamily = MuktaFontFamily,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.accentColor,
                                    maxLines = 1,
                                )
                                flowPair.second.take(4).forEachIndexed { nIdx, node ->
                                    if (nIdx > 0) {
                                        Text("→", fontSize = 8.sp, color = theme.accentColor)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(theme.accentColor.copy(alpha = 0.14f))
                                            .border(1.dp, theme.accentColor.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = node,
                                            fontFamily = MuktaFontFamily,
                                            fontSize = 7.sp,
                                            color = theme.headColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                        if (slide.tip.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "★ ${slide.tip}",
                                fontFamily = MuktaFontFamily,
                                fontSize = 9.sp,
                                color = theme.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        } else if (slide.nextLesson.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = slide.nextLesson,
                                fontFamily = MuktaFontFamily,
                                fontSize = 9.sp,
                                color = theme.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Bottom progress bar matching chai.py _footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${(slideIndex + 1).toString().padStart(2, '0')} / ${slideCount.coerceAtLeast(1).toString().padStart(2, '0')}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 8.5.sp,
                    color = theme.mutedColor,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(theme.cardStroke),
                ) {
                    val fraction = ((slideIndex + 1).toFloat() / slideCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(theme.accentColor),
                    )
                }
                Text(
                    text = "${slide.durationSec}s",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 8.5.sp,
                    color = theme.mutedColor,
                )
            }
        }
    }
}
