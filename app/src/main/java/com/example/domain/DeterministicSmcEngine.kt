package com.example.domain

import kotlin.math.abs

object DeterministicSmcEngine {

    const val MIN_ACCOUNT_EQUITY_USD: Double = 20.0

    fun computeDealingRange(
        rangeHigh: Double?,
        rangeLow: Double?,
        currentPrice: Double?,
        equilibriumTolerancePercent: Double = 2.0
    ): DealingRangeMetrics? {
        if (rangeHigh == null || rangeLow == null || currentPrice == null) return null
        if (rangeHigh <= 0.0 || rangeLow <= 0.0 || currentPrice <= 0.0) return null
        if (rangeHigh <= rangeLow) return null

        val tol = equilibriumTolerancePercent.coerceIn(0.0, 10.0)
        val span = rangeHigh - rangeLow
        val equilibrium = (rangeHigh + rangeLow) / 2.0
        val positionPercent = ((currentPrice - rangeLow) / span) * 100.0
        val premium618 = rangeLow + span * 0.618
        val discount382 = rangeLow + span * 0.382
        val oteUpper79 = rangeLow + span * 0.79
        val oteLower21 = rangeLow + span * 0.21

        val eqUpper = 50.0 + tol
        val eqLower = 50.0 - tol

        val zone = when {
            positionPercent < 0.0 || positionPercent > 100.0 -> DealingZone.OUT_OF_RANGE
            positionPercent >= 79.0 -> DealingZone.DEEP_PREMIUM
            positionPercent > eqUpper -> DealingZone.PREMIUM
            positionPercent >= eqLower -> DealingZone.EQUILIBRIUM
            positionPercent > 21.0 -> DealingZone.DISCOUNT
            else -> DealingZone.DEEP_DISCOUNT
        }

        return DealingRangeMetrics(
            rangeHigh = rangeHigh,
            rangeLow = rangeLow,
            equilibrium = equilibrium,
            equilibriumTolerancePercent = tol,
            premiumThreshold618 = premium618,
            discountThreshold382 = discount382,
            oteUpper79 = oteUpper79,
            oteLower21 = oteLower21,
            currentPrice = currentPrice,
            positionPercent = positionPercent,
            zone = zone
        )
    }

