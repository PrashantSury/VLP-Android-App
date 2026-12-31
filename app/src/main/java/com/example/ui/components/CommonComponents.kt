package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PipelineStage
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors

enum class PillTone { SUCCESS, WARNING, DANGER, INFO, MUTED }

@Composable
fun StatusPill(
    text: String,
    tone: PillTone,
    modifier: Modifier = Modifier,
) {
    val c = VlpColors.current
    val (bg, fg) = when (tone) {
        PillTone.SUCCESS -> c.successBg to c.success
        PillTone.WARNING -> c.warningBg to c.warning
        PillTone.DANGER -> c.dangerBg to c.danger
        PillTone.INFO -> c.bgHover to c.info
        PillTone.MUTED -> c.bgHover to c.textMuted
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun VlpCard(
    modifier: Modifier = Modifier,
    padding: Dp = 14.dp,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = VlpColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = c.bgElevated,
        border = BorderStroke(1.dp, borderColor ?: c.border),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    accent: Color? = null,
    modifier: Modifier = Modifier,
) {
    val c = VlpColors.current
    VlpCard(modifier = modifier, padding = 12.dp) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent ?: c.text,
            fontFamily = JetBrainsMonoFamily,
            maxLines = 1,
        )
    }
}

@Composable
fun ProgressRing(
    done: Int,
    total: Int,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val c = VlpColors.current
    val pct = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = 3.5.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = c.borderStrong,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke),
            )
            drawArc(
                color = c.accent,
                startAngle = -90f,
                sweepAngle = 360f * pct,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${(pct * 100).toInt()}%",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFamily,
            color = c.text,
        )
    }
}

@Composable
fun StageTrackDots(
    currentStage: PipelineStage,
    modifier: Modifier = Modifier,
) {
    val c = VlpColors.current
    val reached = PipelineStage.entries.indexOf(currentStage)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PipelineStage.entries.forEachIndexed { idx, _ ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (idx <= reached) c.accent else c.borderStrong),
            )
        }
    }
}

/**
 * Mirrors VLP's mandatory human-only publication gate.
 * Signoff and Approve buttons stay permanently disabled inside the dashboard/app.
 */
@Composable
fun HumanGateCard(modifier: Modifier = Modifier) {
    val c = VlpColors.current
    VlpCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = c.accent.copy(alpha = 0.45f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = c.warning,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.human_gate_title),
                style = MaterialTheme.typography.titleMedium,
                color = c.text,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.human_gate_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = c.textMuted,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier
                    .weight(1f)
                    .testTag("human_gate_signoff_btn"),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = c.bgHover,
                    disabledContentColor = c.textSubtle,
                ),
            ) {
                Text(stringResource(R.string.btn_signoff))
            }
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier
                    .weight(1f)
                    .testTag("human_gate_approve_btn"),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = c.bgHover,
                    disabledContentColor = c.textSubtle,
                ),
            ) {
                Text(stringResource(R.string.btn_approve), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun MonospaceBadge(text: String, modifier: Modifier = Modifier) {
    val c = VlpColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(c.bgHover)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 11.sp,
            color = c.textMuted,
            maxLines = 1,
        )
    }
}

@Composable
fun StatusBannerBar(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = VlpColors.current
    val bg = if (isError) c.dangerBg else c.warningBg
    val fg = if (isError) c.danger else c.warning
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = fg,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                onClick = onDismiss,
                color = Color.Transparent,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .testTag("dismiss_banner_btn"),
            ) {
                Text(
                    text = "OK",
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
        }
    }
}

fun stageTone(stage: PipelineStage): PillTone = when (stage) {
    PipelineStage.APPROVED, PipelineStage.UPLOADED -> PillTone.SUCCESS
    PipelineStage.QA_PASSED -> PillTone.SUCCESS
    PipelineStage.RENDERED, PipelineStage.REVIEWED -> PillTone.INFO
    PipelineStage.SCRIPTED -> PillTone.WARNING
    PipelineStage.PLANNED -> PillTone.MUTED
}
