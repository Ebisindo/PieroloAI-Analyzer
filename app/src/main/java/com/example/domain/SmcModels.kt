package com.example.domain

enum class Timeframe(
    val label: String,
    val role: String,
    val isCanonicalRequired: Boolean
) {
    D1("D1", "Higher-Timeframe Narrative & Context", true),
    H4("H4", "Intermediate Structure & Dealing Range", true),
    H1("H1", "Intraday Structure & Transition", true),
    M15("M15", "Execution Confirmation & Entry Refinement", true),
    M5("M5", "Optional Precision Entry Refinement", false)
}

enum class TradeDecision(val label: String) {
    BUY("BUY"),
    SELL("SELL"),
    WAIT("WAIT"),
    NO_TRADE("NO TRADE"),
    INSUFFICIENT_EVIDENCE("INSUFFICIENT EVIDENCE")
}

enum class MarketBias(val label: String) {
    BULLISH("Bullish"),
    BEARISH("Bearish"),
    NEUTRAL("Neutral / Unclear")
}

enum class DealingZone(val label: String) {
    DEEP_PREMIUM("Deep Premium (79%–100%)"),
    PREMIUM("Premium (>50%+Tol – 79%)"),
    EQUILIBRIUM("Equilibrium (~50%)"),
    DISCOUNT("Discount (21% – <50%-Tol)"),
    DEEP_DISCOUNT("Deep Discount (0%–21%)"),
    OUT_OF_RANGE("Out of Dealing Range")
}

enum class StructureConfirmation(val label: String) {
    HIGHER_LOW("Higher Low (HL) Confirmed"),
    LOWER_HIGH("Lower High (LH) Confirmed"),
    BOS_BULLISH("Bullish Break of Structure (BOS)"),
    BOS_BEARISH("Bearish Break of Structure (BOS)"),
    CHOCH_BULLISH("Bullish Change of Character (CHoCH)"),
    CHOCH_BEARISH("Bearish Change of Character (CHoCH)"),
    MSS_BULLISH("Bullish Market Structure Shift (MSS)"),
    MSS_BEARISH("Bearish Market Structure Shift (MSS)"),
    UNCONFIRMED("No Valid Confirmation")
}

enum class AccountOperatingMode(val label: String, val description: String) {
    ANALYSIS_ONLY(
        "ANALYSIS_ONLY",
        "Default safe mode: evidence analysis & risk simulation only. Automated order submission disabled."
    ),
    DEMO_AUTOMATION(
        "DEMO_AUTOMATION",
        "Requires verified broker bridge & explicit authorization (not active in standalone mobile client)."
    ),
    LIVE_AUTOMATION(
        "LIVE_AUTOMATION",
        "Locked: requires legal compliance, security review, and separate account authorization."
    )
}

enum class SubscriptionTier(
    val label: String,
    val monthlyAllowance: String,
    val capabilities: String
) {
    FREE("FREE", "5 MTF Audits / day", "4-TF validation, deterministic P/D & R:R calculator"),
    PREMIUM("PREMIUM", "100 MTF Audits / day", "AI Vision chart extraction, POI tagging & multi-pair history"),
    GOLD("GOLD", "Unlimited Audits", "Priority Gemini vision, MT4/MT5 read-only & Risk Manager alerts")
}

data class RiskManagerPolicy(
    val operatingMode: AccountOperatingMode = AccountOperatingMode.ANALYSIS_ONLY,
    val minAccountEquityUsd: Double = 20.0,
    val maxRiskPerTradePercent: Double = 2.0,
    val maxDailyLossPercent: Double = 4.0,
    val maxDrawdownPercent: Double = 10.0,
    val minRiskRewardRatio: Double = 2.0,
    val maxOpenPositions: Int = 2,
    val equilibriumTolerancePercent: Double = 2.0
)

data class ChartInput(
    val timeframe: Timeframe,
    val uriString: String? = null,
    val fileName: String? = null,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val byteSize: Long = 0L,
    val mimeType: String? = null,
    val isValidated: Boolean = false,
    val validationNote: String = "No chart screenshot attached"
) {
    val hasValidChart: Boolean
        get() = uriString != null && isValidated
}

data class DealingRangeMetrics(
    val rangeHigh: Double,
    val rangeLow: Double,
    val equilibrium: Double,
    val equilibriumTolerancePercent: Double,
    val premiumThreshold618: Double,
    val discountThreshold382: Double,
    val oteUpper79: Double,
    val oteLower21: Double,
    val currentPrice: Double,
    val positionPercent: Double,
    val zone: DealingZone
)

data class RiskRewardMetrics(
    val entryPrice: Double,
    val stopLoss: Double,
    val takeProfit: Double,
    val riskDistance: Double,
    val rewardDistance: Double,
    val riskRewardRatio: Double,
    val accountBalance: Double,
    val riskPercent: Double,
    val dollarRisk: Double,
    val potentialProfit: Double,
    val effectiveDollarRisk: Double,
    val effectiveRiskPercent: Double,
    val effectivePotentialProfit: Double,
    val minLotExceedsRiskCap: Boolean,
    val pipRisk: Double,
    val unitLabel: String,
    val estimatedLotSize: Double,
    val lotDecimals: Int,
    val minLotSize: Double,
    val impliedDirection: MarketBias,
    val withinPolicyRiskCap: Boolean,
    val withinPolicyRrFloor: Boolean
)

data class TimeframeInterpretation(
    val timeframe: Timeframe,
    val instrument: String,
    val sourceArtifact: String,
    val bias: MarketBias,
    val observedStructure: String,
    val liquidityObservation: String,
    val poiObservation: String,
    val confirmation: StructureConfirmation,
    val confidencePercent: Int,
    val conflictingEvidence: String,
    val uncertaintyNote: String,
    val evidenceSufficient: Boolean
)

data class ExecutionRuleAudit(
    val ruleName: String,
    val passed: Boolean,
    val detail: String
)

data class AnalysisReport(
    val id: Long = 0L,
    val pair: String,
    val timestampMillis: Long,
    val decision: TradeDecision,
    val operatingMode: AccountOperatingMode,
    val includeM5Refinement: Boolean,
    val isSampleAi: Boolean,
    val aiNotice: String,
    val executiveSummary: String,
    val timeframeInterpretations: List<TimeframeInterpretation>,
    val dealingRange: DealingRangeMetrics?,
    val riskReward: RiskRewardMetrics?,
    val ruleAudits: List<ExecutionRuleAudit>
)
