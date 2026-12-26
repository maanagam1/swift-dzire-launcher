package com.drivedeck.launcher.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.drivedeck.launcher.data.AppInfo
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.data.QuickTileAction
import com.drivedeck.launcher.data.QuickTileConfig
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun EditQuickTileDialog(
    tile: QuickTileConfig,
    installedApps: List<AppInfo>,
    onSave: (QuickTileConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    var selectedAction by remember(tile) { mutableStateOf(tile.action) }
    var selectedPkg by remember(tile) { mutableStateOf(tile.packageName) }
    var customLabel by remember(tile) { mutableStateOf(tile.label) }
    var appQuery by remember { mutableStateOf("") }

    val filteredApps = remember(installedApps, appQuery) {
        if (appQuery.isBlank()) installedApps
        else installedApps.filter { it.label.contains(appQuery, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardBgElevated)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Edit Menu Tile #${tile.slot + 1}",
                color = colors.accent,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            LuxuryTextField(
                value = customLabel,
                onValueChange = { customLabel = it.take(14) },
                label = "Button Label",
                keyboardType = KeyboardType.Text,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Built-in Shortcut", color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickTileAction.entries.filter { it != QuickTileAction.CUSTOM_APP }.forEach { act ->
                    val selected = selectedAction == act
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) colors.accent else colors.trackBg)
                            .clickable {
                                selectedAction = act
                                selectedPkg = null
                                customLabel = act.label.substringBefore(" /")
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = act.label,
                            color = if (selected) Color(0xFF171109) else colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.divider)
            Text("Or Pick Any Installed App", color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)

            LuxuryTextField(
                value = appQuery,
                onValueChange = { appQuery = it },
                label = "Search installed apps...",
                keyboardType = KeyboardType.Text,
                modifier = Modifier.fillMaxWidth()
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .heightIn(max = 175.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filteredApps.forEach { app ->
                    val isSelected = selectedAction == QuickTileAction.CUSTOM_APP && selectedPkg == app.packageName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) colors.accent.copy(alpha = 0.2f) else colors.cardBg)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) colors.accent else colors.cardBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedAction = QuickTileAction.CUSTOM_APP
                                selectedPkg = app.packageName
                                customLabel = app.label.take(12)
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (app.icon != null) {
                            Image(
                                bitmap = app.icon,
                                contentDescription = app.label,
                                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = app.label,
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                    Text("Cancel", color = colors.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            QuickTileConfig(
                                slot = tile.slot,
                                label = customLabel.ifBlank { selectedAction.label.substringBefore(" /") },
                                action = selectedAction,
                                packageName = if (selectedAction == QuickTileAction.CUSTOM_APP) selectedPkg else null
                            )
                        )
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color(0xFF171109)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Tile", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EditVehicleStatsDialog(
    settings: LauncherSettings,
    onSave: (
        insuranceExpiryMs: Long,
        pucExpiryMs: Long,
        workDest: String,
        homeDest: String
    ) -> Unit,
    onRefreshWeatherNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    val context = LocalContext.current
    val fmt = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }

    var insuranceMs by remember { mutableLongStateOf(settings.insuranceExpiryMs) }
    var pucMs by remember { mutableLongStateOf(settings.pucExpiryMs) }
    var work by remember { mutableStateOf(settings.workDestination) }
    var home by remember { mutableStateOf(settings.homeDestination) }

    fun pickDate(currentMs: Long, onPicked: (Long) -> Unit) {
        val cal = Calendar.getInstance().apply { timeInMillis = currentMs }
        DatePickerDialog(
            context,
            { _, y, m, d ->
                val chosen = Calendar.getInstance().apply { set(y, m, d, 23, 59, 0) }
                onPicked(chosen.timeInMillis)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardBgElevated)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Reminders & Shortcuts", color = colors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)

            DatePickerRow(
                label = "Insurance Expiry Date",
                value = fmt.format(Date(insuranceMs)),
                daysLeft = LauncherSettings.daysRemaining(insuranceMs),
                onClick = { pickDate(insuranceMs) { insuranceMs = it } }
            )

            DatePickerRow(
                label = "PUC (Pollution) Expiry Date",
                value = fmt.format(Date(pucMs)),
                daysLeft = LauncherSettings.daysRemaining(pucMs),
                onClick = { pickDate(pucMs) { pucMs = it } }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LuxuryTextField(work, { work = it }, "Work address / query", KeyboardType.Text, Modifier.weight(1f))
                LuxuryTextField(home, { home = it }, "Home address / query", KeyboardType.Text, Modifier.weight(1f))
            }

            OutlinedButton(
                onClick = {
                    onRefreshWeatherNow()
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Refresh Live Weather & AQI Now", color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                    Text("Cancel", color = colors.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(insuranceMs, pucMs, work.ifBlank { "Work" }, home.ifBlank { "Home" })
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color(0xFF171109)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DatePickerRow(
    label: String,
    value: String,
    daysLeft: Long,
    onClick: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    val statusColor = when {
        daysLeft <= 15 -> colors.danger
        daysLeft <= 30 -> colors.warning
        else -> colors.success
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, color = colors.textMuted, fontSize = 11.sp)
            Text(value, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (daysLeft < 0) "Expired" else "${daysLeft}d left",
                color = statusColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = colors.accent)
        }
    }
}

@Composable
private fun LuxuryTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier
) {
    val colors = LocalDriveDeckColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.cardBorder,
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedLabelColor = colors.accent,
            unfocusedLabelColor = colors.textMuted
        ),
        modifier = modifier
    )
}
