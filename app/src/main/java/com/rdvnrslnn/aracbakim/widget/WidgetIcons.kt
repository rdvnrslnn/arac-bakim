package com.rdvnrslnn.aracbakim.widget

import androidx.annotation.DrawableRes
import com.rdvnrslnn.aracbakim.R
import com.rdvnrslnn.aracbakim.data.ReminderType

/*
 * Widget Compose simgelerini çizemez; aynı simgelerin drawable hâlleri burada.
 * ui/common/AppIcons.kt içindeki partIcon ve reminderIcon ile aynı kalmalı.
 */

@DrawableRes
fun partIconRes(name: String): Int = when (name) {
    "Motor yağı" -> R.drawable.widget_ic_oil_barrel
    "Yağ filtresi" -> R.drawable.widget_ic_filter_alt
    "Hava filtresi" -> R.drawable.widget_ic_air
    "Polen filtresi" -> R.drawable.widget_ic_local_florist
    "Yakıt filtresi" -> R.drawable.widget_ic_local_gas_station
    "Triger seti" -> R.drawable.widget_ic_settings
    "Fren balatası" -> R.drawable.widget_ic_disc_full
    "Akü" -> R.drawable.widget_ic_battery_charging_full
    "Antifriz" -> R.drawable.widget_ic_water_drop
    "Lastik", "Ön lastik", "Arka lastik" -> R.drawable.widget_ic_tire_repair
    "Buji" -> R.drawable.widget_ic_flash_on
    "Zincir yağlama" -> R.drawable.widget_ic_link
    "Zincir-dişli seti" -> R.drawable.widget_ic_settings
    "Fren hidroliği" -> R.drawable.widget_ic_opacity
    "Valf ayarı" -> R.drawable.widget_ic_tune
    else -> R.drawable.widget_ic_build
}

@DrawableRes
fun reminderIconRes(type: ReminderType): Int = when (type) {
    ReminderType.MUAYENE -> R.drawable.widget_ic_verified
    ReminderType.TRAFIK_SIGORTASI -> R.drawable.widget_ic_shield
    ReminderType.KASKO -> R.drawable.widget_ic_directions_car
    ReminderType.MTV -> R.drawable.widget_ic_account_balance
    ReminderType.KIS_LASTIGI -> R.drawable.widget_ic_ac_unit
    ReminderType.YAZ_LASTIGI -> R.drawable.widget_ic_wb_sunny
}
