package com.scoutingnvf.gertiept.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.JuryMember
import com.scoutingnvf.gertiept.model.getTeamColorHex

@Composable
fun UsersAdminTab(
    currentUserId: String,
    masterAdminUids: Set<String>,
    users: List<JuryMember>,
    onApproveUser: (JuryMember, Boolean) -> Unit,
    onRefreshUsers: () -> Unit,
    onEditUser: (JuryMember) -> Unit,
    onSendReset: (JuryMember) -> Unit,
    onDeleteUser: (JuryMember) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pendingUsers = remember(users) { users.filter { !it.approved }.sortedBy { it.name } }
    val approvedUsers = remember(users) {
        users.filter { it.approved }.sortedWith(
            compareBy(
                { -listOf(it.isAdmin, it.role.contains("Organisatie", ignoreCase = true), it.role.contains("Jury", ignoreCase = true)).count { bool -> bool } },
                { it.name }
            )
        )
    }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gebruikers- & Medewerkersbeheer",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${approvedUsers.size} goedgekeurd (${approvedUsers.count { it.isJury }} juryleden, ${approvedUsers.count { it.isAdmin }} beheerders)" +
                            if (pendingUsers.isNotEmpty()) " • ${pendingUsers.size} in afwachting" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    onRefreshUsers()
                    Toast.makeText(context, "Gebruikerslijst vernieuwd", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Gebruikers vernieuwen",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (pendingUsers.isNotEmpty()) {
                item(key = "pending_header") {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Wachten op goedkeuring (${pendingUsers.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                items(pendingUsers, key = { "pending_${it.id}" }) { user ->
                    UserCard(
                        user = user,
                        masterAdminUids = masterAdminUids,
                        isCurrentUser = user.id == currentUserId,
                        onApprove = {
                            onApproveUser(user, true)
                            Toast.makeText(context, "${user.name} goedgekeurd!", Toast.LENGTH_SHORT).show()
                        },
                        onEdit = { onEditUser(user) },
                        onSendReset = { onSendReset(user) },
                        onDelete = { onDeleteUser(user) }
                    )
                }

                item(key = "approved_header") {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }

            items(approvedUsers, key = { it.id }) { user ->
                UserCard(
                    user = user,
                    masterAdminUids = masterAdminUids,
                    isCurrentUser = user.id == currentUserId,
                    onApprove = {
                        onApproveUser(user, true)
                        Toast.makeText(context, "${user.name} goedgekeurd!", Toast.LENGTH_SHORT).show()
                    },
                    onEdit = { onEditUser(user) },
                    onSendReset = { onSendReset(user) },
                    onDelete = { onDeleteUser(user) }
                )
            }
        }
    }
}

@Composable
fun UserCard(
    user: JuryMember,
    masterAdminUids: Set<String>,
    isCurrentUser: Boolean,
    onApprove: () -> Unit,
    onEdit: () -> Unit,
    onSendReset: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val teamColor = Color(getTeamColorHex(user.role))
    val isMasterAdmin = user.id in masterAdminUids

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!user.approved) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(user.avatarColorHex)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.name.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isCurrentUser) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(Jij)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (user.email.isNotBlank()) {
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(user.role) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = teamColor.copy(alpha = 0.2f),
                                labelColor = teamColor
                            ),
                            modifier = Modifier.height(24.dp)
                        )

                        if (user.isAdmin) {
                            SuggestionChip(
                                onClick = {},
                                label = { Text(if (isMasterAdmin) "Hoofd-admin" else "Admin") },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                                    labelColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                modifier = Modifier.height(24.dp)
                            )
                        }

                        if (!user.approved) {
                            SuggestionChip(
                                onClick = {},
                                label = { Text("Wacht op akkoord") },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                ),
                                modifier = Modifier.height(24.dp)
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Gebruiker bewerken",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                        )
                    }

                    if (user.email.isNotBlank()) {
                        IconButton(onClick = onSendReset) {
                            Icon(
                                imageVector = Icons.Default.LockReset,
                                contentDescription = "Wachtwoord-resetmail sturen",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (!isCurrentUser && !isMasterAdmin) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Gebruiker verwijderen",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            if (!user.approved) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Goedkeuren")
                    }
                    if (!isCurrentUser && !isMasterAdmin) {
                        OutlinedButton(
                            onClick = onDelete,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Weigeren")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUserDialog(
    onDismiss: () -> Unit,
    onAddUser: (name: String, email: String, role: String, isAdmin: Boolean, isJury: Boolean, onResult: (Result<Unit>) -> Unit) -> Unit,
    onSuccess: (name: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(SampleData.standardTeamRoles[4]) }
    var isAdmin by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Gebruiker toevoegen") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Naam *") },
                    placeholder = { Text("bijv. Robin") },
                    leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    label = { Text("E-mailadres *") },
                    placeholder = { Text("naam@voorbeeld.nl") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { if (!isSubmitting) dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Functie / Rol *") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        SampleData.standardTeamRoles.forEach { option ->
                            val optionColor = Color(getTeamColorHex(option))
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(optionColor)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(option)
                                    }
                                },
                                onClick = {
                                    role = option
                                    if (!option.contains("Organisatie", ignoreCase = true)) {
                                        isAdmin = false
                                    }
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                val canBeAdmin = role.contains("Organisatie", ignoreCase = true)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isAdmin && canBeAdmin,
                        onCheckedChange = { if (canBeAdmin && !isSubmitting) isAdmin = it },
                        enabled = canBeAdmin && !isSubmitting
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("Beheerder (toegang tot Beheer)")
                        if (!canBeAdmin) {
                            Text(
                                text = "Alleen leden van het OrganisatieTeam kunnen Beheerder zijn.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                Text(
                    text = "Er wordt een Firebase-account aangemaakt en een e-mail verstuurd zodat deze medewerker zelf een wachtwoord kan instellen.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val canBeAdmin = role.contains("Organisatie", ignoreCase = true)
                    val finalIsAdmin = isAdmin && canBeAdmin
                    val computedIsJury = role.contains("Jury", ignoreCase = true) || canBeAdmin || finalIsAdmin
                    isSubmitting = true
                    errorMessage = null
                    val cleanName = name.trim()
                    onAddUser(cleanName, email.trim(), role.trim(), finalIsAdmin, computedIsJury) { res ->
                        isSubmitting = false
                        res.onSuccess {
                            onSuccess(cleanName)
                        }.onFailure { ex ->
                            errorMessage = ex.message ?: "Aanmaken mislukt."
                        }
                    }
                },
                enabled = name.isNotBlank() && email.isNotBlank() && !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Toevoegen")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Annuleren")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditUserDialog(
    user: JuryMember,
    masterAdminUids: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (JuryMember) -> Unit
) {
    val isMasterAdmin = user.id in masterAdminUids
    var name by remember { mutableStateOf(user.name) }
    var role by remember { mutableStateOf(user.role) }
    var isAdmin by remember { mutableStateOf(user.isAdmin || isMasterAdmin) }
    var approved by remember { mutableStateOf(user.approved || isMasterAdmin) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gebruiker bewerken") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Naam *") },
                    leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (user.email.isNotBlank()) {
                    OutlinedTextField(
                        value = user.email,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("E-mailadres") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { if (!isMasterAdmin) dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        enabled = !isMasterAdmin,
                        label = { Text("Functie / Rol *") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        SampleData.standardTeamRoles.forEach { option ->
                            val optionColor = Color(getTeamColorHex(option))
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(optionColor)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(option)
                                    }
                                },
                                onClick = {
                                    role = option
                                    if (!option.contains("Organisatie", ignoreCase = true)) {
                                        isAdmin = false
                                    }
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                val canBeAdmin = role.contains("Organisatie", ignoreCase = true)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isAdmin && canBeAdmin,
                        onCheckedChange = { if (canBeAdmin && !isMasterAdmin) isAdmin = it },
                        enabled = canBeAdmin && !isMasterAdmin
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("Beheerder (toegang tot Beheer)")
                        if (isMasterAdmin) {
                            Text(
                                text = "Hoofd-admin status is beschermd.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        } else if (!canBeAdmin) {
                            Text(
                                text = "Alleen leden van het OrganisatieTeam kunnen Beheerder zijn.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = approved,
                        onCheckedChange = { if (!isMasterAdmin) approved = it },
                        enabled = !isMasterAdmin
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Account goedgekeurd voor app-toegang")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val canBeAdmin = role.contains("Organisatie", ignoreCase = true)
                        val finalIsAdmin = isMasterAdmin || (isAdmin && canBeAdmin)
                        val computedIsJury = role.contains("Jury", ignoreCase = true) || canBeAdmin || finalIsAdmin
                        val updated = user.copy(
                            name = name.trim(),
                            role = if (isMasterAdmin) "OrganisatieTeam" else role.trim(),
                            isAdmin = finalIsAdmin,
                            isJury = computedIsJury,
                            approved = if (isMasterAdmin) true else approved,
                            avatarColorHex = getTeamColorHex(if (isMasterAdmin) "OrganisatieTeam" else role.trim())
                        )
                        onConfirm(updated)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Opslaan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuleren")
            }
        }
    )
}
