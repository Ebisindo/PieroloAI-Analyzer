package com.example.data.ai

import com.example.domain.ChartInput
import com.example.domain.DealingRangeMetrics
import com.example.domain.TimeframeInterpretation

data class AiInterpretationResult(
    val interpretations: List<TimeframeInterpretation>,
    val executiveSummary: String,
    val isSampleAi: Boolean,
    val noticeText: String
)

interface AiRepository {
    val isSampleMode: Boolean

    suspend fun interpretCharts(
        pair: String,
        charts: List<ChartInput>,
        dealingRange: DealingRangeMetrics?
    ): AiInterpretationResult
}
