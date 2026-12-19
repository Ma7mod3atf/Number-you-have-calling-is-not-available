package com.example.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CancelMode
import com.example.data.EgyptianCarrier
import com.example.data.UssdCodes
import com.example.data.UssdPreset
import com.example.ui.theme.CodeTextStyleLarge
import com.example.ui.theme.CodeTextStyleMedium
import com.example.ui.theme.CodeTextStyleSmall
import com.example.ui.theme.LocalStatusColors
import com.example.widget.CallGuardCompactWidgetProvider
import com.example.widget.CallGuardWidgetProvider

@Composable
fun MainScreen(
    uiState: MainUiState,
    onToggleService: () -> Unit,
    onActivate: () -> Unit,
    onCancel: () -> Unit,
    onCheckStatus: () -> Unit,
    onSelectCarrier: (EgyptianCarrier) -> Unit,
    onSelectCode: (String) -> Unit,
    onCopyCode: (String) -> Unit,
    onRemoveCustomCode: (String) -> Unit,
    onOpenCustomDialog: () -> Unit,
    onDismissCustomDialog: () -> Unit,
    onSaveCustomCode: (String, String) -> Boolean,
    onToggleDirectCall: (Boolean) -> Unit,
    onSelectCancelMode: (CancelMode) -> Unit,
    onOpenInfoSheet: () -> Unit,
    onDismissInfoSheet: () -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val statusColors = LocalStatusColors.current
    val prefs = uiState.prefs

    val accentColor by animateColorAsState(
        targetValue = if (prefs.isServiceActive) statusColors.active else statusColors.available,
        label = "accentColor",
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "header") {
                    HeaderBar(
                        isServiceActive = prefs.isServiceActive,
                        onOpenInfo = onOpenInfoSheet,
                    )
                }

                item(key = "hero") {
                    HeroSwitchCard(
                        isServiceActive = prefs.isServiceActive,
                        activeCode = prefs.activePreset.code,
                        cancelCode = prefs.effectiveCancelCode,
                        carrierName = prefs.carrier.displayNameAr,
                        accentColor = accentColor,
                        onToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleService()
                        },
                        onActivate = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onActivate()
                        },
                        onCancel = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCancel()
                        },
                        onCheckStatus = onCheckStatus,
                    )
                }

                item(key = "carrier_selector") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionLabel(text = stringResource(R.string.section_network))
                        CarrierSelectorRow(
                            selectedCarrier = prefs.carrier,
                            onSelectCarrier = { carrier ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectCarrier(carrier)
                            },
                        )
                    }
                }

                item(key = "codes_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionLabel(text = stringResource(R.string.section_codes))
                            Surface(
                                onClick = onOpenCustomDialog,
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("add_custom_code_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.action_add_custom),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            prefs.allPresetsForCarrier.forEach { preset ->
                                CodePresetCard(
                                    preset = preset,
                                    isSelected = preset.id == prefs.activePreset.id,
                                    carrierColor = Color(prefs.carrier.brandColorHex),
                                    onSelect = { onSelectCode(preset.id) },
                                    onCopy = { onCopyCode(preset.code) },
                                    onDelete = if (preset.isCustom) {
                                        { onRemoveCustomCode(preset.id) }
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                    }
                }

                item(key = "settings") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionLabel(text = stringResource(R.string.section_settings))
                        OperationSettingsCard(
                            directCallEnabled = prefs.directCallEnabled,
                            hasCallPermission = uiState.hasCallPermission,
                            cancelMode = prefs.cancelMode,
                            onToggleDirectCall = onToggleDirectCall,
                            onSelectCancelMode = onSelectCancelMode,
                        )
                    }
                }

                item(key = "widget_card") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionLabel(text = stringResource(R.string.section_widget))
                        WidgetPinCard(
                            isServiceActive = prefs.isServiceActive,
                            carrierShortName = prefs.carrier.shortNameAr,
                            activeCode = prefs.activePreset.code,
                            onPinControlClick = {
                                requestPinWidget(context, CallGuardWidgetProvider::class.java)
                            },
                            onPinCompactClick = {
                                requestPinWidget(context, CallGuardCompactWidgetProvider::class.java)
                            },
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (uiState.showInfoSheet) {
        InfoGuideSheet(onDismiss = onDismissInfoSheet)
    }

    if (uiState.showCustomCodeDialog) {
        AddCustomCodeDialog(
            onDismiss = onDismissCustomDialog,
            onSave = onSaveCustomCode,
        )
    }
}

@Composable
private fun HeaderBar(
    isServiceActive: Boolean,
    onOpenInfo: () -> Unit,
) {
    val statusColors = LocalStatusColors.current
    val pillBg = if (isServiceActive) statusColors.activeContainer else statusColors.availableContainer
    val pillFg = if (isServiceActive) statusColors.onActiveContainer else statusColors.onAvailableContainer
    val dotColor = if (isServiceActive) statusColors.active else statusColors.available

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = pillBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                        Text(
                            text = stringResource(
                                if (isServiceActive) R.string.status_active_short else R.string.status_inactive_short,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = pillFg,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        IconButton(
            onClick = onOpenInfo,
            modifier = Modifier.testTag("info_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = stringResource(R.string.cd_info_button),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun HeroSwitchCard(
    isServiceActive: Boolean,
    activeCode: String,
    cancelCode: String,
    carrierName: String,
    accentColor: Color,
    onToggle: () -> Unit,
    onActivate: () -> Unit,
    onCancel: () -> Unit,
    onCheckStatus: () -> Unit,
) {
    val statusColors = LocalStatusColors.current
    val scale by animateFloatAsState(
        targetValue = if (isServiceActive) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "powerScale",
    )

    val buttonContainer by animateColorAsState(
        targetValue = if (isServiceActive) statusColors.activeContainer else statusColors.availableContainer,
        label = "powerContainer",
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width / 2f, size.height * 0.34f),
                            radius = size.width * 0.58f,
                        ),
                        center = Offset(size.width / 2f, size.height * 0.34f),
                        radius = size.width * 0.58f,
                    )
                }
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Tactile central switch ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(scale)
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.10f))
                    .border(2.dp, accentColor.copy(alpha = 0.32f), CircleShape)
                    .clickable(onClick = onToggle)
                    .testTag("hero_toggle_button"),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(buttonContainer)
                        .border(2.dp, accentColor, CircleShape),
                ) {
                    Icon(
                        painter = painterResource(
                            if (isServiceActive) R.drawable.ic_phone_off else R.drawable.ic_power,
                        ),
                        contentDescription = stringResource(R.string.cd_toggle_service),
                        tint = accentColor,
                        modifier = Modifier.size(44.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(
                    if (isServiceActive) R.string.status_active else R.string.status_inactive,
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = carrierName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = if (isServiceActive) cancelCode else activeCode,
                            style = CodeTextStyleLarge,
                            color = accentColor,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onActivate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = statusColors.active,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("activate_button"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_phone_off),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_activate),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = onCancel,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = statusColors.availableContainer,
                        contentColor = statusColors.onAvailableContainer,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("cancel_button"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_phone_active),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onCheckStatus,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, statusColors.borderStrong),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("check_status_button"),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_status),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_check_status),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.width(8.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = UssdCodes.CHECK_STATUS,
                        style = CodeTextStyleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.status_hint_tracked),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CarrierSelectorRow(
    selectedCarrier: EgyptianCarrier,
    onSelectCarrier: (EgyptianCarrier) -> Unit,
) {
    val statusColors = LocalStatusColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        EgyptianCarrier.entries.forEach { carrier ->
            val isSelected = carrier == selectedCarrier
            val brandColor = Color(carrier.brandColorHex)

            Surface(
                onClick = { onSelectCarrier(carrier) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) {
                    brandColor.copy(alpha = 0.12f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) brandColor else statusColors.border,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("carrier_chip_${carrier.id}"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(brandColor),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = carrier.shortNameAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CodePresetCard(
    preset: UssdPreset,
    isSelected: Boolean,
    carrierColor: Color,
    onSelect: () -> Unit,
    onCopy: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val statusColors = LocalStatusColors.current

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            carrierColor.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) carrierColor else statusColors.border,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("preset_card_${preset.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = if (isSelected) carrierColor else statusColors.borderStrong,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(carrierColor),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = preset.code,
                            style = CodeTextStyleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (preset.isRecommended) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = carrierColor.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = "موصى به",
                                style = MaterialTheme.typography.labelSmall,
                                color = carrierColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = preset.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("copy_code_${preset.id}"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_copy),
                        contentDescription = stringResource(R.string.cd_copy_code),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_code_${preset.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.cd_delete_custom),
                            tint = statusColors.active,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OperationSettingsCard(
    directCallEnabled: Boolean,
    hasCallPermission: Boolean,
    cancelMode: CancelMode,
    onToggleDirectCall: (Boolean) -> Unit,
    onSelectCancelMode: (CancelMode) -> Unit,
) {
    val statusColors = LocalStatusColors.current

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = stringResource(R.string.mode_direct_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(
                            if (directCallEnabled && hasCallPermission) {
                                R.string.mode_direct_on
                            } else {
                                R.string.mode_direct_off
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = directCallEnabled && hasCallPermission,
                    onCheckedChange = onToggleDirectCall,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = statusColors.available,
                    ),
                    modifier = Modifier.testTag("direct_call_switch"),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.cancel_mode_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CancelModeChip(
                        title = stringResource(R.string.cancel_mode_all),
                        selected = cancelMode == CancelMode.CANCEL_ALL,
                        onClick = { onSelectCancelMode(CancelMode.CANCEL_ALL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_mode_002"),
                    )
                    CancelModeChip(
                        title = stringResource(R.string.cancel_mode_21),
                        selected = cancelMode == CancelMode.CANCEL_UNCONDITIONAL,
                        onClick = { onSelectCancelMode(CancelMode.CANCEL_UNCONDITIONAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_mode_21"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CancelModeChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColors = LocalStatusColors.current

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            statusColors.availableContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) statusColors.available else statusColors.border,
        ),
        modifier = modifier.height(48.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) {
                    statusColors.onAvailableContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WidgetPinCard(
    isServiceActive: Boolean,
    carrierShortName: String,
    activeCode: String,
    onPinControlClick: () -> Unit,
    onPinCompactClick: () -> Unit,
) {
    val statusColors = LocalStatusColors.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_widgets),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.widget_promo_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.widget_promo_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Live mini-preview matching the actual home screen widget look
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = statusColors.widgetPreviewSurface,
                border = BorderStroke(1.dp, statusColors.widgetPreviewBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isServiceActive) statusColors.active else statusColors.available,
                                    ),
                            )
                            Text(
                                text = "$carrierShortName • ${
                                    stringResource(
                                        if (isServiceActive) R.string.status_active_short else R.string.status_inactive_short,
                                    )
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColors.widgetPreviewText,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = activeCode,
                                style = CodeTextStyleSmall,
                                color = statusColors.widgetPreviewMuted,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = statusColors.active,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.widget_btn_activate),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = statusColors.available,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.widget_btn_cancel),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPinControlClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("pin_widget_button"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_widgets),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_pin_widget),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onPinCompactClick,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, statusColors.borderStrong),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("pin_compact_widget_button"),
                ) {
                    Text(
                        text = "زر 1×1",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 2.dp),
    )
}

private fun requestPinWidget(context: Context, providerClass: Class<*>) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = AppWidgetManager.getInstance(context)
        if (manager.isRequestPinAppWidgetSupported) {
            val provider = ComponentName(context, providerClass)
            val requested = manager.requestPinAppWidget(provider, null, null)
            if (requested) {
                Toast.makeText(
                    context,
                    context.getString(R.string.widget_pin_requested),
                    Toast.LENGTH_SHORT,
                ).show()
                return
            }
        }
    }
    Toast.makeText(
        context,
        context.getString(R.string.widget_pin_unsupported),
        Toast.LENGTH_LONG,
    ).show()
}
