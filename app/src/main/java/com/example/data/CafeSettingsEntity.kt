package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cafe_settings")
data class CafeSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val cafeName: String = "Hamro Cafe & Kitchen",
    val tagline: String = "3D & AR Dining Experience",
    val tableNumber: String = "05",
    val whatsappNumber: String = "9779800000000",
    val baseMenuUrl: String = "hamrocafe://menu"
)
