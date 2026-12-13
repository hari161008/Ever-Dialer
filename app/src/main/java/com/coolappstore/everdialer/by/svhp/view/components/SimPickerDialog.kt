package com.coolappstore.everdialer.by.svhp.view.components

import android.telecom.PhoneAccountHandle
import android.telephony.SubscriptionInfo
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SimAccountInfo
import com.coolappstore.everdialer.by.svhp.controller.util.getOrderedSimAccounts
import com.coolappstore.everdialer.by.svhp.view.screen.softDropShadow
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import org.koin.compose.koinInject

/**
 * Modern Material 3 Expressive SIM Picker Dialog.
 *
 * Guarantees strict hardware SIM slot ordering (SIM 1 / slot 0 first, SIM 2 / slot 1 second),
 * displays carrier network names, SIM phone numbers, and user-configured SIM colors.
 */
@Composable
fun SimPickerDialog(
    onDismissRequest: () -> Unit,
    onSimSelected: (PhoneAccountHandle) -> Unit,
    availableAccounts: List<PhoneAccountHandle>? = null,
    title: String = "Call via",
    number: String? = null,
    contactName: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val iconShape = remember(settingsVer) { prefs.getIconShape() }
    val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
    val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
    val iconBgScale = remember(settingsVer) { prefs.getIconBgShapeScale() }
    val rotationAngleProvider = LocalPfpRotationAngle.current

    val simAccounts: List<SimAccountInfo> = remember(availableAccounts) {
        getOrderedSimAccounts(context, availableAccounts)
    }

    if (simAccounts.isNotEmpty()) {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity {
                val cardCorner = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
                val dialogShape = RoundedCornerShape((cardCorner * (32f / 28f)).dp)
                val badgeShape = RoundedCornerShape((cardCorner * (20f / 28f)).dp)
                val itemShape = RoundedCornerShape((cardCorner * (22f / 28f)).dp)
                val cancelShape = RoundedCornerShape((cardCorner * (24f / 28f)).dp)
                val callDefaultShape = RoundedCornerShape((cardCorner * (19f / 28f)).dp)
                val callShapeKey = remember(iconShape) {
                    IconShapeRegistry.resolveShapeKey(iconShape, "sim_picker_call")
                }
                val callBtnShape = IconShapeRegistry.resolveShape(callShapeKey, callDefaultShape, 0.dp)
                val shouldAnimateCall = iconAnimate && IconShapeRegistry.isExpressive(callShapeKey)
                val callContainerSize = (38.dp * iconBgScale).coerceIn(32.dp, 46.dp)
                val callIconSize = (18.dp * iconSizeScale).coerceIn(14.dp, 24.dp)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        shape = dialogShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 6.dp,
                        shadowElevation = 16.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 24.dp)
                        ) {
                            // Header badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = badgeShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SimCard,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose SIM"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val resolvedContactName = remember(contactName, number) {
                                val cleanNumber = number?.trim().orEmpty()
                                val sanitizedNumber = if (cleanNumber.isNotEmpty()) {
                                    com.coolappstore.everdialer.by.svhp.controller.util.sanitizeDialNumber(cleanNumber)
                                } else ""
                                val provided = contactName?.trim()?.takeIf {
                                    it.isNotBlank() &&
                                        !it.equals("Unknown", ignoreCase = true) &&
                                        !it.equals("null", ignoreCase = true) &&
                                        (cleanNumber.isEmpty() || (
                                            it != cleanNumber &&
                                                com.coolappstore.everdialer.by.svhp.controller.util.sanitizeDialNumber(it) != sanitizedNumber
                                            ))
                                }
                                if (provided != null) {
                                    provided
                                } else if (cleanNumber.isNotEmpty()) {
                                    try {
                                        org.koin.core.context.GlobalContext.get()
                                            .getOrNull<com.coolappstore.everdialer.by.svhp.modal.`interface`.IContactsRepository>()
                                            ?.getContactByNumber(cleanNumber)
                                            ?.name
                                            ?.trim()
                                            ?.takeIf {
                                                it.isNotBlank() &&
                                                    it != cleanNumber &&
                                                    com.coolappstore.everdialer.by.svhp.controller.util.sanitizeDialNumber(it) != sanitizedNumber
                                            }
                                    } catch (_: Throwable) {
                                        null
                                    }
                                } else {
                                    null
                                }
                            }

                            val displayTitle = if (title == "Call via" && !resolvedContactName.isNullOrBlank()) {
                                "${com.coolappstore.everdialer.by.svhp.controller.util.tr("Call")} $resolvedContactName ${com.coolappstore.everdialer.by.svhp.controller.util.tr("via")}"
                            } else {
                                com.coolappstore.everdialer.by.svhp.controller.util.tr(title)
                            }

                            Text(
                                text = displayTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Contact / Number target indicator if present
                            val targetInfo = when {
                                title == "Call via" && !resolvedContactName.isNullOrBlank() ->
                                    number?.takeIf { it.isNotBlank() }
                                !resolvedContactName.isNullOrBlank() && !number.isNullOrBlank() ->
                                    "$resolvedContactName • $number"
                                !resolvedContactName.isNullOrBlank() ->
                                    resolvedContactName
                                !number.isNullOrBlank() ->
                                    number
                                else -> null
                            }
                            if (targetInfo != null) {
                                Text(
                                    text = targetInfo,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // List of SIM accounts, guaranteed strictly ordered
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                simAccounts.forEach { acc ->
                                    val simColor = Color(acc.colorInt)
                                    val slotNum = acc.slotIndex + 1
                                    val isKnownSim = acc.slotIndex in 0..1
                                    val rawName = acc.displayName.trim()

                                    // Display name guarantee: prominently display the SIM / carrier name
                                    val titleText = if (isKnownSim) {
                                        if (rawName.equals("SIM $slotNum", ignoreCase = true) || rawName.equals("Slot $slotNum", ignoreCase = true)) {
                                            if (!acc.carrierName.isNullOrBlank() && !acc.carrierName.equals(rawName, ignoreCase = true)) {
                                                "SIM $slotNum • ${acc.carrierName}"
                                            } else {
                                                "SIM $slotNum"
                                            }
                                        } else if (rawName.startsWith("SIM $slotNum", ignoreCase = true)) {
                                            rawName
                                        } else {
                                            "SIM $slotNum • $rawName"
                                        }
                                    } else {
                                        rawName
                                    }

                                    // Subtitle: SIM phone number and/or network carrier info
                                    val subtitleText = when {
                                        !acc.number.isNullOrBlank() && !acc.carrierName.isNullOrBlank() && !titleText.contains(acc.carrierName, ignoreCase = true) ->
                                            "${acc.carrierName} • ${acc.number}"
                                        !acc.number.isNullOrBlank() ->
                                            acc.number
                                        !acc.carrierName.isNullOrBlank() && !titleText.contains(acc.carrierName, ignoreCase = true) ->
                                            acc.carrierName
                                        isKnownSim ->
                                            "Slot $slotNum"
                                        else ->
                                            "Calling account"
                                    }

                                    Surface(
                                        onClick = { onSimSelected(acc.handle) },
                                        shape = itemShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        tonalElevation = 0.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // SIM Slot Badge matching Call Logs SIM icon colors (no background container)
                                            if (acc.slotIndex in 0..1) {
                                                SimSlotBadge(
                                                    slot = acc.slotIndex,
                                                    overrideColor = simColor,
                                                    modifier = Modifier.size(width = 28.dp, height = 34.dp),
                                                    fontSize = 15.sp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Phone,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(16.dp))

                                            // SIM / Carrier name and phone number
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = titleText,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = subtitleText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            // Action call button using dynamic theme color + adaptive icon shape/size
                                            Surface(
                                                shape = callBtnShape,
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                tonalElevation = 0.dp,
                                                modifier = Modifier
                                                    .size(callContainerSize)
                                                    .then(
                                                        if (shouldAnimateCall) {
                                                            Modifier.graphicsLayer { rotationZ = rotationAngleProvider() }
                                                        } else Modifier
                                                    )
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.Call,
                                                        contentDescription = "Call via ${acc.displayName}",
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier
                                                            .size(callIconSize)
                                                            .then(
                                                                if (shouldAnimateCall) {
                                                                    Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() }
                                                                } else Modifier
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Dismiss button with pill-style background
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                FilledTonalButton(
                                    onClick = onDismissRequest,
                                    shape = cancelShape,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        SideEffect {
            onDismissRequest()
        }
    }
}

@Composable
fun FloatingDualSimPill(
    sortedSims: List<SubscriptionInfo>,
    selectedSubId: Int?,
    sim1Color: Color,
    sim2Color: Color,
    pillColor: Color,
    isDarkSurface: Boolean,
    onSelectSim: (SubscriptionInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    if (sortedSims.size != 2) return
    val cardCorner = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val outerShape = RoundedCornerShape((cardCorner * (20f / 28f)).dp)
    val itemShape = RoundedCornerShape((cardCorner * (15f / 28f)).dp)

    Box(
        modifier = modifier
            .softDropShadow(shape = outerShape, elevation = 5.dp, isDark = isDarkSurface)
    ) {
        Surface(
            shape = outerShape,
            color = pillColor,
            tonalElevation = 2.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                sortedSims.forEach { sim ->
                    val isSelected = selectedSubId == sim.subscriptionId
                    val simColor = if (sim.simSlotIndex == 0) sim1Color else sim2Color
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) {
                            simColor.copy(alpha = if (isDarkSurface) 0.26f else 0.16f)
                        } else {
                            Color.Transparent
                        },
                        label = "floatingSimChipBg"
                    )
                    val badgeScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.06f else 0.90f,
                        label = "floatingSimBadgeScale"
                    )
                    val badgeAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.45f,
                        label = "floatingSimBadgeAlpha"
                    )

                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 30.dp)
                            .clip(itemShape)
                            .background(chipBg)
                            .clickable { onSelectSim(sim) },
                        contentAlignment = Alignment.Center
                    ) {
                        SimSlotBadge(
                            slot = sim.simSlotIndex,
                            overrideColor = simColor,
                            modifier = Modifier
                                .size(width = 17.dp, height = 20.dp)
                                .graphicsLayer {
                                    scaleX = badgeScale
                                    scaleY = badgeScale
                                    alpha = badgeAlpha
                                },
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
