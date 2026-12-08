package com.example

import com.example.domain.BrokerServerPresets
import com.example.domain.JournalScoreboardStats
import com.example.domain.MetaTraderAccountMode
import com.example.domain.MetaTraderPlatform
import com.example.domain.TradeDirection
import com.example.domain.TradeJournalEntryDoc
import com.example.domain.TradeOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradingEcosystemModelsTest {

    @Test
    fun `scoreboard computes wins losses winRate netPnl netRealizedR and streak accurately`() {
        val entries = listOf(
            TradeJournalEntryDoc(
                id = "t4",
                pair = "V75",
                direction = TradeDirection.BUY.code,
                outcome = TradeOutcome.WIN.code,
                pnlUsd = 140.0,
                realizedR = 2.8,
                tradeDateUtc = "2026-12-08"
            ),
            TradeJournalEntryDoc(
                id = "t3",
                pair = "EUR/USD",
                direction = TradeDirection.SELL.code,
                outcome = TradeOutcome.WIN.code,
                pnlUsd = 80.0,
                realizedR = 2.0,
                tradeDateUtc = "2026-12-08"
            ),
            TradeJournalEntryDoc(
                id = "t2",
                pair = "XAU/USD",
                direction = TradeDirection.BUY.code,
                outcome = TradeOutcome.LOSS.code,
                pnlUsd = -50.0,
                realizedR = -1.0,
                tradeDateUtc = "2026-12-07"
            ),
            TradeJournalEntryDoc(
                id = "t1",
                pair = "GBP/USD",
                direction = TradeDirection.BUY.code,
                outcome = TradeOutcome.BREAKEVEN.code,
                pnlUsd = 0.0,
                realizedR = 0.0,
                tradeDateUtc = "2026-12-07"
            ),
            TradeJournalEntryDoc(
                id = "t0",
                pair = "BOOM1000",
                direction = TradeDirection.BUY.code,
                outcome = TradeOutcome.OPEN.code,
                pnlUsd = 0.0,
                realizedR = 0.0,
                tradeDateUtc = "2026-12-06"
            )
        )

        val stats = JournalScoreboardStats.fromEntries(entries)
        assertEquals(5, stats.totalTrades)
        assertEquals(2, stats.wins)
        assertEquals(1, stats.losses)
        assertEquals(1, stats.breakevens)
        assertEquals(1, stats.openTrades)
        assertEquals(66.666, stats.winRatePercent, 0.1)
        assertEquals(170.0, stats.netPnlUsd, 0.001)
        assertEquals(3.8, stats.netRealizedR, 0.001)
        assertEquals("2W Streak", stats.streakLabel)
    }

    @Test
    fun `calendar aggregation groups win loss breakeven and open counts by utc date`() {
        val entries = listOf(
            TradeJournalEntryDoc(
                id = "a",
                outcome = TradeOutcome.WIN.code,
                pnlUsd = 100.0,
                realizedR = 2.5,
                tradeDateUtc = "2026-12-08"
            ),
            TradeJournalEntryDoc(
                id = "b",
                outcome = TradeOutcome.LOSS.code,
                pnlUsd = -40.0,
                realizedR = -1.0,
                tradeDateUtc = "2026-12-08"
            ),
            TradeJournalEntryDoc(
                id = "c",
                outcome = TradeOutcome.WIN.code,
                pnlUsd = 75.0,
                realizedR = 2.1,
                tradeDateUtc = "2026-12-09"
            )
        )

        val byDate = JournalScoreboardStats.aggregateByDate(entries)
        val dec8 = byDate.getValue("2026-12-08")
        assertEquals(1, dec8.wins)
        assertEquals(1, dec8.losses)
        assertEquals(2, dec8.totalClosed)
        assertEquals(60.0, dec8.netPnlUsd, 0.001)

        val dec9 = byDate.getValue("2026-12-09")
        assertEquals(1, dec9.wins)
        assertEquals(0, dec9.losses)
        assertEquals(1, dec9.totalCount)
    }

    @Test
    fun `metatrader platform and broker presets resolve cleanly`() {
        assertEquals(MetaTraderPlatform.MT4, MetaTraderPlatform.fromCode("MT4"))
        assertEquals(MetaTraderPlatform.MT5, MetaTraderPlatform.fromCode("unknown"))
        assertEquals(MetaTraderAccountMode.LIVE, MetaTraderAccountMode.fromCode("LIVE"))
        assertTrue(BrokerServerPresets.serversFor("deriv", MetaTraderPlatform.MT5).contains("Deriv-Demo"))
        assertTrue(BrokerServerPresets.serversFor("deriv", MetaTraderPlatform.MT5).contains("Deriv-Server-03"))
        assertTrue(BrokerServerPresets.entitiesFor("deriv").containsAll(listOf("Deriv (SVG) LLC", "Deriv (BVI) Ltd", "Deriv (V) Ltd (Vanuatu)", "Deriv (FX) Ltd (Labuan)")))
        assertTrue(BrokerServerPresets.entitiesFor("exness").contains("Exness Technologies Ltd"))
        assertTrue(BrokerServerPresets.serversFor("exness", MetaTraderPlatform.MT5).contains("Exness-MT5Real25"))
        assertTrue(BrokerServerPresets.serversFor("exness", MetaTraderPlatform.MT4).contains("Exness-Real36"))
        assertTrue(BrokerServerPresets.serversFor("xm", MetaTraderPlatform.MT4).contains("XMGlobal-Real 50"))
        assertTrue(BrokerServerPresets.serversFor("icmarkets", MetaTraderPlatform.MT4).contains("ICMarketsSC-Live30"))
        val coreIds = com.example.domain.BrokerPartnerDefaults.defaultCatalog().map { it.brokerId }
        assertEquals(listOf("deriv", "exness", "xm", "icmarkets"), coreIds)
    }
}
