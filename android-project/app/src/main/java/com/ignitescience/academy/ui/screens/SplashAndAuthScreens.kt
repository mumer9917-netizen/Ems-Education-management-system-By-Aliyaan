package com.ignitescience.academy.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.R
import com.ignitescience.academy.data.security.BiometricAuthHelper
import com.ignitescience.academy.data.security.BiometricCapability
import com.ignitescience.academy.data.security.findFragmentActivity
import com.ignitescience.academy.ui.components.LiquidBackground
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassOutlinedButton
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.components.rememberSafeResourceBitmap
import com.ignitescience.academy.ui.navigation.AcademyLogoAvatar
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalStrings

private val PRESET_QUESTIONS = listOf(
    "What is the name of the city where your institution was founded?",
    "What was the name of your first school or teacher?",
    "What is your favorite childhood book or subject?",
    "What is the middle name of your oldest sibling?",
    "What was the model of your first mobile phone?"
)

@Composable
fun SplashScreen(
    academyName: String = "EMS Education System",
    logoPath: String? = null
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(if (visible) 1f else 0.88f, tween(700), label = "logo_scale")
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(700), label = "logo_alpha")
    val strings = LocalStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0A1228), Color(0xFF1D4ED8), Color(0xFF4F46E5))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
                .padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(134.dp)
                    .shadow(20.dp, RoundedCornerShape(32.dp), ambientColor = Color(0xFF60A5FA))
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .border(1.8.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(32.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                AcademyLogoAvatar(logoPath = logoPath, contentDescription = academyName, sizeDp = 114)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.fullAppName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.94f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .border(1.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "${academyName.ifBlank { strings.appName }} • v7.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun FirstRunSetupScreen(
    snackbarHostState: SnackbarHostState,
    pendingInitialRecoveryKey: String? = null,
    onCreatePin: (String, String, String, String) -> Unit,
    onAcknowledgeRecoveryKey: () -> Unit = {}
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var question by remember { mutableStateOf(PRESET_QUESTIONS.first()) }
    var answer by remember { mutableStateOf("") }
    var questionMenuExpanded by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val strings = LocalStrings.current
    val logoBitmap = rememberSafeResourceBitmap(R.drawable.ems_logo, maxSizePx = 220)
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    LiquidBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(padding)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassCard(
                    modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    if (!pendingInitialRecoveryKey.isNullOrBlank()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                "Save Your Backup Recovery Key",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "Write down or copy this one-time key safely. EMS works offline and only stores a cryptographic hash, so this key is shown once.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = pendingInitialRecoveryKey,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                            LiquidGlassOutlinedButton(
                                text = if (copied) "Copied" else "Copy Recovery Key",
                                icon = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                minHeight = 46.dp,
                                onClick = {
                                    clipboard.setText(AnnotatedString(pendingInitialRecoveryKey))
                                    copied = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            LiquidGlassButton(
                                text = "I Have Saved My Key • Enter EMS",
                                onClick = onAcknowledgeRecoveryKey,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (logoBitmap != null) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            Brush.linearGradient(listOf(Color(0xFF1B73F5), Color(0xFF4D2ED9)))
                                        )
                                        .border(1.4.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                                        .padding(7.dp)
                                ) {
                                    Image(
                                        bitmap = logoBitmap.asImageBitmap(),
                                        contentDescription = strings.appName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Text(
                                strings.createAdminPin,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "Create a secure administrator PIN or password (min 4 characters) and set up offline recovery.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            OutlinedTextField(
                                value = pin,
                                onValueChange = { pin = it },
                                label = { Text("Administrator PIN / Password") },
                                leadingIcon = { Icon(Icons.Rounded.Security, null) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = confirmPin,
                                onValueChange = { confirmPin = it },
                                label = { Text("Confirm PIN / Password") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "Offline Password Recovery Setup",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Box(modifier = Modifier.fillMaxWidth()) {
                                LiquidGlassOutlinedButton(
                                    text = "Choose Preset Question",
                                    icon = Icons.Rounded.ArrowDropDown,
                                    minHeight = 46.dp,
                                    onClick = { questionMenuExpanded = true },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                DropdownMenu(
                                    expanded = questionMenuExpanded,
                                    onDismissRequest = { questionMenuExpanded = false },
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    PRESET_QUESTIONS.forEach { preset ->
                                        DropdownMenuItem(
                                            text = { Text(preset, color = MaterialTheme.colorScheme.onSurface) },
                                            onClick = {
                                                question = preset
                                                questionMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = question,
                                onValueChange = { question = it },
                                label = { Text("Security Question") },
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = answer,
                                onValueChange = { answer = it },
                                label = { Text("Recovery Answer (min 2 chars)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            LiquidGlassButton(
                                text = strings.save,
                                onClick = { onCreatePin(pin, confirmPin, question, answer) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LockScreen(
    academyName: String,
    logoPath: String? = null,
    biometricLockEnabled: Boolean = false,
    recoveryQuestion: String = "",
    hasRecoveryQuestion: Boolean = false,
    hasRecoveryKey: Boolean = false,
    recoveryVerifiedMethod: String? = null,
    recoveryDialogError: String? = null,
    snackbarHostState: SnackbarHostState,
    onLogin: (String) -> Unit,
    onBiometricSuccess: () -> Unit = {},
    onBiometricError: (String) -> Unit = {},
    onVerifyRecovery: (String, String) -> Unit = { _, _ -> },
    onVerifyBiometricRecovery: () -> Unit = {},
    onResetPassword: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    onCancelRecovery: () -> Unit = {}
) {
    var pin by remember { mutableStateOf("") }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var selectedMethod by remember(hasRecoveryQuestion) {
        mutableStateOf(if (hasRecoveryQuestion) "question" else "key")
    }
    var verificationSecret by remember { mutableStateOf("") }
    var newResetPin by remember { mutableStateOf("") }
    var confirmResetPin by remember { mutableStateOf("") }

    val strings = LocalStrings.current
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val capability = remember(context) { BiometricAuthHelper.checkCapability(context) }
    val canUseBiometric = biometricLockEnabled && capability == BiometricCapability.AVAILABLE && activity != null
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    var autoPromptLaunched by rememberSaveable { mutableStateOf(false) }

    fun triggerBiometricPrompt(forRecovery: Boolean = false) {
        val host = activity ?: return
        BiometricAuthHelper.authenticate(
            activity = host,
            title = if (forRecovery) strings.verifyIdentity else strings.unlockApp,
            subtitle = if (forRecovery) "Verify fingerprint to reset EMS password" else "Use fingerprint to unlock $academyName",
            negativeButtonText = "Cancel",
            onSuccess = if (forRecovery) onVerifyBiometricRecovery else onBiometricSuccess,
            onError = onBiometricError,
            onCancel = {}
        )
    }

    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric && !autoPromptLaunched) {
            autoPromptLaunched = true
            triggerBiometricPrompt(forRecovery = false)
        }
    }

    LaunchedEffect(recoveryVerifiedMethod) {
        if (recoveryVerifiedMethod == null && showRecoveryDialog) {
            verificationSecret = ""
            newResetPin = ""
            confirmResetPin = ""
        }
    }

    LiquidBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassCard(
                    modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AcademyLogoAvatar(logoPath = logoPath, contentDescription = academyName, sizeDp = 82)
                        Text(academyName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                        Text(
                            "EMS • Education Management System v7.0",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Administrator Access Required",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = pin,
                            onValueChange = { pin = it },
                            label = { Text("Enter Admin PIN / Password") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LiquidGlassButton(
                            text = strings.unlockApp,
                            onClick = { onLogin(pin) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (canUseBiometric) {
                            LiquidGlassOutlinedButton(
                                text = strings.unlockWithFingerprint,
                                icon = Icons.Rounded.Fingerprint,
                                minHeight = 48.dp,
                                onClick = { triggerBiometricPrompt(forRecovery = false) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        TextButton(
                            onClick = {
                                selectedMethod = if (hasRecoveryQuestion) "question" else "key"
                                verificationSecret = ""
                                newResetPin = ""
                                confirmResetPin = ""
                                onCancelRecovery()
                                showRecoveryDialog = true
                            }
                        ) {
                            Text(strings.forgotPassword, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        val hasAnyMethod = hasRecoveryQuestion || hasRecoveryKey || canUseBiometric
        val canVerify = recoveryVerifiedMethod == null && (hasRecoveryQuestion || hasRecoveryKey)
        LiquidGlassDialog(
            onDismissRequest = {
                onCancelRecovery()
                showRecoveryDialog = false
            },
            title = strings.accountRecovery,
            dismissText = strings.backToLogin,
            confirmText = when {
                recoveryVerifiedMethod != null -> strings.resetPassword
                canVerify -> strings.verifyIdentity
                else -> null
            },
            onConfirm = when {
                recoveryVerifiedMethod != null -> {
                    {
                        onResetPassword(newResetPin, confirmResetPin) {
                            pin = ""
                            showRecoveryDialog = false
                        }
                    }
                }
                canVerify -> {
                    { onVerifyRecovery(selectedMethod, verificationSecret) }
                }
                else -> null
            }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    "EMS operates offline. External email or SMS verification is unavailable because no messaging service is configured.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (recoveryVerifiedMethod == null) {
                    if (!hasAnyMethod) {
                        Text(
                            "No security question, backup recovery key, or fingerprint lock has been configured on this device. Please sign in with your current PIN and set up recovery in Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        if (hasRecoveryQuestion && hasRecoveryKey) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidGlassChip(
                                    selected = selectedMethod == "question",
                                    onClick = {
                                        selectedMethod = "question"
                                        verificationSecret = ""
                                    },
                                    label = "Question"
                                )
                                LiquidGlassChip(
                                    selected = selectedMethod == "key",
                                    onClick = {
                                        selectedMethod = "key"
                                        verificationSecret = ""
                                    },
                                    label = "Recovery Key"
                                )
                            }
                        }

                        if (selectedMethod == "question" && hasRecoveryQuestion) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = recoveryQuestion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            OutlinedTextField(
                                value = verificationSecret,
                                onValueChange = { verificationSecret = it },
                                label = { Text("Recovery Answer") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (hasRecoveryKey) {
                            OutlinedTextField(
                                value = verificationSecret,
                                onValueChange = { verificationSecret = it.uppercase() },
                                label = { Text("Backup Recovery Key (EMS-XXXX-XXXX-XXXX)") },
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (canUseBiometric) {
                            LiquidGlassOutlinedButton(
                                text = "Verify with Fingerprint",
                                icon = Icons.Rounded.Fingerprint,
                                minHeight = 46.dp,
                                onClick = { triggerBiometricPrompt(forRecovery = true) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    Text(
                        "Identity verified. Set a new administrator PIN / password below.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = newResetPin,
                        onValueChange = { newResetPin = it },
                        label = { Text("New PIN / Password (min 4 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmResetPin,
                        onValueChange = { confirmResetPin = it },
                        label = { Text("Confirm New PIN / Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (!recoveryDialogError.isNullOrBlank()) {
                    Text(
                        text = recoveryDialogError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
