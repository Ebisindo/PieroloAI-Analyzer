package com.example.data.local

import com.example.domain.AnalysisReport
import com.example.domain.Timeframe
import kotlinx.coroutines.flow.Flow

class AnalysisHistoryRepository(private val dao: AnalysisDao) {
    val history: Flow<List<AnalysisEntity>> = dao.observeAll()

    suspend fun saveReport(report: AnalysisReport): Long {
        val d1 = report.timeframeInterpretations.firstOrNull { it.timeframe == Timeframe.D1 }
        val h4 = report.timeframeInterpretations.firstOrNull { it.timeframe == Timeframe.H4 }
        val h1 = report.timeframeInterpretations.firstOrNull { it.timeframe == Timeframe.H1 }
        val m15 = report.timeframeInterpretations.firstOrNull { it.timeframe == Timeframe.M15 }

        val entity = AnalysisEntity(
            pair = report.pair,
            timestampMillis = report.timestampMillis,
            decision = report.decision.name,
            operatingMode = report.operatingMode.label,
            includeM5Refinement = report.includeM5Refinement,
            isSampleAi = report.isSampleAi,
            executiveSummary = report.executiveSummary,
            d1Summary = d1?.let { "${it.bias.label} (${it.confidencePercent}%) — ${it.observedStructure}" } ?: "N/A",
            h4Summary = h4?.let { "${it.bias.label} (${it.confidencePercent}%) — ${it.observedStructure}" } ?: "N/A",
            h1Summary = h1?.let { "${it.bias.label} (${it.confidencePercent}%) — ${it.observedStructure}" } ?: "N/A",
            m15Summary = m15?.let { "${it.confirmation.label} (${it.confidencePercent}%) — ${it.observedStructure}" } ?: "N/A",
            positionPercent = report.dealingRange?.positionPercent,
            dealingZone = report.dealingRange?.zone?.label,
            equilibrium = report.dealingRange?.equilibrium,
            riskRewardRatio = report.riskReward?.riskRewardRatio,
            dollarRisk = report.riskReward?.dollarRisk,
            estimatedLotSize = report.riskReward?.estimatedLotSize,
            rulesPassedCount = report.ruleAudits.count { it.passed },
            rulesTotalCount = report.ruleAudits.size
        )
        return dao.insert(entity)
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.deleteAll()
}
