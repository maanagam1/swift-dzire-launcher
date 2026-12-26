package com.drivedeck.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.drivedeck.launcher.data.FuelLogEntry
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogFuelDialog(
    fuelLogs: List<FuelLogEntry>,
    onAddLog: (litres: Float, amountInr: Int, odometerKm: Int, dateLabel: String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    var litres by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var odometer by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardBgElevated)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Log Fuel & History", color = colors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LuxuryTextField(
                    value = litres,
                    onValueChange = { litres = it },
                    label = "Litres",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                LuxuryTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = "Amount (₹)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                LuxuryTextField(
                    value = odometer,
                    onValueChange = { odometer = it },
                    label = "Odo (km)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                    Text("Close", color = colors.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val l = litres.toFloatOrNull() ?: return@Button
                        val a = amount.toIntOrNull() ?: return@Button
                        val o = odometer.toIntOrNull() ?: 0
                        val today = SimpleDateFormat("d MMM", Locale.getDefault()).format(Date())
                        onAddLog(l, a, o, today)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color(0xFF171109)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Fill", fontWeight = FontWeight.Bold)
                }
            }

            if (fuelLogs.isNotEmpty()) {
                HorizontalDivider(color = colors.divider)
                Text("Recent Fills", color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 140.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    fuelLogs.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.cardBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(entry.dateLabel, color = colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("${entry.litres} L", color = colors.textPrimary, fontSize = 12.sp)
                            Text("₹${entry.amountInr}", color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditVehicleStatsDialog(
    settings: LauncherSettings,
    onSave: (
        fuelRangeKm: Int,
        mileageKmpl: Float,
        fuelCostMonth: Int,
        serviceDueKm: Int,
        insuranceLabel: String,
        workDest: String,
        homeDest: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    var range by remember { mutableStateOf(settings.fuelRangeKm.toString()) }
    var mileage by remember { mutableStateOf(settings.mileageKmpl.toString()) }
    var monthCost by remember { mutableStateOf(settings.fuelCostMonth.toString()) }
    var serviceKm by remember { mutableStateOf(settings.serviceDueKm.toString()) }
    var insurance by remember { mutableStateOf(settings.insuranceLabel) }
    var work by remember { mutableStateOf(settings.workDestination) }
    var home by remember { mutableStateOf(settings.homeDestination) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardBgElevated)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(22.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Vehicle Stats & Reminders", color = colors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LuxuryTextField(range, { range = it }, "Fuel range (km)", KeyboardType.Number, Modifier.weight(1f))
                LuxuryTextField(mileage, { mileage = it }, "Mileage (km/L)", KeyboardType.Decimal, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LuxuryTextField(monthCost, { monthCost = it }, "Month cost (₹)", KeyboardType.Number, Modifier.weight(1f))
                LuxuryTextField(serviceKm, { serviceKm = it }, "Service due (km)", KeyboardType.Number, Modifier.weight(1f))
            }
            LuxuryTextField(insurance, { insurance = it }, "Insurance status", KeyboardType.Text, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LuxuryTextField(work, { work = it }, "Work address/query", KeyboardType.Text, Modifier.weight(1f))
                LuxuryTextField(home, { home = it }, "Home address/query", KeyboardType.Text, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                    Text("Cancel", color = colors.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            range.toIntOrNull() ?: settings.fuelRangeKm,
                            mileage.toFloatOrNull() ?: settings.mileageKmpl,
                            monthCost.toIntOrNull() ?: settings.fuelCostMonth,
                            serviceKm.toIntOrNull() ?: settings.serviceDueKm,
                            insurance.ifBlank { settings.insuranceLabel },
                            work.ifBlank { "Work" },
                            home.ifBlank { "Home" }
                        )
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
