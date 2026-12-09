package com.scoutingnvf.gertiept.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.R
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.JuryMember
import com.scoutingnvf.gertiept.model.getTeamColorHex
import com.scoutingnvf.gertiept.ui.AuthUiState
import com.scoutingnvf.gertiept.ui.theme.GertieTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuryLoginScreen(
    authUiState: AuthUiState,
    activeTenantConfig: com.scoutingnvf.gertiept.data.FirebaseTenantConfig = com.scoutingnvf.gertiept.data.FirebaseTenantConfig.default(),
    canClaimAsMasterAdmin: Boolean = false,
    onClaimMasterAdmin: (onResult: (Result<Unit>) -> Unit) -> Unit = {},
    onSwitchTenant: (com.scoutingnvf.gertiept.data.FirebaseTenantConfig?) -> Unit = {},
    onLogin: (email: String, password: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onRegister: (name: String, email: String, password: String, requestedRole: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onSendPasswordReset: (email: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onResendVerification: (onResult: (Result<Unit>) -> Unit) -> Unit,
    onRefreshStatus: (onResult: (Result<Unit>) -> Unit) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var requestedRole by remember { mutableStateOf(SampleData.standardTeamRoles[4]) } // JuryTeam
    var roleDropdownExpanded by remember { mutableStateOf(false) }

    var passwordVisible by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var showSwitchTenantDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.gertiept_logo),
                contentDescription = "GERTIE Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(28.dp))
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "GERTIE-PT",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (authUiState) {
                is AuthUiState.Loading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sessie controleren...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is AuthUiState.NeedsEmailVerification -> {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MarkEmailRead,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Bevestig je e-mailadres",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "We hebben een verificatielink gestuurd naar ${authUiState.email}. Klik op de link in je inbox (controleer ook je spammap) en druk daarna op 'Status verversen'.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            if (infoMessage != null) {
                                Text(
                                    text = infoMessage!!,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (errorMessage != null) {
                                Text(
                                    text = errorMessage!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Button(
                                onClick = {
                                    isSubmitting = true
                                    errorMessage = null
                                    infoMessage = null
                                    onRefreshStatus { res ->
                                        isSubmitting = false
                                        res.onSuccess {
                                            infoMessage = "Status bijgewerkt. Als je e-mail nog niet geverifieerd is, probeer het over enkele seconden nogmaals."
                                        }.onFailure { errorMessage = it.message }
                                    }
                                },
                                enabled = !isSubmitting,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ik heb geverifieerd (Status verversen)")
                            }

                            OutlinedButton(
                                onClick = {
                                    isSubmitting = true
                                    errorMessage = null
                                    infoMessage = null
                                    onResendVerification { res ->
                                        isSubmitting = false
                                        res.onSuccess {
                                            infoMessage = "Verificatiemail opnieuw verzonden naar ${authUiState.email}."
                                        }.onFailure { errorMessage = it.message }
                                    }
                                },
                                enabled = !isSubmitting,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Verificatiemail opnieuw sturen")
                            }

                            TextButton(onClick = onLogout) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Uitloggen")
                            }
                        }
                    }
                }

                is AuthUiState.PendingApproval -> {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Wacht op goedkeuring",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Je account (${authUiState.user.name} — ${authUiState.user.email}) is aangemaakt, maar moet eerst door het OrganisatieTeam worden goedgekeurd voordat je de kampgegevens kunt bekijken.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = {
                                    isSubmitting = true
                                    onRefreshStatus { isSubmitting = false }
                                },
                                enabled = !isSubmitting,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Status verversen")
                            }

                            if (errorMessage != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = errorMessage!!,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (canClaimAsMasterAdmin) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "Nieuwe, lege omgeving gedetecteerd",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Omdat jij de eerste bent met een geverifieerd e-mailadres, kun je jezelf activeren als Hoofd-admin van dit project.",
                                            style = MaterialTheme.typography.labelSmall,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = {
                                                errorMessage = null
                                                isSubmitting = true
                                                onClaimMasterAdmin { res ->
                                                    isSubmitting = false
                                                    res.onFailure { errorMessage = it.message }
                                                }
                                            },
                                            enabled = !isSubmitting,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Activeer mij als Hoofd-admin")
                                        }
                                    }
                                }
                            }

                            TextButton(onClick = onLogout) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Uitloggen")
                            }
                        }
                    }
                }

                is AuthUiState.SignedOut, is AuthUiState.Authenticated -> {
                    Text(
                        text = if (isRegisterMode)
                            "Maak een vrijwilligersaccount aan. Het OrganisatieTeam keurt je account daarna goed."
                        else
                            "Log in met je e-mailadres en wachtwoord.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = !isRegisterMode,
                            onClick = {
                                isRegisterMode = false
                                errorMessage = null
                                infoMessage = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text("Inloggen")
                        }
                        SegmentedButton(
                            selected = isRegisterMode,
                            onClick = {
                                isRegisterMode = true
                                errorMessage = null
                                infoMessage = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text("Registreren")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (isRegisterMode) {
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = {
                                        nameInput = it
                                        errorMessage = null
                                    },
                                    label = { Text("Naam Medewerker *") },
                                    placeholder = { Text("bijv. Akela of Jan") },
                                    leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                ExposedDropdownMenuBox(
                                    expanded = roleDropdownExpanded,
                                    onExpandedChange = { roleDropdownExpanded = !roleDropdownExpanded }
                                ) {
                                    OutlinedTextField(
                                        value = requestedRole,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Gewenst Team / Functie *") },
                                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleDropdownExpanded) },
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = roleDropdownExpanded,
                                        onDismissRequest = { roleDropdownExpanded = false }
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
                                                    requestedRole = option
                                                    roleDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = {
                                    emailInput = it
                                    errorMessage = null
                                },
                                label = { Text("E-mailadres *") },
                                placeholder = { Text("naam@scoutingnvf.nl") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = {
                                    passwordInput = it
                                    errorMessage = null
                                },
                                label = { Text("Wachtwoord *") },
                                placeholder = { Text(if (isRegisterMode) "Minimaal 6 tekens" else "Voer wachtwoord in") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = if (passwordVisible) "Verberg wachtwoord" else "Toon wachtwoord"
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (isRegisterMode) {
                                OutlinedTextField(
                                    value = confirmPasswordInput,
                                    onValueChange = {
                                        confirmPasswordInput = it
                                        errorMessage = null
                                    },
                                    label = { Text("Bevestig wachtwoord *") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            errorMessage = null
                                            infoMessage = null
                                            isSubmitting = true
                                            onSendPasswordReset(emailInput) { res ->
                                                isSubmitting = false
                                                res.onSuccess {
                                                    infoMessage = "Als dit e-mailadres bekend is, is een wachtwoord-resetmail verzonden."
                                                }.onFailure { errorMessage = it.message }
                                            }
                                        },
                                        enabled = !isSubmitting
                                    ) {
                                        Text("Wachtwoord vergeten?")
                                    }
                                }
                            }

                            if (infoMessage != null) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = infoMessage!!,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (errorMessage != null) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = errorMessage!!,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            errorMessage = null
                            infoMessage = null
                            if (isRegisterMode) {
                                if (passwordInput != confirmPasswordInput) {
                                    errorMessage = "Wachtwoorden komen niet overeen."
                                    return@Button
                                }
                                isSubmitting = true
                                onRegister(nameInput, emailInput, passwordInput, requestedRole) { res ->
                                    isSubmitting = false
                                    res.onFailure { errorMessage = it.message }
                                }
                            } else {
                                isSubmitting = true
                                onLogin(emailInput, passwordInput) { res ->
                                    isSubmitting = false
                                    res.onFailure { errorMessage = it.message }
                                }
                            }
                        },
                        enabled = !isSubmitting &&
                            emailInput.isNotBlank() &&
                            passwordInput.isNotBlank() &&
                            (!isRegisterMode || (nameInput.isNotBlank() && confirmPasswordInput.isNotBlank())),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Icon(
                                imageVector = if (isRegisterMode) Icons.Default.PersonAdd else Icons.AutoMirrored.Filled.Login,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (isRegisterMode) "Account aanmaken" else "Inloggen",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

                // Bottom Tenant Indicator Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Omgeving: ${activeTenantConfig.name.takeIf { it.isNotBlank() } ?: activeTenantConfig.projectId}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { showSwitchTenantDialog = true },
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) {
                            Text("Ander Firebase koppelen", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

    if (showSwitchTenantDialog) {
        val context = androidx.compose.ui.platform.LocalContext.current
        var inputConfig by remember { mutableStateOf("") }
        var parseError by remember { mutableStateOf<String?>(null) }

        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showSwitchTenantDialog = false },
            title = { Text("Firebase Omgeving Koppelen") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Plak hier de Koppel-link (?connect=...) of de JSON configuratie uit jouw Firebase Console, of scan de QR-code:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(
                        onClick = {
                            try {
                                val options = com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions.Builder()
                                    .setBarcodeFormats(com.google.mlkit.vision.barcode.common.Barcode.FORMAT_QR_CODE)
                                    .enableAutoZoom()
                                    .build()
                                val scanner = com.google.mlkit.vision.codescanner.GmsBarcodeScanning.getClient(context, options)
                                scanner.startScan()
                                    .addOnSuccessListener { barcode ->
                                        val rawValue = barcode.rawValue
                                        if (!rawValue.isNullOrBlank()) {
                                            inputConfig = rawValue
                                            val parsed = com.scoutingnvf.gertiept.data.FirebaseTenantManager.parseConfigString(rawValue)
                                            if (parsed != null) {
                                                onSwitchTenant(parsed)
                                                showSwitchTenantDialog = false
                                            } else {
                                                parseError = "Gescande QR-code bevat geen geldige Firebase koppeling."
                                            }
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        parseError = "QR Scannen mislukt: ${e.localizedMessage}"
                                    }
                            } catch (e: Exception) {
                                parseError = "QR Scanner niet beschikbaar: ${e.localizedMessage}"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan QR-code")
                    }

                    OutlinedTextField(
                        value = inputConfig,
                        onValueChange = { inputConfig = it; parseError = null },
                        placeholder = { Text("Plak Koppel-link of JSON...") },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        maxLines = 6
                    )
                    if (parseError != null) {
                        Text(
                            text = parseError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputConfig.isBlank()) {
                            onSwitchTenant(null) // Reset naar standaard NVF
                            showSwitchTenantDialog = false
                        } else {
                            val parsed = com.scoutingnvf.gertiept.data.FirebaseTenantManager.parseConfigString(inputConfig)
                            if (parsed != null) {
                                onSwitchTenant(parsed)
                                showSwitchTenantDialog = false
                            } else {
                                parseError = "Ongeldige configuratie. Zorg dat apiKey en projectId aanwezig zijn."
                            }
                        }
                    }
                ) {
                    Text("Opslaan & Koppelen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwitchTenantDialog = false }) {
                    Text("Annuleren")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun JuryLoginScreenPreview() {
    GertieTheme {
        JuryLoginScreen(
            authUiState = AuthUiState.SignedOut,
            onLogin = { _, _, _ -> },
            onRegister = { _, _, _, _, _ -> },
            onSendPasswordReset = { _, _ -> },
            onResendVerification = {},
            onRefreshStatus = {},
            onLogout = {}
        )
    }
}
