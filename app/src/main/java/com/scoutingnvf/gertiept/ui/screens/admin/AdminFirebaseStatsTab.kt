package com.scoutingnvf.gertiept.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scoutingnvf.gertiept.data.FirebaseTenantConfig
import com.scoutingnvf.gertiept.model.DeviceStats

@Composable
fun FirebaseAdminTab(
    activeTenantConfig: FirebaseTenantConfig,
    readsCount: Long,
    writesCount: Long,
    allDeviceStats: List<DeviceStats> = emptyList(),
    onRefreshCounters: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "firebase_share_env_card") {
            FirebaseShareEnvironmentCard(activeTenantConfig = activeTenantConfig)
        }

        item(key = "firebase_request_counter_card") {
            FirebaseRequestCounterCard(
                readsCount = readsCount,
                writesCount = writesCount,
                allDeviceStats = allDeviceStats,
                onRefreshCounters = onRefreshCounters
            )
        }
    }
}

@Composable
fun FirebaseShareEnvironmentCard(
    activeTenantConfig: FirebaseTenantConfig,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current

    val jsonConfig = org.json.JSONObject().apply {
        put("name", activeTenantConfig.name)
        put("apiKey", activeTenantConfig.apiKey)
        put("projectId", activeTenantConfig.projectId)
        put("appId", activeTenantConfig.appId)
        put("authDomain", activeTenantConfig.authDomain)
        put("storageBucket", activeTenantConfig.storageBucket)
    }.toString()

    val rawBase64 = android.util.Base64.encodeToString(
        jsonConfig.toByteArray(Charsets.UTF_8),
        android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
    )
    val encodedConnectParam = java.net.URLEncoder.encode(rawBase64, "UTF-8")
    val connectUrl = "https://gertie-rswnvf.web.app/?connect=$encodedConnectParam"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Firebase Omgeving Delen",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Deel deze koppeling met jouw staf of juryleden zodat ze in deze omgeving ('${activeTenantConfig.name.takeIf { it.isNotBlank() } ?: activeTenantConfig.projectId}') inloggen:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = connectUrl,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val clipboard = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Koppel-link", connectUrl))
                        Toast.makeText(ctx, "Koppel-link gekopieerd!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Kopiëren")
                }
            }
        }
    }
}

@Composable
fun FirebaseRequestCounterCard(
    readsCount: Long,
    writesCount: Long,
    allDeviceStats: List<DeviceStats> = emptyList(),
    onRefreshCounters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxDailyReads = 50000L
    val maxDailyWrites = 20000L

    val todayDeviceStats = remember(allDeviceStats) {
        val nowCal = java.util.Calendar.getInstance()
        allDeviceStats.filter { stats ->
            if (stats.lastUpdatedTimestamp <= 0) return@filter false
            val statsCal = java.util.Calendar.getInstance().apply { timeInMillis = stats.lastUpdatedTimestamp }
            statsCal.get(java.util.Calendar.YEAR) == nowCal.get(java.util.Calendar.YEAR) &&
            statsCal.get(java.util.Calendar.DAY_OF_YEAR) == nowCal.get(java.util.Calendar.DAY_OF_YEAR)
        }
    }

    val projectTotalReads = todayDeviceStats.sumOf { it.readsCount }.coerceAtLeast(readsCount)
    val projectTotalWrites = todayDeviceStats.sumOf { it.writesCount }.coerceAtLeast(writesCount)
    val activeDevicesCount = todayDeviceStats.size.coerceAtLeast(1)

    val readsProgress = (projectTotalReads.toFloat() / maxDailyReads.toFloat()).coerceIn(0f, 1f)
    val writesProgress = (projectTotalWrites.toFloat() / maxDailyWrites.toFloat()).coerceIn(0f, 1f)

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔥 Firebase Request Teller ($activeDevicesCount toestellen)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedButton(
                    onClick = onRefreshCounters,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verversen", style = MaterialTheme.typography.labelSmall)
                }
            }

            Text(
                text = "Livetelling van alle leesoopdrachten (Reads) en schrijfopdrachten (Writes) van álle actieve telefoons/webgebruikers samen, vergeleken met de gratis Firebase daglimiet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 1. Reads Meter (Project Totaal)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("📖 Totaal Reads (Alle toestellen):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("$projectTotalReads / 50.000", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                LinearProgressIndicator(
                    progress = { readsProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Text(
                    text = "Dit toestel: $readsCount Reads",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // 2. Writes Meter (Project Totaal)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("✏️ Totaal Writes (Alle toestellen):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("$projectTotalWrites / 20.000", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
                LinearProgressIndicator(
                    progress = { writesProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Text(
                    text = "Dit toestel: $writesCount Writes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}