    fun computeRiskReward(
        pair: String,
        entryPrice: Double?,
        stopLoss: Double?,
        takeProfit: Double?,
        accountBalance: Double?,
        riskPercent: Double?,
        policy: RiskManagerPolicy = RiskManagerPolicy()
    ): RiskRewardMetrics? {
        if (entryPrice == null || stopLoss == null || takeProfit == null) return null
        if (entryPrice <= 0.0 || stopLoss <= 0.0 || takeProfit <= 0.0) return null

        val minEquity = policy.minAccountEquityUsd.coerceAtLeast(MIN_ACCOUNT_EQUITY_USD)
        if (accountBalance == null || accountBalance.isNaN() || accountBalance.isInfinite() || accountBalance < minEquity) {
            return null
        }

        val balance = accountBalance
        val riskPct = (riskPercent ?: 1.0).coerceIn(0.1, 25.0)

        val riskDistance = abs(entryPrice - stopLoss)
        if (riskDistance <= 0.0) return null

        val isLongGeometry = takeProfit > entryPrice && stopLoss < entryPrice
        val isShortGeometry = takeProfit < entryPrice && stopLoss > entryPrice
        if (!isLongGeometry && !isShortGeometry) return null

        val rewardDistance = abs(takeProfit - entryPrice)
        val ratio = rewardDistance / riskDistance

        val spec = InstrumentCatalog.resolve(pair)
        val upperPair = pair.uppercase()
        val pipSize = spec?.pipOrPointSize ?: when {
            "JPY" in upperPair -> 0.01
            "XAU" in upperPair || "GOLD" in upperPair -> 0.1
            "V75" in upperPair || "V100" in upperPair || "V50" in upperPair ||
                "V25" in upperPair || "V10" in upperPair ||
                "BOOM" in upperPair || "CRASH" in upperPair ||
                "JUMP" in upperPair || "STEP" in upperPair -> 1.0
            "US30" in upperPair || "NAS" in upperPair || "SPX" in upperPair -> 1.0
            else -> 0.0001
        }
        val valuePerUnitPerLot = spec?.dollarPerUnitPerLot ?: when {
            "JPY" in upperPair -> 9.1
            "XAU" in upperPair || "GOLD" in upperPair -> 10.0
            "STEP" in upperPair -> 10.0
            "V75" in upperPair || "V100" in upperPair || "V50" in upperPair ||
                "V25" in upperPair || "V10" in upperPair ||
                "BOOM" in upperPair || "CRASH" in upperPair ||
                "JUMP" in upperPair -> 1.0
            "US30" in upperPair || "NAS" in upperPair || "SPX" in upperPair -> 1.0
            else -> 10.0
        }
        val unitLabel = spec?.unitLabel ?: if (pipSize >= 1.0) "pts" else "pips"
        val minLot = spec?.minLotSize ?: 0.01
        val lotStep = spec?.lotStep ?: 0.01
        val lotDecimals = spec?.lotDecimals ?: 2

        val pipRisk = riskDistance / pipSize
        val dollarRisk = balance * (riskPct / 100.0)
        val potentialProfit = dollarRisk * ratio
        val rawLotSize = if (pipRisk > 0.0) dollarRisk / (pipRisk * valuePerUnitPerLot) else 0.0
        val steppedLots = kotlin.math.floor((rawLotSize + 1e-12) / lotStep) * lotStep
        val estimatedLotSize = steppedLots.coerceAtLeast(minLot)

        val effectiveDollarRisk = estimatedLotSize * pipRisk * valuePerUnitPerLot
        val effectiveRiskPercent = (effectiveDollarRisk / balance) * 100.0
        val effectivePotentialProfit = effectiveDollarRisk * ratio
        val minLotExceedsRiskCap = steppedLots < minLot && (
            effectiveRiskPercent > policy.maxRiskPerTradePercent ||
                effectiveRiskPercent > policy.maxDailyLossPercent ||
                effectiveDollarRisk > balance
            )
        val withinPolicyRiskCap = riskPct <= policy.maxRiskPerTradePercent &&
            riskPct <= policy.maxDailyLossPercent &&
            effectiveRiskPercent <= policy.maxRiskPerTradePercent &&
            effectiveRiskPercent <= policy.maxDailyLossPercent &&
            effectiveDollarRisk <= balance

        return RiskRewardMetrics(
            entryPrice = entryPrice,
            stopLoss = stopLoss,
            takeProfit = takeProfit,
            riskDistance = riskDistance,
            rewardDistance = rewardDistance,
            riskRewardRatio = ratio,
            accountBalance = balance,
            riskPercent = riskPct,
            dollarRisk = dollarRisk,
            potentialProfit = potentialProfit,
            effectiveDollarRisk = effectiveDollarRisk,
            effectiveRiskPercent = effectiveRiskPercent,
            effectivePotentialProfit = effectivePotentialProfit,
            minLotExceedsRiskCap = minLotExceedsRiskCap,
            pipRisk = pipRisk,
            unitLabel = unitLabel,
            estimatedLotSize = estimatedLotSize,
            lotDecimals = lotDecimals,
            minLotSize = minLot,
            impliedDirection = if (isLongGeometry) MarketBias.BULLISH else MarketBias.BEARISH,
            withinPolicyRiskCap = withinPolicyRiskCap,
            withinPolicyRrFloor = ratio >= policy.minRiskRewardRatio
        )
    }

