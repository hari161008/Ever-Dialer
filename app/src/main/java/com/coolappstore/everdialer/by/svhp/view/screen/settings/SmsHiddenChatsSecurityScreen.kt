package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsHiddenChatsSecurityScreen(
    navigator: DestinationsNavigator
) {
    val prefs: PreferenceManager = koinInject()
    val context = LocalContext.current
    val settingsVer by prefs.settingsChanged.collectAsState()

    var hiddenAuthType by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_AUTH_TYPE, "") ?: "")
    }
    val secretCode = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_CODE, "") ?: ""
    }

    var activeSetupType by remember { mutableStateOf<String?>(null) }
    var showSecretCodeDialog by remember { mutableStateOf(false) }
    var secretCodeInput by remember(secretCode) { mutableStateOf(secretCode) }

    val systemBiometricsAvailable = remember {
        val bm = BiometricManager.from(context)
        bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
            BiometricManager.BIOMETRIC_SUCCESS
    }

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Hidden Chats Security",
                    onBackClick = { closeWithAnimation() }
                )
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) { innerPadding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                innerPadding.calculateBottomPadding()
            )
            val scrollState = rememberScrollState()
            ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(scrollModifier)
                        .padding(
                            start = 16.dp,
                            top = innerPadding.calculateTopPadding() + 8.dp,
                            end = 16.dp,
                            bottom = 16.dp + navBarBottom
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Unlock Methods"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                    )
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            // 1. System Biometrics
                            RivoListItem(
                                headline = "System Biometrics",
                                supporting = if (systemBiometricsAvailable) {
                                    "Fingerprint or device credentials (separate from App Lock)"
                                } else {
                                    "Not available on this device"
                                },
                                leadingIcon = Icons.Default.Fingerprint,
                                iconContainerColor = Color(0xFF6750A4),
                                trailingIcon = if (hiddenAuthType == "system") Icons.Default.CheckCircle else null,
                                onClick = {
                                    if (systemBiometricsAvailable) {
                                        val hasPin = (prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_PIN, "") ?: "").isNotEmpty()
                                        val hasPattern = (prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_PATTERN, "") ?: "").isNotEmpty()
                                        val hasPassword = (prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_PASSWORD, "") ?: "").isNotEmpty()
                                        if (!hasPin && !hasPattern && !hasPassword) {
                                            Toast.makeText(
                                                context,
                                                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Please set a Hidden Chats PIN, Password, or Pattern first."),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            hiddenAuthType = "system"
                                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_AUTH_TYPE, "system")
                                        }
                                    }
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            // 2. PIN
                            RivoListItem(
                                headline = "PIN",
                                supporting = if (hiddenAuthType == "pin") "Active Hidden Chats PIN" else "Set a numeric PIN",
                                leadingIcon = Icons.Default.Pin,
                                iconContainerColor = Color(0xFF2196F3),
                                trailingIcon = if (hiddenAuthType == "pin") Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                                onClick = { activeSetupType = "pin" }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            // 3. Password
                            RivoListItem(
                                headline = "Password",
                                supporting = if (hiddenAuthType == "password") "Active Hidden Chats password" else "Set an alphanumeric password",
                                leadingIcon = Icons.Default.Key,
                                iconContainerColor = Color(0xFF4CAF50),
                                trailingIcon = if (hiddenAuthType == "password") Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                                onClick = { activeSetupType = "password" }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            // 4. Pattern
                            RivoListItem(
                                headline = "Pattern",
                                supporting = if (hiddenAuthType == "pattern") "Active Hidden Chats pattern" else "Set a lock pattern",
                                leadingIcon = Icons.Default.Pattern,
                                iconContainerColor = Color(0xFFFF9800),
                                trailingIcon = if (hiddenAuthType == "pattern") Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                                onClick = { activeSetupType = "pattern" }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            // 5. None
                            RivoListItem(
                                headline = "None (Disable Lock)",
                                supporting = if (hiddenAuthType.isEmpty()) "No authentication required" else "Remove lock from Hidden Chats",
                                leadingIcon = Icons.Default.LockOpen,
                                iconContainerColor = Color(0xFF607D8B),
                                trailingIcon = if (hiddenAuthType.isEmpty()) Icons.Default.CheckCircle else null,
                                onClick = {
                                    hiddenAuthType = ""
                                    prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_AUTH_TYPE, "")
                                }
                            )
                        }
                    }

                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Dialpad Access"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                    )
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Dialpad Secret Code",
                                supporting = if (secretCode.isNotBlank()) "Dial $secretCode to open Hidden Chats" else "Not set",
                                leadingIcon = Icons.Default.Dialpad,
                                iconContainerColor = Color(0xFF009688),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    secretCodeInput = secretCode
                                    showSecretCodeDialog = true
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showSecretCodeDialog) {
        AlertDialog(
            onDismissRequest = { showSecretCodeDialog = false },
            title = { Text("Dialpad Secret Code") },
            text = {
                OutlinedTextField(
                    value = secretCodeInput,
                    onValueChange = { secretCodeInput = it.filter { c -> c.isDigit() || c == '*' || c == '#' } },
                    label = { Text("e.g. *#777#* or 7777") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_CODE, secretCodeInput.trim())
                        showSecretCodeDialog = false
                        Toast.makeText(
                            context,
                            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Secret code saved"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSecretCodeDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (activeSetupType != null) {
        val mainPin = remember { prefs.getString(PreferenceManager.KEY_BIOMETRICS_PIN, "") ?: "" }
        val mainPassword = remember { prefs.getString(PreferenceManager.KEY_BIOMETRICS_PASSWORD, "") ?: "" }
        val mainPattern = remember { prefs.getString(PreferenceManager.KEY_BIOMETRICS_PATTERN, "") ?: "" }
        Dialog(
            onDismissRequest = { activeSetupType = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                when (activeSetupType) {
                    "pin" -> PinCredentialView(
                        isVerify = false,
                        disallowedPin = mainPin,
                        disallowedErrorText = "Use a different PIN from App Lock",
                        title = "Set Hidden Chats PIN",
                        onConfirm = { pin ->
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_PIN, pin)
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_BACKUP_TYPE, "pin")
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_AUTH_TYPE, "pin")
                            hiddenAuthType = "pin"
                            activeSetupType = null
                        },
                        onDismiss = { activeSetupType = null }
                    )
                    "password" -> PasswordCredentialView(
                        isVerify = false,
                        disallowedPassword = mainPassword,
                        disallowedErrorText = "Use a different password from App Lock",
                        title = "Set Hidden Chats Password",
                        onConfirm = { pwd ->
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_PASSWORD, pwd)
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_BACKUP_TYPE, "password")
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_AUTH_TYPE, "password")
                            hiddenAuthType = "password"
                            activeSetupType = null
                        },
                        onDismiss = { activeSetupType = null }
                    )
                    "pattern" -> PatternCredentialView(
                        isVerify = false,
                        disallowedPattern = mainPattern,
                        disallowedErrorText = "Use a different pattern from App Lock",
                        title = "Set Hidden Chats Pattern",
                        onConfirm = { pat ->
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_PATTERN, pat)
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_BACKUP_TYPE, "pattern")
                            prefs.setString(PreferenceManager.KEY_HIDDEN_CHATS_AUTH_TYPE, "pattern")
                            hiddenAuthType = "pattern"
                            activeSetupType = null
                        },
                        onDismiss = { activeSetupType = null }
                    )
                }
            }
        }
    }
}
