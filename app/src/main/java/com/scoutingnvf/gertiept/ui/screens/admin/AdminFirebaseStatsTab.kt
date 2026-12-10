package com.scoutingnvf.gertiept.ui.screens.admin

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.scoutingnvf.gertiept.data.FirebaseTenantConfig
import com.scoutingnvf.gertiept.model.DeviceStats

fun generateQrCodeBitmap(content: String, width: Int = 500, height: Int = 500): Bitmap? {
    return try {
        val bitMatrix = QRCodeWriter().encode(
            content,
            BarcodeFormat.QR_CODE,
            width,
            height
        )
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bmp.setPixel(x, y, if (bitMatrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE)
            }
        }
        bmp
    } catch (_: Exception) {
        null
    }
}

fun shareOrCopyQrCodeImage(context: android.content.Context, bitmap: Bitmap, title: String, copyOnly: Boolean) {
    try {
        val cachePath = java.io.File(context.cacheDir, "images")
        cachePath.mkdirs()
        val file = java.io.File(cachePath, "qr_code.png")
        java.io.FileOutputStream(file).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }

        val contentUri: Uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        if (copyOnly) {
            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newUri(context.contentResolver, title, contentUri)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "QR-afbeelding gekopieerd naar klembord!", Toast.LENGTH_SHORT).show()
        } else {
            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(android.content.Intent.EXTRA_STREAM, contentUri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                clipData = android.content.ClipData.newRawUri(title, contentUri)
            }
            context.startActivity(android.content.Intent.createChooser(shareIntent, "Deel QR-code afbeelding"))
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Fout bij verwerken QR-afbeelding: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}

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
    var showQrDialog by remember { mutableStateOf(false) }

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
                text = "Deel deze koppeling of toon de QR-code zodat staf of juryleden direct in deze omgeving ('${activeTenantConfig.name.takeIf { it.isNotBlank() } ?: activeTenantConfig.projectId}') inloggen:",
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
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = { showQrDialog = true },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Toon QR-code")
                }
            }
        }
    }

    if (showQrDialog) {
        val qrBitmap = remember(connectUrl) { generateQrCodeBitmap(connectUrl) }
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("QR-code Omgeving Koppelen") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Laat deze QR-code scannen met de GERTIE-PT app op de telefoon van het jurylid:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (qrBitmap != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            shadowElevation = 4.dp,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "QR-code Koppel-link",
                                modifier = Modifier
                                    .size(240.dp)
                                    .padding(12.dp)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    shareOrCopyQrCodeImage(ctx, qrBitmap, activeTenantConfig.name.ifBlank { "GERTIE-PT" }, copyOnly = true)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Kopieer QR", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    shareOrCopyQrCodeImage(ctx, qrBitmap, activeTenantConfig.name.ifBlank { "GERTIE-PT" }, copyOnly = false)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Deel QR", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    } else {
                        Text("QR-code kon niet gegenereerd worden.", color = MaterialTheme.colorScheme.error)
                    }
                    Text(
                        text = activeTenantConfig.name.takeIf { it.isNotBlank() } ?: activeTenantConfig.projectId,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) {
                    Text("Sluiten")
                }
            }
        )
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
