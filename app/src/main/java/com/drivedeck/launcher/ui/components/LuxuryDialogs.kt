package com.drivedeck.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.drivedeck.launcher.data.LauncherSettings
import com.drivedeck.launcher.ui.theme.LocalDriveDeckColors

@Composable
fun EditVehicleStatsDialog(
    settings: LauncherSettings,
    onSave: (
        insuranceLabel: String,
        aqiValue: Int,
        weatherTempC: Int,
        weatherCondition: String,
        workDest: String,
        homeDest: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalDriveDeckColors.current
    var insurance by remember { mutableStateOf(settings.insuranceLabel) }
    var aqi by remember { mutableStateOf(settings.aqiValue.toString()) }
    var temp by remember { mutableStateOf(settings.weatherTempC.toString()) }
    var cond by remember { mutableStateOf(settings.weatherCondition) }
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
            Text("Dashboard Info & Shortcuts", color = colors.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)

            LuxuryTextField(insurance, { insurance = it }, "Insurance status", KeyboardType.Text, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LuxuryTextField(aqi, { aqi = it }, "AQI value", KeyboardType.Number, Modifier.weight(1f))
                LuxuryTextField(temp, { temp = it }, "Temp (°C)", KeyboardType.Number, Modifier.weight(1f))
                LuxuryTextField(cond, { cond = it }, "Weather", KeyboardType.Text, Modifier.weight(1.2f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LuxuryTextField(work, { work = it }, "Work address / query", KeyboardType.Text, Modifier.weight(1f))
                LuxuryTextField(home, { home = it }, "Home address / query", KeyboardType.Text, Modifier.weight(1f))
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
                            insurance.ifBlank { settings.insuranceLabel },
                            aqi.toIntOrNull() ?: settings.aqiValue,
                            temp.toIntOrNull() ?: settings.weatherTempC,
                            cond.ifBlank { settings.weatherCondition },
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
