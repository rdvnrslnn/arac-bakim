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
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TireRepair
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.rdvnrslnn.aracbakim.data.ReminderType
import com.rdvnrslnn.aracbakim.data.VehicleType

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
    "Lastik", "Ön lastik", "Arka lastik" -> Icons.Filled.TireRepair
    "Buji" -> Icons.Filled.FlashOn
    "Zincir yağlama" -> Icons.Filled.Link
    "Zincir-dişli seti" -> Icons.Filled.Settings
    "Fren hidroliği" -> Icons.Filled.Opacity
    "Valf ayarı" -> Icons.Filled.Tune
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

/** Araç türünün küçük simgesi (form ve araç listesi). */
fun vehicleTypeIcon(type: VehicleType): ImageVector = when (type) {
    VehicleType.OTOMOBIL -> Icons.Filled.DirectionsCar
    VehicleType.MOTOSIKLET -> Icons.Filled.TwoWheeler
}