    fun evaluateExecutionRules(
        charts: List<ChartInput>,
        interpretations: List<TimeframeInterpretation>,
        dealingRange: DealingRangeMetrics?,
        riskReward: RiskRewardMetrics?,
        includeM5Refinement: Boolean = false,
        policy: RiskManagerPolicy = RiskManagerPolicy(),
        accountEquityUsd: Double? = riskReward?.accountBalance
    ): Pair<TradeDecision, List<ExecutionRuleAudit>> {
        val audits = mutableListOf<ExecutionRuleAudit>()

        val requiredTimeframes = if (includeM5Refinement) {
            listOf(Timeframe.D1, Timeframe.H4, Timeframe.H1, Timeframe.M15, Timeframe.M5)
        } else {
            listOf(Timeframe.D1, Timeframe.H4, Timeframe.H1, Timeframe.M15)
        }

        val requiredCharts = requiredTimeframes.mapNotNull { tf -> charts.firstOrNull { it.timeframe == tf } }
        val validRequiredCount = requiredCharts.count { it.hasValidChart }
        val allRequiredChartsValid = requiredCharts.size == requiredTimeframes.size &&
            validRequiredCount == requiredTimeframes.size

        audits += ExecutionRuleAudit(
            ruleName = "Canonical ${requiredTimeframes.joinToString("/")} Evidence Deck",
            passed = allRequiredChartsValid,
            detail = if (allRequiredChartsValid) {
                "All ${requiredTimeframes.size} independent timeframe screenshots passed untrusted input validation."
            } else {
                "$validRequiredCount/${requiredTimeframes.size} required screenshots validated (H1 is mandatory in the 4-TF contract)."
            }
        )

        val requiredInterps = requiredTimeframes.mapNotNull { tf ->
            interpretations.firstOrNull { it.timeframe == tf }
        }
        val evidenceSufficient = requiredInterps.size == requiredTimeframes.size &&
            requiredInterps.all { it.evidenceSufficient }

        audits += ExecutionRuleAudit(
            ruleName = "Independent Provenance & Evidence Quality",
            passed = evidenceSufficient,
            detail = if (evidenceSufficient) {
                "Each timeframe holds independent swings, liquidity observations, and POIs."
            } else {
                "Incomplete or unverified evidence in one or more required timeframes."
            }
        )

        val d1 = interpretations.firstOrNull { it.timeframe == Timeframe.D1 }
        val h4 = interpretations.firstOrNull { it.timeframe == Timeframe.H4 }
        val h1 = interpretations.firstOrNull { it.timeframe == Timeframe.H1 }
        val m15 = interpretations.firstOrNull { it.timeframe == Timeframe.M15 }
        val m5 = interpretations.firstOrNull { it.timeframe == Timeframe.M5 }

        val htfAligned = d1 != null && h4 != null &&
            d1.bias != MarketBias.NEUTRAL &&
            d1.bias == h4.bias
        audits += ExecutionRuleAudit(
            ruleName = "D1 + H4 Higher-Timeframe Narrative",
            passed = htfAligned,
            detail = if (htfAligned) {
                "D1 (${d1.bias.label}) and H4 (${h4.bias.label}) align directionally."
            } else {
                "D1 (${d1?.bias?.label ?: "N/A"}) and H4 (${h4?.bias?.label ?: "N/A"}) lack clear HTF alignment."
            }
        )

        val targetBias = if (htfAligned) d1.bias else MarketBias.NEUTRAL

        val h1Aligned = h1 != null && targetBias != MarketBias.NEUTRAL && h1.bias == targetBias
        audits += ExecutionRuleAudit(
            ruleName = "H1 Intraday Structure Transition",
            passed = h1Aligned,
            detail = if (h1Aligned) {
                "H1 (${h1.bias.label}, ${h1.confirmation.label}) bridges H4 range to M15 execution."
            } else {
                "H1 (${h1?.bias?.label ?: "N/A"}) has not confirmed intraday alignment with ${targetBias.label}."
            }
        )

        val pdAligned = when {
            dealingRange == null -> false
            targetBias == MarketBias.BULLISH ->
                dealingRange.zone == DealingZone.DISCOUNT || dealingRange.zone == DealingZone.DEEP_DISCOUNT
            targetBias == MarketBias.BEARISH ->
                dealingRange.zone == DealingZone.PREMIUM || dealingRange.zone == DealingZone.DEEP_PREMIUM
            else -> false
        }
        audits += ExecutionRuleAudit(
            ruleName = "Premium / Discount Discipline (Non-Signal Gate)",
            passed = pdAligned,
            detail = when {
                dealingRange == null ->
                    "Supply Dealing Range High, Low, and Current Price to validate Premium/Discount."
                pdAligned ->
                    "Price at ${"%.1f".format(dealingRange.positionPercent)}% (${dealingRange.zone.label}) supports ${targetBias.label} value."
                else ->
                    "Price at ${"%.1f".format(dealingRange.positionPercent)}% (${dealingRange.zone.label}) fails ${targetBias.label} P/D discipline."
            }
        )

        val ltfConfirmed = when (targetBias) {
            MarketBias.BULLISH -> m15?.confirmation in setOf(
                StructureConfirmation.HIGHER_LOW,
                StructureConfirmation.BOS_BULLISH,
                StructureConfirmation.CHOCH_BULLISH,
                StructureConfirmation.MSS_BULLISH
            )
            MarketBias.BEARISH -> m15?.confirmation in setOf(
                StructureConfirmation.LOWER_HIGH,
                StructureConfirmation.BOS_BEARISH,
                StructureConfirmation.CHOCH_BEARISH,
                StructureConfirmation.MSS_BEARISH
            )
            MarketBias.NEUTRAL -> false
        } && (!includeM5Refinement || (m5 != null && m5.bias == targetBias && m5.evidenceSufficient))

        audits += ExecutionRuleAudit(
            ruleName = if (includeM5Refinement) "M15 + M5 Confirmation (LH / HL / MSS)" else "M15 Execution Confirmation (LH / HL / MSS)",
            passed = ltfConfirmed,
            detail = if (ltfConfirmed) {
                "M15 ${m15?.confirmation?.label} confirms lower-timeframe execution."
            } else {
                "Discount/Premium alone is not a signal — awaiting verified ${if (targetBias == MarketBias.BEARISH) "Lower High" else "Higher Low"} / MSS confirmation."
            }
        )

        val minEquity = policy.minAccountEquityUsd.coerceAtLeast(MIN_ACCOUNT_EQUITY_USD)
        val equityApproved = accountEquityUsd != null &&
            !accountEquityUsd.isNaN() &&
            !accountEquityUsd.isInfinite() &&
            accountEquityUsd >= minEquity

        audits += ExecutionRuleAudit(
            ruleName = "Minimum Account Equity (\$${"%.0f".format(minEquity)})",
            passed = equityApproved,
            detail = when {
                accountEquityUsd == null || accountEquityUsd.isNaN() || accountEquityUsd.isInfinite() ->
                    "Available Account Equity ($) must be at least \$${"%.2f".format(minEquity)}."
                !equityApproved ->
                    "Account Equity \$${"%.2f".format(accountEquityUsd)} is below the \$${"%.2f".format(minEquity)} minimum requirement."
                else ->
                    "Account Equity \$${"%.2f".format(accountEquityUsd)} meets the \$${"%.2f".format(minEquity)} minimum floor."
            }
        )

        val riskApproved = equityApproved &&
            riskReward != null &&
            riskReward.impliedDirection == targetBias &&
            riskReward.withinPolicyRrFloor &&
            riskReward.withinPolicyRiskCap

        audits += ExecutionRuleAudit(
            ruleName = "Independent Risk Manager Boundary (${policy.operatingMode.label})",
            passed = riskApproved,
            detail = when {
                !equityApproved ->
                    "Minimum Account Equity of \$${"%.2f".format(minEquity)} is required before Risk Manager approval."
                riskReward == null ->
                    "Valid Entry, SL, and TP geometry required for Risk Manager approval."
                riskReward.impliedDirection != targetBias ->
                    "Order geometry (${riskReward.impliedDirection.label}) conflicts with HTF bias (${targetBias.label})."
                riskReward.minLotExceedsRiskCap ->
                    "Min lot (${riskReward.minLotSize}) forces ${"%.2f".format(riskReward.effectiveRiskPercent)}% (\$${"%.2f".format(riskReward.effectiveDollarRisk)}) risk on \$${"%.2f".format(riskReward.accountBalance)} equity, breaching ${"%.2f".format(policy.maxRiskPerTradePercent)}% cap."
                !riskReward.withinPolicyRiskCap ->
                    "Risk ${"%.2f".format(riskReward.riskPercent)}% exceeds Risk Manager cap (${"%.2f".format(policy.maxRiskPerTradePercent)}%)."
                !riskReward.withinPolicyRrFloor ->
                    "${"%.2f".format(riskReward.riskRewardRatio)}R is below minimum ${"%.2f".format(policy.minRiskRewardRatio)}R policy."
                else ->
                    "Risk Manager approved ${"%.2f".format(riskReward.riskRewardRatio)}R at ${"%.2f".format(riskReward.effectiveRiskPercent)}% effective risk (execution remains ${policy.operatingMode.label})."
            }
        )

        val decision = when {
            !allRequiredChartsValid || !evidenceSufficient -> TradeDecision.INSUFFICIENT_EVIDENCE
            !htfAligned -> TradeDecision.NO_TRADE
            !h1Aligned || !pdAligned || !ltfConfirmed || !riskApproved -> TradeDecision.WAIT
            targetBias == MarketBias.BULLISH -> TradeDecision.BUY
            targetBias == MarketBias.BEARISH -> TradeDecision.SELL
            else -> TradeDecision.NO_TRADE
        }

        return decision to audits
    }
}
