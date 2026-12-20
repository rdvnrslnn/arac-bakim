package com.rdvnrslnn.aracbakim.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DiscFull
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TireRepair
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.rdvnrslnn.aracbakim.data.ReminderType

/** Parça adına göre simge; listede olmayan parçalar için anahtar. */
fun partIcon(name: String): ImageVector = when (name) {
    "Motor yağı" -> Icons.Filled.OilBarrel
    "Yağ filtresi" -> Icons.Filled.FilterAlt
    "Hava filtresi" -> Icons.Filled.Air
    "Polen filtresi" -> Icons.Filled.LocalFlorist
    "Yakıt filtresi" -> Icons.Filled.LocalGasStation
    "Triger seti" -> Icons.Filled.Settings
    "Fren balatası" -> Icons.Filled.DiscFull
    "Akü" -> Icons.Filled.BatteryChargingFull
    "Antifriz" -> Icons.Filled.WaterDrop
    "Lastik" -> Icons.Filled.TireRepair
    else -> Icons.Filled.Build
}

fun reminderIcon(type: ReminderType): ImageVector = when (type) {
    ReminderType.MUAYENE -> Icons.Filled.Verified
    ReminderType.TRAFIK_SIGORTASI -> Icons.Filled.Shield
    ReminderType.KASKO -> Icons.Filled.DirectionsCar
    ReminderType.MTV -> Icons.Filled.AccountBalance
    ReminderType.KIS_LASTIGI -> Icons.Filled.AcUnit
    ReminderType.YAZ_LASTIGI -> Icons.Filled.WbSunny
}
