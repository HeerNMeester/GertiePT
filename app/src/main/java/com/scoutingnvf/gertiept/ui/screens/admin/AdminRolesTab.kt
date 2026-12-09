package com.scoutingnvf.gertiept.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.model.RolePermission
import com.scoutingnvf.gertiept.model.getTeamColorHex

@Composable
fun RolePermissionsAdminTab(
    rolePermissions: List<RolePermission>,
    onUpdatePermission: (RolePermission) -> Unit,
    onResetToDefaults: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rollen, Rechten & Privacy",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Stel per medewerkersrol in welke schermen en gegevens toegankelijk zijn.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val sortedPermissions = rolePermissions.sortedWith(compareBy({ -listOf(it.canViewAdmin, it.canViewJury, it.canViewMedicalNotes, it.canViewScoutDetailsAndAllergies, it.canViewPatrols, it.canViewProgram).count { bool -> bool } }, { it.roleName }))
            items(sortedPermissions, key = { it.roleName }) { perm ->
                RolePermissionCard(
                    permission = perm,
                    onUpdate = onUpdatePermission
                )
            }
        }
    }
}

@Composable
fun RolePermissionCard(
    permission: RolePermission,
    onUpdate: (RolePermission) -> Unit,
    modifier: Modifier = Modifier
) {
    val roleColor = Color(getTeamColorHex(permission.roleName))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(roleColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = permission.roleName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (permission.description.isNotBlank()) {
                Text(
                    text = permission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            PermissionToggleRow(
                label = "📅 Programma inzien",
                checked = permission.canViewProgram,
                onCheckedChange = { onUpdate(permission.copy(canViewProgram = it)) }
            )

            PermissionToggleRow(
                label = "👥 PaRoBa's inzien",
                checked = permission.canViewPatrols,
                onCheckedChange = { onUpdate(permission.copy(canViewPatrols = it)) }
            )

            PermissionToggleRow(
                label = "🏥 Scout-details & Allergieën inzien",
                checked = permission.canViewScoutDetailsAndAllergies,
                onCheckedChange = { onUpdate(permission.copy(canViewScoutDetailsAndAllergies = it)) }
            )

            PermissionToggleRow(
                label = "💊 Medische informatie inzien (Medicatie, astma, etc.)",
                checked = permission.canViewMedicalNotes,
                onCheckedChange = { onUpdate(permission.copy(canViewMedicalNotes = it)) }
            )

            PermissionToggleRow(
                label = "⚖️ Jury-onderdelen (Scoren, Klassement, Aspecten)",
                checked = permission.canViewJury,
                onCheckedChange = { onUpdate(permission.copy(canViewJury = it)) }
            )

            PermissionToggleRow(
                label = "🛡️ Beheerderstoegang",
                checked = permission.canViewAdmin,
                onCheckedChange = { onUpdate(permission.copy(canViewAdmin = it)) }
            )
        }
    }
}

@Composable
fun PermissionToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
