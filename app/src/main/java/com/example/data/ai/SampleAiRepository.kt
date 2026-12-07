package com.example.data.ai

import com.example.domain.ChartInput
import com.example.domain.DealingRangeMetrics
import com.example.domain.DealingZone
import com.example.domain.MarketBias
import com.example.domain.StructureConfirmation
import com.example.domain.Timeframe
import com.example.domain.TimeframeInterpretation
import kotlinx.coroutines.delay

/**
 * Placeholder AI interpretation adapter used when Firebase AI Logic is not enabled.
 * Produces clearly labeled sample interpretations with independent per-timeframe
 * provenance and explicit uncertainty reporting, without fabricating prices.
 */
class SampleAiRepository : AiRepository {

    override val isSampleMode: Boolean = true

    override suspend fun interpretCharts(
        pair: String,
        charts: List<ChartInput>,
        dealingRange: DealingRangeMetrics?
    ): AiInterpretationResult {
        delay(500L)

        val allChartsPresent = charts.isNotEmpty() && charts.all { it.hasValidChart }

        val sampleBias = when {
            !allChartsPresent || dealingRange == null -> MarketBias.NEUTRAL
            dealingRange.zone == DealingZone.DISCOUNT || dealingRange.zone == DealingZone.DEEP_DISCOUNT ->
                MarketBias.BULLISH
            dealingRange.zone == DealingZone.PREMIUM || dealingRange.zone == DealingZone.DEEP_PREMIUM ->
                MarketBias.BEARISH
            else -> MarketBias.NEUTRAL
        }

        val interpretations = charts.map { chart ->
            if (!chart.hasValidChart) {
                TimeframeInterpretation(
                    timeframe = chart.timeframe,
                    instrument = pair,
                    sourceArtifact = chart.fileName ?: "Unattached (${chart.timeframe.label})",
                    bias = MarketBias.NEUTRAL,
                    observedStructure = "${chart.timeframe.label} chart screenshot is missing or failed validation.",
                    liquidityObservation = "No liquidity pools can be verified without a validated ${chart.timeframe.label} image.",
                    poiObservation = "No Points of Interest (FVG / Order Block) extracted.",
                    confirmation = StructureConfirmation.UNCONFIRMED,
                    confidencePercent = 0,
                    conflictingEvidence = "Missing ${chart.timeframe.label} evidence invalidates multi-timeframe confluence.",
                    uncertaintyNote = "Cannot confirm swing points, BOS/CHoCH, or liquidity sweeps on ${chart.timeframe.label}.",
                    evidenceSufficient = false
                )
            } else {
                val (structure, liquidity, poi, confirmation) = when (chart.timeframe) {
                    Timeframe.D1 -> Quad(
                        "[Sample AI] D1 (${chart.widthPx}×${chart.heightPx} px) reflects ${sampleBias.label} macro narrative.",
                        "[Sample AI] External D1 BSL/SSL pools awaiting live Gemini vision coordinate extraction.",
                        "[Sample AI] Primary D1 Order Block / FVG region anchored to user-supplied dealing range.",
                        when (sampleBias) {
                            MarketBias.BULLISH -> StructureConfirmation.BOS_BULLISH
                            MarketBias.BEARISH -> StructureConfirmation.BOS_BEARISH
                            MarketBias.NEUTRAL -> StructureConfirmation.UNCONFIRMED
                        }
                    )
                    Timeframe.H4 -> Quad(
                        "[Sample AI] H4 (${chart.widthPx}×${chart.heightPx} px) shows ${sampleBias.label} intermediate leg.",
                        "[Sample AI] H4 internal equal highs/lows check requires Firebase AI Logic vision.",
                        "[Sample AI] H4 Breaker / Mitigation zone candidate pending live candle inspection.",
                        when (sampleBias) {
                            MarketBias.BULLISH -> StructureConfirmation.BOS_BULLISH
                            MarketBias.BEARISH -> StructureConfirmation.BOS_BEARISH
                            MarketBias.NEUTRAL -> StructureConfirmation.UNCONFIRMED
                        }
                    )
                    Timeframe.H1 -> Quad(
                        "[Sample AI] H1 (${chart.widthPx}×${chart.heightPx} px) tracks intraday transition in ${sampleBias.label} context.",
                        "[Sample AI] Previous session high/low liquidity interaction pending live vision read.",
                        "[Sample AI] Intraday H1 FVG / Rejection Block requires live chart extraction.",
                        when (sampleBias) {
                            MarketBias.BULLISH -> StructureConfirmation.CHOCH_BULLISH
                            MarketBias.BEARISH -> StructureConfirmation.CHOCH_BEARISH
                            MarketBias.NEUTRAL -> StructureConfirmation.UNCONFIRMED
                        }
                    )
                    Timeframe.M15 -> Quad(
                        "[Sample AI] M15 (${chart.widthPx}×${chart.heightPx} px) mirrors ${sampleBias.label} entry context.",
                        "[Sample AI] M15 inducement sweep cannot be verified without live Gemini vision.",
                        "[Sample AI] M15 execution Order Block pending real candlestick confirmation.",
                        when (sampleBias) {
                            MarketBias.BULLISH -> StructureConfirmation.HIGHER_LOW
                            MarketBias.BEARISH -> StructureConfirmation.LOWER_HIGH
                            MarketBias.NEUTRAL -> StructureConfirmation.UNCONFIRMED
                        }
                    )
                    Timeframe.M5 -> Quad(
                        "[Sample AI] M5 (${chart.widthPx}×${chart.heightPx} px) precision refinement attached.",
                        "[Sample AI] Micro session liquidity sweep awaiting live vision inspection.",
                        "[Sample AI] M5 micro FVG refinement zone.",
                        when (sampleBias) {
                            MarketBias.BULLISH -> StructureConfirmation.MSS_BULLISH
                            MarketBias.BEARISH -> StructureConfirmation.MSS_BEARISH
                            MarketBias.NEUTRAL -> StructureConfirmation.UNCONFIRMED
                        }
                    )
                }

                TimeframeInterpretation(
                    timeframe = chart.timeframe,
                    instrument = pair,
                    sourceArtifact = chart.fileName ?: "${chart.timeframe.label}_chart",
                    bias = sampleBias,
                    observedStructure = structure,
                    liquidityObservation = liquidity,
                    poiObservation = poi,
                    confirmation = confirmation,
                    confidencePercent = if (sampleBias == MarketBias.NEUTRAL) 35 else 62,
                    conflictingEvidence = if (sampleBias == MarketBias.NEUTRAL) {
                        "Dealing range is neutral or unspecified; directional bias remains unconfirmed."
                    } else {
                        "Sample AI mode cannot inspect actual candlestick wicks or counter-trend liquidity sweeps."
                    },
                    uncertaintyNote = "Placeholder interpretation active: connect Firebase AI Logic for real visual extraction.",
                    evidenceSufficient = true
                )
            }
        }

        val summary = if (!allChartsPresent) {
            "Sample AI Mode ($pair): Incomplete timeframe deck. Canonical D1/H4/H1/M15 rules enforce INSUFFICIENT EVIDENCE until all required screenshots validate."
        } else {
            "Sample AI Mode ($pair): Placeholder ${charts.joinToString("/") { it.timeframe.label }} interpretation paired with deterministic dealing-range and Risk Manager calculations. Enable Firebase to run live Gemini chart vision."
        }

        return AiInterpretationResult(
            interpretations = interpretations,
            executiveSummary = summary,
            isSampleAi = true,
            noticeText = "AI features require Firebase. Interpretations below are clearly labeled sample outputs paired with deterministic math and Risk Manager rules."
        )
    }

    private data class Quad(
        val structure: String,
        val liquidity: String,
        val poi: String,
        val confirmation: StructureConfirmation
    )
}
