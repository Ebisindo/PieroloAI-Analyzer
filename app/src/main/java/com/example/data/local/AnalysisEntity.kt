package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analyses")
data class AnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val pair: String,
    val timestampMillis: Long,
    val decision: String,
    val operatingMode: String,
    val includeM5Refinement: Boolean,
    val isSampleAi: Boolean,
    val executiveSummary: String,
    val d1Summary: String,
    val h4Summary: String,
    val h1Summary: String,
    val m15Summary: String,
    val positionPercent: Double?,
    val dealingZone: String?,
    val equilibrium: Double?,
    val riskRewardRatio: Double?,
    val dollarRisk: Double?,
    val estimatedLotSize: Double?,
    val rulesPassedCount: Int,
    val rulesTotalCount: Int
)
