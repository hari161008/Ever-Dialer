package com.modiprincekr.thedialer.view.screen

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.modiprincekr.thedialer.controller.util.BinnedConversation
import com.modiprincekr.thedialer.controller.util.SmsBinRepository
import com.modiprincekr.thedialer.view.components.ExpressiveAvatar
import com.modiprincekr.thedialer.controller.SmsViewModel
import org.koin.compose.viewmodel.koinActivityViewModel
import com.modiprincekr.thedialer.view.components.performAppHaptic
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Destination<RootGraph>
@Composable
fun SmsBinScreen(navigator: DestinationsNavigator) {
    val context = LocalContext.current
    val smsVM: SmsViewModel = koinActivityViewModel()
    var binnedItems by remember { mutableStateOf(SmsBinRepository.getBinnedConversations(context)) }
    var showEmptyBinDialog by remember { mutableStateOf(false) }

    fun refreshList() {
        binnedItems = SmsBinRepository.getBinnedConversations(context)
    }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = {
                                performAppHaptic(context, "light")
                                navigator.popBackStack()
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Bin",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${binnedItems.size} conversation${if (binnedItems.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (binnedItems.isNotEmpty()) {
                        FilledTonalButton(
                            onClick = { showEmptyBinDialog = true },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Empty Bin", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Retention Notice Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "Items in the Bin are kept for 30 days before being permanently deleted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            if (binnedItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyBinIllustration()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(binnedItems, key = { it.threadId }) { item ->
                        BinnedItemCard(
                            item = item,
                            onRestore = {
                                SmsBinRepository.restoreFromBin(context, item.threadId)
                                smsVM.reloadConversations()
                                refreshList()
                                Toast.makeText(context, "Restored to Messages", Toast.LENGTH_SHORT).show()
                            },
                            onDeletePermanently = {
                                smsVM.deleteThread(item.threadId)
                                SmsBinRepository.deletePermanently(context, item.threadId)
                                refreshList()
                                Toast.makeText(context, "Deleted permanently", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEmptyBinDialog) {
        AlertDialog(
            onDismissRequest = { showEmptyBinDialog = false },
            icon = { Icon(Icons.Outlined.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Empty Bin?") },
            text = { Text("All conversations in the Bin will be permanently removed. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showEmptyBinDialog = false
                        binnedItems.forEach { smsVM.deleteThread(it.threadId) }
                        SmsBinRepository.emptyBin(context)
                        smsVM.reloadConversations()
                        refreshList()
                        Toast.makeText(context, "Bin emptied", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Empty Bin")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyBinDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun BinnedItemCard(
    item: BinnedConversation,
    onRestore: () -> Unit,
    onDeletePermanently: () -> Unit
) {
    val now = System.currentTimeMillis()
    val elapsed = now - item.deletedAtMillis
    val thirtyDays = 30L * 24 * 60 * 60 * 1000L
    val daysRemaining = maxOf(1, ((thirtyDays - elapsed) / (24 * 60 * 60 * 1000L)).toInt())

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveAvatar(
                    name = item.contactName ?: item.address,
                    photoUri = item.photoUri,
                    size = 42.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.contactName ?: item.address,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.snippet.ifBlank { "No message text" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "$daysRemaining d left",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                thickness = 0.5.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onRestore,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Restore", fontSize = 12.sp)
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onDeletePermanently,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun EmptyBinIllustration() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(160.dp)) {
            val w = size.width
            val h = size.height

            // 1. Soft pastel background blob
            drawCircle(
                color = Color(0xFFE3F2FD),
                radius = w * 0.44f,
                center = Offset(w * 0.5f, h * 0.55f)
            )

            // 2. Coral accent circle
            drawCircle(
                color = Color(0xFFFF8A80),
                radius = 12f,
                center = Offset(w * 0.22f, h * 0.35f)
            )

            // 3. Yellow star / diamond
            rotate(45f, pivot = Offset(w * 0.8f, h * 0.32f)) {
                drawRoundRect(
                    color = Color(0xFFFFD54F),
                    topLeft = Offset(w * 0.76f, h * 0.28f),
                    size = Size(16f, 16f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }

            // 4. White floating sparkles / bubbles
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = 7f,
                center = Offset(w * 0.35f, h * 0.24f)
            )
            drawCircle(
                color = Color(0xFFFFD54F),
                radius = 5f,
                center = Offset(w * 0.65f, h * 0.20f)
            )

            // 5. Trash can body (tapered pastel blue bucket)
            val canTopLeft = Offset(w * 0.32f, h * 0.48f)
            val canWidth = w * 0.36f
            val canHeight = h * 0.40f

            drawRoundRect(
                color = Color(0xFF90CAF9),
                topLeft = canTopLeft,
                size = Size(canWidth, canHeight),
                cornerRadius = CornerRadius(16f, 16f)
            )

            // Vertical rib lines inside trash can
            val ribColor = Color(0xFF64B5F6)
            val strokeW = 4f
            drawLine(
                color = ribColor,
                start = Offset(w * 0.42f, h * 0.54f),
                end = Offset(w * 0.42f, h * 0.80f),
                strokeWidth = strokeW
            )
            drawLine(
                color = ribColor,
                start = Offset(w * 0.50f, h * 0.54f),
                end = Offset(w * 0.50f, h * 0.80f),
                strokeWidth = strokeW
            )
            drawLine(
                color = ribColor,
                start = Offset(w * 0.58f, h * 0.54f),
                end = Offset(w * 0.58f, h * 0.80f),
                strokeWidth = strokeW
            )

            // 6. Tilted lid floating above with handle
            rotate(-14f, pivot = Offset(w * 0.50f, h * 0.42f)) {
                // Lid rim
                drawRoundRect(
                    color = Color(0xFF42A5F5),
                    topLeft = Offset(w * 0.28f, h * 0.41f),
                    size = Size(w * 0.44f, 12f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Lid handle
                drawRoundRect(
                    color = Color(0xFF1E88E5),
                    topLeft = Offset(w * 0.44f, h * 0.34f),
                    size = Size(w * 0.12f, 10f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Bin is empty",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Conversations you delete will stay here for 30 days before being permanently removed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
