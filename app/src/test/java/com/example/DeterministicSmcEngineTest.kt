package com.example

import com.example.domain.ChartInput
import com.example.domain.DealingZone
import com.example.domain.DeterministicSmcEngine
import com.example.domain.MarketBias
import com.example.domain.RiskManagerPolicy
import com.example.domain.StructureConfirmation
import com.example.domain.Timeframe
import com.example.domain.TimeframeInterpretation
import com.example.domain.TradeDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeterministicSmcEngineTest {

    private fun validChart(tf: Timeframe) = ChartInput(
        timeframe = tf,
        uriString = "content://test/${tf.name.lowercase()}.png",
        fileName = "${tf.name}.png",
        widthPx = 1280,
        heightPx = 720,
        byteSize = 100_000L,
        mimeType = "image/png",
        isValidated = true,
        validationNote = "Validated 1280x720 px"
    )

    private fun interp(
        tf: Timeframe,
        bias: MarketBias,
        confirmation: StructureConfirmation,
        sufficient: Boolean = true
    ) = TimeframeInterpretation(
        timeframe = tf,
        instrument = "EURUSD",
        sourceArtifact = "${tf.name}.png",
        bias = bias,
        observedStructure = "Test",
        liquidityObservation = "Test",
        poiObservation = "Test",
        confirmation = confirmation,
        confidencePercent = 80,
        conflictingEvidence = "None",
        uncertaintyNote = "None",
        evidenceSufficient = sufficient
    )

    @Test
    fun `dealing range classifies discount equilibrium and premium with tolerance`() {
        val discount = DeterministicSmcEngine.computeDealingRange(1.1000, 1.0000, 1.0250, 2.0)
        assertNotNull(discount)
        assertEquals(1.0500, discount!!.equilibrium, 0.00001)
        assertEquals(25.0, discount.positionPercent, 0.001)
        assertEquals(DealingZone.DISCOUNT, discount.zone)

        val eq = DeterministicSmcEngine.computeDealingRange(1.1000, 1.0000, 1.0510, 2.0)
        assertEquals(DealingZone.EQUILIBRIUM, eq!!.zone)

        val deepPremium = DeterministicSmcEngine.computeDealingRange(1.1000, 1.0000, 1.0850, 2.0)
        assertEquals(DealingZone.DEEP_PREMIUM, deepPremium!!.zone)

        assertNull(DeterministicSmcEngine.computeDealingRange(1.0000, 1.1000, 1.0500))
    }

    @Test
    fun `missing H1 forces INSUFFICIENT_EVIDENCE in canonical 4TF contract`() {
        val charts = listOf(validChart(Timeframe.D1), validChart(Timeframe.H4), validChart(Timeframe.M15))
        val interps = listOf(
            interp(Timeframe.D1, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H4, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.M15, MarketBias.BULLISH, StructureConfirmation.HIGHER_LOW)
        )
        val range = DeterministicSmcEngine.computeDealingRange(1.1000, 1.0000, 1.0250)
        val rr = DeterministicSmcEngine.computeRiskReward("EURUSD", 1.0250, 1.0200, 1.0450, 10000.0, 1.0)

        val (decision, _) = DeterministicSmcEngine.evaluateExecutionRules(charts, interps, range, rr)
        assertEquals(TradeDecision.INSUFFICIENT_EVIDENCE, decision)
    }

    @Test
    fun `discount alone without M15 HL confirmation returns WAIT`() {
        val charts = listOf(
            validChart(Timeframe.D1),
            validChart(Timeframe.H4),
            validChart(Timeframe.H1),
            validChart(Timeframe.M15)
        )
        val interps = listOf(
            interp(Timeframe.D1, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H4, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H1, MarketBias.BULLISH, StructureConfirmation.CHOCH_BULLISH),
            interp(Timeframe.M15, MarketBias.BULLISH, StructureConfirmation.UNCONFIRMED)
        )
        val range = DeterministicSmcEngine.computeDealingRange(1.1000, 1.0000, 1.0250)
        val rr = DeterministicSmcEngine.computeRiskReward("EURUSD", 1.0250, 1.0200, 1.0450, 10000.0, 1.0)

        val (decision, _) = DeterministicSmcEngine.evaluateExecutionRules(charts, interps, range, rr)
        assertEquals(TradeDecision.WAIT, decision)
    }

    @Test
    fun `aligned 4TF bullish setup with approved Risk Manager returns BUY`() {
        val charts = listOf(
            validChart(Timeframe.D1),
            validChart(Timeframe.H4),
            validChart(Timeframe.H1),
            validChart(Timeframe.M15)
        )
        val interps = listOf(
            interp(Timeframe.D1, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H4, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H1, MarketBias.BULLISH, StructureConfirmation.CHOCH_BULLISH),
            interp(Timeframe.M15, MarketBias.BULLISH, StructureConfirmation.HIGHER_LOW)
        )
        val range = DeterministicSmcEngine.computeDealingRange(1.1000, 1.0000, 1.0250)
        val policy = RiskManagerPolicy(maxRiskPerTradePercent = 2.0, minRiskRewardRatio = 2.0)
        val rr = DeterministicSmcEngine.computeRiskReward("EURUSD", 1.0250, 1.0200, 1.0400, 10000.0, 1.0, policy)

        assertNotNull(rr)
        assertTrue(rr!!.withinPolicyRiskCap)
        assertTrue(rr.withinPolicyRrFloor)

        val (decision, audits) = DeterministicSmcEngine.evaluateExecutionRules(
            charts, interps, range, rr, includeM5Refinement = false, policy = policy
        )
        assertEquals(TradeDecision.BUY, decision)
        assertTrue(audits.all { it.passed })
    }

    @Test
    fun `risk above Risk Manager policy cap blocks execution with WAIT`() {
        val charts = listOf(
            validChart(Timeframe.D1),
            validChart(Timeframe.H4),
            validChart(Timeframe.H1),
            validChart(Timeframe.M15)
        )
        val interps = listOf(
            interp(Timeframe.D1, MarketBias.BEARISH, StructureConfirmation.BOS_BEARISH),
            interp(Timeframe.H4, MarketBias.BEARISH, StructureConfirmation.BOS_BEARISH),
            interp(Timeframe.H1, MarketBias.BEARISH, StructureConfirmation.CHOCH_BEARISH),
            interp(Timeframe.M15, MarketBias.BEARISH, StructureConfirmation.LOWER_HIGH)
        )
        val range = DeterministicSmcEngine.computeDealingRange(1.1000, 1.0000, 1.0780)
        val policy = RiskManagerPolicy(maxRiskPerTradePercent = 1.5, minRiskRewardRatio = 2.0)
        val rr = DeterministicSmcEngine.computeRiskReward("EURUSD", 1.0780, 1.0850, 1.0500, 10000.0, 3.0, policy)

        assertNotNull(rr)
        assertFalse(rr!!.withinPolicyRiskCap)

        val (decision, _) = DeterministicSmcEngine.evaluateExecutionRules(
            charts, interps, range, rr, includeM5Refinement = false, policy = policy
        )
        assertEquals(TradeDecision.WAIT, decision)
    }

    @Test
    fun `deriv volatility 75 and step index calculate point risk and micro lots accurately`() {
        val v75Spec = com.example.domain.InstrumentCatalog.resolve("Volatility 75")
        assertNotNull(v75Spec)
        assertEquals("V75", v75Spec!!.symbol)

        // $10,000 balance, 1% risk = $100 risk. SL = 2,000 pts -> $100 / 2000 = 0.050 lots
        val v75Rr = DeterministicSmcEngine.computeRiskReward(
            pair = "V75",
            entryPrice = 230_000.0,
            stopLoss = 228_000.0,
            takeProfit = 236_000.0,
            accountBalance = 10_000.0,
            riskPercent = 1.0
        )
        assertNotNull(v75Rr)
        assertEquals(3.0, v75Rr!!.riskRewardRatio, 0.001)
        assertEquals(2000.0, v75Rr.pipRisk, 0.001)
        assertEquals(0.050, v75Rr.estimatedLotSize, 0.0001)
        assertEquals("pts", v75Rr.unitLabel)
        assertEquals(3, v75Rr.lotDecimals)

        // Step Index: $10/pt per 1.0 lot. SL = 20 pts, $100 risk -> 100 / (20 * 10) = 0.50 lots
        val stepRr = DeterministicSmcEngine.computeRiskReward(
            pair = "STEPINDEX",
            entryPrice = 8300.0,
            stopLoss = 8280.0,
            takeProfit = 8360.0,
            accountBalance = 10_000.0,
            riskPercent = 1.0
        )
        assertNotNull(stepRr)
        assertEquals(0.50, stepRr!!.estimatedLotSize, 0.001)
    }

    @Test
    fun `broker referral validator enforces HTTPS and deriv allowlist`() {
        val validTrack = com.example.domain.BrokerReferralValidator.validateDerivReferralLink(
            "https://track.deriv.com/_pierolo_ib/?t=IB2026"
        )
        assertTrue(validTrack is com.example.domain.ReferralValidationResult.Valid)
        assertEquals(
            "IB2026",
            (validTrack as com.example.domain.ReferralValidationResult.Valid).extractedIbCode
        )

        val validRoot = com.example.domain.BrokerReferralValidator.validateDerivReferralLink(
            "https://deriv.com/signup?aff=PARTNER99"
        )
        assertTrue(validRoot is com.example.domain.ReferralValidationResult.Valid)

        val nonHttps = com.example.domain.BrokerReferralValidator.validateDerivReferralLink(
            "http://track.deriv.com/_pierolo"
        )
        assertTrue(nonHttps is com.example.domain.ReferralValidationResult.Invalid)

        val untrustedHost = com.example.domain.BrokerReferralValidator.validateDerivReferralLink(
            "https://evil-deriv.com/signup"
        )
        assertTrue(untrustedHost is com.example.domain.ReferralValidationResult.Invalid)

        val userInfoConfusion = com.example.domain.BrokerReferralValidator.validateDerivReferralLink(
            "https://deriv.com@evil.com/signup"
        )
        assertTrue(userInfoConfusion is com.example.domain.ReferralValidationResult.Invalid)
    }

    @Test
    fun `account equity below 20 dollars fails computeRiskReward and Risk Manager audit`() {
        val belowMin = DeterministicSmcEngine.computeRiskReward(
            pair = "V75",
            entryPrice = 230_000.0,
            stopLoss = 229_800.0,
            takeProfit = 230_600.0,
            accountBalance = 19.99,
            riskPercent = 1.0
        )
        assertNull(belowMin)

        val charts = listOf(
            validChart(Timeframe.D1),
            validChart(Timeframe.H4),
            validChart(Timeframe.H1),
            validChart(Timeframe.M15)
        )
        val interps = listOf(
            interp(Timeframe.D1, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H4, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H1, MarketBias.BULLISH, StructureConfirmation.CHOCH_BULLISH),
            interp(Timeframe.M15, MarketBias.BULLISH, StructureConfirmation.HIGHER_LOW)
        )
        val range = DeterministicSmcEngine.computeDealingRange(240_000.0, 225_000.0, 230_000.0)
        val (decision, audits) = DeterministicSmcEngine.evaluateExecutionRules(
            charts = charts,
            interpretations = interps,
            dealingRange = range,
            riskReward = belowMin,
            accountEquityUsd = 19.99
        )
        assertEquals(TradeDecision.WAIT, decision)
        assertTrue(audits.any { it.ruleName.contains("Minimum Account Equity") && !it.passed })
    }

    @Test
    fun `account equity of exactly 20 dollars passes on V75 with tight stop and flags min lot excess on wide stop`() {
        // $20 equity, 1% risk = $0.20; V75 min lot 0.001 with 200 pt SL = $0.20 effective risk (1.0%) -> approved
        val tightStopRr = DeterministicSmcEngine.computeRiskReward(
            pair = "V75",
            entryPrice = 230_000.0,
            stopLoss = 229_800.0,
            takeProfit = 230_600.0,
            accountBalance = 20.0,
            riskPercent = 1.0
        )
        assertNotNull(tightStopRr)
        assertEquals(20.0, tightStopRr!!.accountBalance, 0.001)
        assertEquals(0.001, tightStopRr.estimatedLotSize, 0.0001)
        assertEquals(0.20, tightStopRr.effectiveDollarRisk, 0.001)
        assertEquals(1.0, tightStopRr.effectiveRiskPercent, 0.001)
        assertFalse(tightStopRr.minLotExceedsRiskCap)
        assertTrue(tightStopRr.withinPolicyRiskCap)

        // $20 equity on V75 with 2000 pt SL -> min lot 0.001 forces $2.00 risk = 10% (> 2% cap)
        val wideStopRr = DeterministicSmcEngine.computeRiskReward(
            pair = "V75",
            entryPrice = 230_000.0,
            stopLoss = 228_000.0,
            takeProfit = 236_000.0,
            accountBalance = 20.0,
            riskPercent = 1.0
        )
        assertNotNull(wideStopRr)
        assertEquals(2.00, wideStopRr!!.effectiveDollarRisk, 0.001)
        assertEquals(10.0, wideStopRr.effectiveRiskPercent, 0.001)
        assertTrue(wideStopRr.minLotExceedsRiskCap)
        assertFalse(wideStopRr.withinPolicyRiskCap)

        val charts = listOf(
            validChart(Timeframe.D1),
            validChart(Timeframe.H4),
            validChart(Timeframe.H1),
            validChart(Timeframe.M15)
        )
        val interps = listOf(
            interp(Timeframe.D1, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H4, MarketBias.BULLISH, StructureConfirmation.BOS_BULLISH),
            interp(Timeframe.H1, MarketBias.BULLISH, StructureConfirmation.CHOCH_BULLISH),
            interp(Timeframe.M15, MarketBias.BULLISH, StructureConfirmation.HIGHER_LOW)
        )
        val range = DeterministicSmcEngine.computeDealingRange(240_000.0, 225_000.0, 230_000.0)
        val (decision, _) = DeterministicSmcEngine.evaluateExecutionRules(
            charts = charts,
            interpretations = interps,
            dealingRange = range,
            riskReward = wideStopRr,
            accountEquityUsd = 20.0
        )
        assertEquals(TradeDecision.WAIT, decision)
    }

    @Test
    fun `exness and multi-broker referral validator isolates allowlisted domains and extracts path IB codes`() {
        val exnessCatalog = com.example.domain.BrokerPartnerDefaults.defaultCatalog()
            .first { it.brokerId == "exness" }

        val validExness = com.example.domain.BrokerReferralValidator.validateBrokerReferralLink(
            rawInput = "https://one.exness.link/a/pierolo_ib_2026",
            allowedHosts = exnessCatalog.allowedHosts,
            brokerLabel = exnessCatalog.brokerName
        )
        assertTrue(validExness is com.example.domain.ReferralValidationResult.Valid)
        assertEquals(
            "pierolo_ib_2026",
            (validExness as com.example.domain.ReferralValidationResult.Valid).extractedIbCode
        )

        // Cross-broker URL (Deriv link tested against Exness allowlist) must fail
        val crossBroker = com.example.domain.BrokerReferralValidator.validateBrokerReferralLink(
            rawInput = "https://track.deriv.com/_pierolo/?t=IB1",
            allowedHosts = exnessCatalog.allowedHosts,
            brokerLabel = exnessCatalog.brokerName
        )
        assertTrue(crossBroker is com.example.domain.ReferralValidationResult.Invalid)

        // Spoofed Exness domain must fail
        val spoofed = com.example.domain.BrokerReferralValidator.validateBrokerReferralLink(
            rawInput = "https://exness-bonus.com/a/pierolo",
            allowedHosts = exnessCatalog.allowedHosts,
            brokerLabel = exnessCatalog.brokerName
        )
        assertTrue(spoofed is com.example.domain.ReferralValidationResult.Invalid)
    }

    @Test
    fun `superadmin lifecycle validator blocks ACTIVE without allowlisted referral, evidence, and 20 dollar floor`() {
        val baseExness = com.example.domain.BrokerPartnerDefaults.defaultCatalog()
            .first { it.brokerId == "exness" }

        // Missing referral URL -> blocked
        val noUrlResult = com.example.domain.SuperAdminGovernanceValidator.validatePublicationTransition(
            config = baseExness.copy(verificationEvidence = "IB-AGREEMENT-001"),
            targetState = com.example.domain.PartnerLifecycleState.ACTIVE
        )
        assertTrue(noUrlResult.isFailure)

        // Sub-$20 equity override -> blocked
        val subMinEquity = com.example.domain.SuperAdminGovernanceValidator.validatePublicationTransition(
            config = baseExness.copy(
                referralUrl = "https://one.exness.link/a/pierolo_ib",
                verificationEvidence = "IB-AGREEMENT-001",
                minPlatformEquityUsd = 10.0
            ),
            targetState = com.example.domain.PartnerLifecycleState.ACTIVE
        )
        assertTrue(subMinEquity.isFailure)

        // Valid referral + evidence + $20 floor -> passes
        val approved = com.example.domain.SuperAdminGovernanceValidator.validatePublicationTransition(
            config = baseExness.copy(
                referralUrl = "https://one.exness.link/a/pierolo_ib",
                verificationEvidence = "IB-AGREEMENT-001",
                minPlatformEquityUsd = 20.0
            ),
            targetState = com.example.domain.PartnerLifecycleState.ACTIVE
        )
        assertTrue(approved.isSuccess)
    }
}
