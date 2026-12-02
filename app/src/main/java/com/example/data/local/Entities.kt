package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class FlowLevel(val label: String) {
    LIGHT("Light"),
    MEDIUM("Medium"),
    HEAVY("Heavy")
}

enum class PainLevel(val label: String) {
    NONE("No Pain"),
    MILD("Mild Cramps"),
    SEVERE("Strong Pain")
}

@Entity(tableName = "cycle_logs")
data class CycleLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDateEpochDay: Long,
    val endDateEpochDay: Long? = null,
    val flowLevel: FlowLevel,
    val painLevel: PainLevel,
    val hasAcne: Boolean = false,
    val hasFatigue: Boolean = false,
    val hasExcessHair: Boolean = false,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "sakhi_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val text: String,
    val languageCode: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "checkup_requests")
data class CheckupRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val preferredSlot: String,
    val disguisedLabel: String = "Free Community Health / Vaccine Check-up",
    val areaOrVillage: String,
    val concernSummary: String,
    val status: String = "Scheduled (Discreet)",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "resource_orders")
data class ResourceOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val quantity: Int = 1,
    val shgCenter: String,
    val disguisedPackageLabel: String = "Plain Box: Household & Stationery Goods",
    val deliveryPoint: String,
    val status: String = "Preparing Plain Box",
    val createdAtMillis: Long = System.currentTimeMillis()
)

class SakhiTypeConverters {
    @TypeConverter
    fun fromFlowLevel(level: FlowLevel): String = level.name

    @TypeConverter
    fun toFlowLevel(value: String): FlowLevel =
        runCatching { FlowLevel.valueOf(value) }.getOrDefault(FlowLevel.MEDIUM)

    @TypeConverter
    fun fromPainLevel(level: PainLevel): String = level.name

    @TypeConverter
    fun toPainLevel(value: String): PainLevel =
        runCatching { PainLevel.valueOf(value) }.getOrDefault(PainLevel.MILD)
}
