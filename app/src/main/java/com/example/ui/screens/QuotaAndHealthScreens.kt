package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HealthCheckItem
import com.example.data.PipelineStage
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.MonospaceBadge
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.components.VlpCard
import com.example.ui.components.stageTone
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors

@Composable
fun QuotaScreen(
    state: VlpUiState,
    viewModel: VlpViewModel,
) {
    val c = VlpColors.current
    val u = viewModel.quotaUsage
    val queueRows = state.episodes.filter {
        it.state in setOf(PipelineStage.QA_PASSED.key, PipelineStage.APPROVED.key, PipelineStage.UPLOADED.key)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Local Upload Usage", style = MaterialTheme.typography.titleLarge, color = c.text)
            Text("${u.dayLabel} · Uploads outside this project are excluded.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        }
        item {
            VlpCard {
                QuotaBarRow("API Units", u.unitsUsed, u.unitsLimit)
                Spacer(Modifier.height(12.dp))
                QuotaBarRow("Video Inserts", u.insertsUsed, u.insertsLimit)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Defaults · privacy: ${u.defaultPrivacy} · Made for kids: ${if (u.madeForKids) "Yes" else "No"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        }
        item {
            Text("Upload Queue & History", style = MaterialTheme.typography.titleMedium, color = c.text)
            Text(
                text = "QA passed episodes still require human terminal approval. No uploads are scheduled here.",
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted,
            )
        }
        items(queueRows, key = { it.compositeKey }) { ep ->
            val st = PipelineStage.fromKey(ep.state)
            VlpCard(padding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ep.topic, style = MaterialTheme.typography.titleSmall, color = c.text)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            MonospaceBadge(ep.compositeKey)
                            Text("privacy: ${ep.youtubePrivacy}", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(st.label, stageTone(st))
                }
            }
        }
    }
}

@Composable
private fun QuotaBarRow(label: String, used: Int, limit: Int) {
    val c = VlpColors.current
    val remaining = (limit - used).coerceAtLeast(0)
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = c.text)
            Text(
                "$used / $limit ($remaining left)",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = c.textMuted,
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (used.toFloat() / limit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
            color = c.accent,
            trackColor = c.borderStrong,
            modifier = Modifier.fillMaxWidth().height(8.dp),
        )
    }
}

@Composable
fun HealthScreen(
    checks: List<HealthCheckItem>,
    onRefresh: () -> Unit,
) {
    val c = VlpColors.current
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
                Text("System Health & Doctor", style = MaterialTheme.typography.titleLarge, color = c.text)
                Button(onClick = onRefresh) { Text("Re-check") }
            }
        }
        item {
            VlpCard {
                checks.forEachIndexed { idx, check ->
                    if (idx > 0) HorizontalDivider(color = c.border, modifier = Modifier.padding(vertical = 8.dp))
                    val tone = when (check.status) {
                        "Found", "Installed", "Readable", "Active", "Valid", "Available" -> PillTone.SUCCESS
                        "Missing", "Unavailable", "Stale", "Low", "Check config" -> PillTone.WARNING
                        else -> PillTone.INFO
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(check.name, style = MaterialTheme.typography.titleSmall, color = c.text, fontWeight = FontWeight.SemiBold)
                            Text(check.note, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusPill(check.status, tone)
                    }
                }
            }
        }
    }
}
