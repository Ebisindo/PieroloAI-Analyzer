package com.example.domain

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class MetaTraderPlatform(
    val code: String,
    val label: String,
    val shortLabel: String,
    val packageName: String,
    val playStoreUrl: String,
    val capabilitySummary: String
) {
    MT5(
        code = "MT5",
        label = "MetaTrader 5 (MT5)",
        shortLabel = "MT5",
        packageName = "net.metaquotes.metatrader5",
        playStoreUrl = "https://play.google.com/store/apps/details?id=net.metaquotes.metatrader5",
        capabilitySummary = "Required for Deriv Synthetics (V75, Boom/Crash, Step) plus Forex, Metals & Depth of Market."
    ),
    MT4(
        code = "MT4",
        label = "MetaTrader 4 (MT4)",
        shortLabel = "MT4",
        packageName = "net.metaquotes.metatrader4",
        playStoreUrl = "https://play.google.com/store/apps/details?id=net.metaquotes.metatrader4",
        capabilitySummary = "Classic Forex, Gold (XAUUSD) & CFD execution terminal supported by Exness, XM & IC Markets."
    );

    companion object {
        fun fromCode(raw: String?): MetaTraderPlatform =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: MT5
    }
}

enum class MetaTraderAccountMode(val code: String, val label: String) {
    DEMO("DEMO", "Demo Account"),
    LIVE("LIVE", "Live Account ($20+ Min)");

    companion object {
        fun fromCode(raw: String?): MetaTraderAccountMode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: DEMO
    }
}

@Keep
@IgnoreExtraProperties
data class MetaTraderConnectionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val platform: String = "MT5",
    val brokerId: String = "deriv",
    val brokerName: String = "Deriv",
    val serverName: String = "Deriv-Demo",
    val accountLogin: String = "",
    val accountMode: String = "DEMO",
    val equityUsd: Double = 20.0,
    val activeConnection: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedPlatform: MetaTraderPlatform
        get() = MetaTraderPlatform.fromCode(platform)

    val resolvedMode: MetaTraderAccountMode
        get() = MetaTraderAccountMode.fromCode(accountMode)
}

enum class TradeDirection(val code: String, val label: String) {
    BUY("BUY", "BUY"),
    SELL("SELL", "SELL");

    companion object {
        fun fromCode(raw: String?): TradeDirection =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: BUY
    }
}

enum class TradeOutcome(val code: String, val label: String) {
    WIN("WIN", "Win"),
    LOSS("LOSS", "Loss"),
    BREAKEVEN("BREAKEVEN", "Breakeven"),
    OPEN("OPEN", "Open");

    companion object {
        fun fromCode(raw: String?): TradeOutcome =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class TradeJournalEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pair: String = "V75",
    val direction: String = "BUY",
    val platformType: String = "MT5",
    val brokerId: String = "deriv",
    val outcome: String = "OPEN",
    val entryPrice: Double = 0.0,
    val stopLoss: Double = 0.0,
    val takeProfit: Double = 0.0,
    val lotSize: Double = 0.01,
    val pnlUsd: Double = 0.0,
    val realizedR: Double = 0.0,
    val tradeDateUtc: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedDirection: TradeDirection
        get() = TradeDirection.fromCode(direction)

    val resolvedOutcome: TradeOutcome
        get() = TradeOutcome.fromCode(outcome)
}

@Keep
@IgnoreExtraProperties
data class FirestoreBrokerConfigDoc(
    @DocumentId val id: String = "",
    val brokerName: String = "",
    val legalEntity: String = "",
    val officialWebsite: String = "",
    val referralUrl: String = "",
    val ibPartnerId: String = "",
    val commissionModel: String = "REVENUE_SHARE",
    val lifecycleState: String = "DRAFT",
    val publishedInDirectory: Boolean = true,
    val legalDisclosure: String = "",
    val platformsCsv: String = "",
    val marketsCsv: String = "",
    val allowedHostsCsv: String = "",
    val extractedIbCode: String = "",
    val customBroker: Boolean = false,
    val updatedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class DayJournalSummary(
    val dateUtc: String,
    val wins: Int,
    val losses: Int,
    val breakevens: Int,
    val openTrades: Int,
    val netPnlUsd: Double,
    val netR: Double
) {
    val totalClosed: Int get() = wins + losses + breakevens
    val totalCount: Int get() = totalClosed + openTrades
}

data class JournalScoreboardStats(
    val totalTrades: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val breakevens: Int = 0,
    val openTrades: Int = 0,
    val winRatePercent: Double = 0.0,
    val netPnlUsd: Double = 0.0,
    val netRealizedR: Double = 0.0,
    val profitFactor: Double = 0.0,
    val streakLabel: String = "No Streak"
) {
    companion object {
        fun fromEntries(entries: List<TradeJournalEntryDoc>): JournalScoreboardStats {
            if (entries.isEmpty()) return JournalScoreboardStats()
            var wins = 0
            var losses = 0
            var breakevens = 0
            var openTrades = 0
            var grossWinUsd = 0.0
            var grossLossAbsUsd = 0.0
            var netPnl = 0.0
            var netR = 0.0

            entries.forEach { e ->
                when (e.resolvedOutcome) {
                    TradeOutcome.WIN -> {
                        wins++
                        if (e.pnlUsd > 0) grossWinUsd += e.pnlUsd
                        netPnl += e.pnlUsd
                        netR += e.realizedR
                    }
                    TradeOutcome.LOSS -> {
                        losses++
                        if (e.pnlUsd < 0) grossLossAbsUsd += kotlin.math.abs(e.pnlUsd)
                        netPnl += e.pnlUsd
                        netR += e.realizedR
                    }
                    TradeOutcome.BREAKEVEN -> {
                        breakevens++
                        netPnl += e.pnlUsd
                        netR += e.realizedR
                    }
                    TradeOutcome.OPEN -> openTrades++
                }
            }

            val decided = wins + losses
            val winRate = if (decided > 0) (wins * 100.0) / decided else 0.0
            val profitFactor = when {
                grossLossAbsUsd > 0.0 -> grossWinUsd / grossLossAbsUsd
                grossWinUsd > 0.0 -> 99.9
                else -> 0.0
            }

            val closedOrdered = entries
                .filter { it.resolvedOutcome == TradeOutcome.WIN || it.resolvedOutcome == TradeOutcome.LOSS }
                .sortedByDescending { it.tradeDateUtc }

            val streakLabel = if (closedOrdered.isEmpty()) {
                "No Closed Trades"
            } else {
                val firstOutcome = closedOrdered.first().resolvedOutcome
                val count = closedOrdered.takeWhile { it.resolvedOutcome == firstOutcome }.size
                val tag = if (firstOutcome == TradeOutcome.WIN) "W" else "L"
                "$count$tag Streak"
            }

            return JournalScoreboardStats(
                totalTrades = entries.size,
                wins = wins,
                losses = losses,
                breakevens = breakevens,
                openTrades = openTrades,
                winRatePercent = winRate,
                netPnlUsd = netPnl,
                netRealizedR = netR,
                profitFactor = profitFactor,
                streakLabel = streakLabel
            )
        }

        fun aggregateByDate(entries: List<TradeJournalEntryDoc>): Map<String, DayJournalSummary> {
            return entries.groupBy { it.tradeDateUtc }.mapValues { (date, list) ->
                var w = 0
                var l = 0
                var be = 0
                var open = 0
                var pnl = 0.0
                var r = 0.0
                list.forEach { item ->
                    when (item.resolvedOutcome) {
                        TradeOutcome.WIN -> {
                            w++
                            pnl += item.pnlUsd
                            r += item.realizedR
                        }
                        TradeOutcome.LOSS -> {
                            l++
                            pnl += item.pnlUsd
                            r += item.realizedR
                        }
                        TradeOutcome.BREAKEVEN -> {
                            be++
                            pnl += item.pnlUsd
                            r += item.realizedR
                        }
                        TradeOutcome.OPEN -> open++
                    }
                }
                DayJournalSummary(
                    dateUtc = date,
                    wins = w,
                    losses = l,
                    breakevens = be,
                    openTrades = open,
                    netPnlUsd = pnl,
                    netR = r
                )
            }
        }
    }
}

data class BrokerServerOption(
    val serverName: String,
    val entityName: String,
    val platform: MetaTraderPlatform,
    val accountMode: MetaTraderAccountMode
)

object BrokerServerPresets {

    private fun numberedServers(
        prefix: String,
        range: IntRange,
        firstWithoutNumber: Boolean = true,
        padWidth: Int = 0,
        spaceBeforeNumber: Boolean = false
    ): List<String> {
        return range.map { n ->
            if (n == 1 && firstWithoutNumber) {
                prefix
            } else {
                val suffix = if (padWidth > 0) n.toString().padStart(padWidth, '0') else n.toString()
                if (spaceBeforeNumber) "$prefix $suffix" else "$prefix$suffix"
            }
        }
    }

    fun catalogFor(brokerId: String): List<BrokerServerOption> {
        val id = brokerId.trim().lowercase()
        return when (id) {
            "deriv" -> buildList {
                // Deriv (SVG) LLC
                listOf("Deriv-Demo", "Deriv-Demo-02").forEach {
                    add(BrokerServerOption(it, "Deriv (SVG) LLC", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                }
                listOf("Deriv-Server", "Deriv-Server-02", "Deriv-Server-03").forEach {
                    add(BrokerServerOption(it, "Deriv (SVG) LLC", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                // Deriv (BVI) Ltd
                add(BrokerServerOption("Deriv-Demo", "Deriv (BVI) Ltd", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                listOf("DerivBVI-Server", "Deriv-Server-02").forEach {
                    add(BrokerServerOption(it, "Deriv (BVI) Ltd", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                // Deriv (V) Ltd (Vanuatu)
                add(BrokerServerOption("Deriv-Demo", "Deriv (V) Ltd (Vanuatu)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                listOf("DerivVU-Server", "DerivVU-Server-02", "Deriv-Server").forEach {
                    add(BrokerServerOption(it, "Deriv (V) Ltd (Vanuatu)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                // Deriv (FX) Ltd (Labuan)
                add(BrokerServerOption("Deriv-Demo", "Deriv (FX) Ltd (Labuan)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                listOf("DerivFX-Server", "Deriv-Server-02").forEach {
                    add(BrokerServerOption(it, "Deriv (FX) Ltd (Labuan)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                // Deriv (Mauritius) Ltd
                add(BrokerServerOption("Deriv-Demo", "Deriv (Mauritius) Ltd", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                add(BrokerServerOption("DerivMU-Server", "Deriv (Mauritius) Ltd", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                // Deriv Investments (Europe) Ltd
                add(BrokerServerOption("DerivEU-Demo", "Deriv Investments (Europe) Ltd", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                add(BrokerServerOption("DerivEU-Server", "Deriv Investments (Europe) Ltd", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
            }

            "exness" -> buildList {
                // Exness Technologies Ltd
                numberedServers("Exness-MT5Trial", 1..15).forEach {
                    add(BrokerServerOption(it, "Exness Technologies Ltd", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                }
                numberedServers("Exness-MT5Real", 1..25).forEach {
                    add(BrokerServerOption(it, "Exness Technologies Ltd", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                numberedServers("Exness-Trial", 1..12).forEach {
                    add(BrokerServerOption(it, "Exness Technologies Ltd", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                }
                numberedServers("Exness-Real", 1..36).forEach {
                    add(BrokerServerOption(it, "Exness Technologies Ltd", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }

                // Exness (SC) Ltd
                numberedServers("Exness-MT5Trial", 1..15).forEach {
                    add(BrokerServerOption(it, "Exness (SC) Ltd (FSA Seychelles)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                }
                numberedServers("Exness-MT5Real", 1..25).forEach {
                    add(BrokerServerOption(it, "Exness (SC) Ltd (FSA Seychelles)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                numberedServers("Exness-Trial", 1..12).forEach {
                    add(BrokerServerOption(it, "Exness (SC) Ltd (FSA Seychelles)", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                }
                numberedServers("Exness-Real", 1..36).forEach {
                    add(BrokerServerOption(it, "Exness (SC) Ltd (FSA Seychelles)", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }

                // Exness B.V.
                numberedServers("Exness-MT5Trial", 1..12).forEach {
                    add(BrokerServerOption(it, "Exness B.V. (CBCS Curacao)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                }
                numberedServers("Exness-MT5Real", 1..20).forEach {
                    add(BrokerServerOption(it, "Exness B.V. (CBCS Curacao)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                numberedServers("Exness-Trial", 1..10).forEach {
                    add(BrokerServerOption(it, "Exness B.V. (CBCS Curacao)", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                }
                numberedServers("Exness-Real", 1..25).forEach {
                    add(BrokerServerOption(it, "Exness B.V. (CBCS Curacao)", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }

                // Exness (VG) Ltd
                numberedServers("Exness-MT5Trial", 1..10).forEach {
                    add(BrokerServerOption(it, "Exness (VG) Ltd (BVI)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                }
                numberedServers("Exness-MT5Real", 1..18).forEach {
                    add(BrokerServerOption(it, "Exness (VG) Ltd (BVI)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                numberedServers("Exness-Trial", 1..8).forEach {
                    add(BrokerServerOption(it, "Exness (VG) Ltd (BVI)", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                }
                numberedServers("Exness-Real", 1..20).forEach {
                    add(BrokerServerOption(it, "Exness (VG) Ltd (BVI)", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }

                // Exness (KE) Ltd
                add(BrokerServerOption("ExnessKE-MT5Trial", "Exness (KE) Ltd (CMA Kenya)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                add(BrokerServerOption("ExnessKE-MT5Real", "Exness (KE) Ltd (CMA Kenya)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                add(BrokerServerOption("ExnessKE-Trial", "Exness (KE) Ltd (CMA Kenya)", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                add(BrokerServerOption("ExnessKE-Real", "Exness (KE) Ltd (CMA Kenya)", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
            }

            "xm" -> buildList {
                // XM Global Limited (FSC Belize)
                numberedServers("XMGlobal-MT5", 1..7, firstWithoutNumber = true, spaceBeforeNumber = true).forEach {
                    add(BrokerServerOption(it, "XM Global Limited (FSC Belize)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                }
                numberedServers("XMGlobal-MT5", 1..10, firstWithoutNumber = true, spaceBeforeNumber = true).forEach {
                    add(BrokerServerOption(it, "XM Global Limited (FSC Belize)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                numberedServers("XMGlobal-Demo", 1..5, firstWithoutNumber = true, spaceBeforeNumber = true).forEach {
                    add(BrokerServerOption(it, "XM Global Limited (FSC Belize)", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                }
                numberedServers("XMGlobal-Real", 1..50, firstWithoutNumber = false, spaceBeforeNumber = true).forEach {
                    add(BrokerServerOption(it, "XM Global Limited (FSC Belize)", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }

                // Trading Point of Financial Instruments / XM.COM
                listOf("XMTrading-MT5", "XM.COM-MT5").forEach {
                    add(BrokerServerOption(it, "Trading Point MENA / XM.COM", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                }
                listOf("XMTrading-MT5 2", "XMTrading-MT5 3", "XM.COM-MT5 2", "XM.COM-MT5 3").forEach {
                    add(BrokerServerOption(it, "Trading Point MENA / XM.COM", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                listOf("XM.COM-Demo", "XM.COM-Demo 2").forEach {
                    add(BrokerServerOption(it, "Trading Point MENA / XM.COM", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                }
                numberedServers("XM.COM-Real", 1..12, firstWithoutNumber = false, spaceBeforeNumber = true).forEach {
                    add(BrokerServerOption(it, "Trading Point MENA / XM.COM", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }
            }

            "icmarkets" -> buildList {
                // Raw Trading Ltd (IC Markets Global)
                numberedServers("ICMarketsSC-Demo", 1..5, firstWithoutNumber = true, padWidth = 2).forEach {
                    add(BrokerServerOption(it, "Raw Trading Ltd (IC Markets Global)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                }
                listOf("ICMarketsSC-MT5", "ICMarketsSC-MT5-2", "ICMarketsSC-MT5-4", "ICMarketsSC-MT5-5", "ICMarketsSC-MT5-6").forEach {
                    add(BrokerServerOption(it, "Raw Trading Ltd (IC Markets Global)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                numberedServers("ICMarketsSC-Demo", 1..6, firstWithoutNumber = true, padWidth = 2).forEach {
                    add(BrokerServerOption(it, "Raw Trading Ltd (IC Markets Global)", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                }
                numberedServers("ICMarketsSC-Live", 1..30, firstWithoutNumber = false, padWidth = 2).forEach {
                    add(BrokerServerOption(it, "Raw Trading Ltd (IC Markets Global)", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }

                // IC Markets (EU) Ltd
                add(BrokerServerOption("ICMarketsEU-Demo", "IC Markets (EU) Ltd (CySEC)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                listOf("ICMarketsEU-MT5", "ICMarketsEU-MT5-2").forEach {
                    add(BrokerServerOption(it, "IC Markets (EU) Ltd (CySEC)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                }
                add(BrokerServerOption("ICMarketsEU-Demo", "IC Markets (EU) Ltd (CySEC)", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                listOf("ICMarketsEU-Live01", "ICMarketsEU-Live02").forEach {
                    add(BrokerServerOption(it, "IC Markets (EU) Ltd (CySEC)", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }

                // International Capital Markets Pty Ltd (ASIC)
                add(BrokerServerOption("ICMarketsAU-Demo", "International Capital Markets Pty Ltd (ASIC)", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO))
                add(BrokerServerOption("ICMarketsAU-MT5", "International Capital Markets Pty Ltd (ASIC)", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE))
                add(BrokerServerOption("ICMarketsAU-Demo", "International Capital Markets Pty Ltd (ASIC)", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO))
                listOf("ICMarketsAU-Live01", "ICMarketsAU-Live02").forEach {
                    add(BrokerServerOption(it, "International Capital Markets Pty Ltd (ASIC)", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE))
                }
            }

            else -> {
                val cap = id.replaceFirstChar { it.uppercase(Locale.US) }.ifBlank { "Broker" }
                listOf(
                    BrokerServerOption("$cap-MT5-Demo", "$cap Global Entity", MetaTraderPlatform.MT5, MetaTraderAccountMode.DEMO),
                    BrokerServerOption("$cap-MT5-Live", "$cap Global Entity", MetaTraderPlatform.MT5, MetaTraderAccountMode.LIVE),
                    BrokerServerOption("$cap-MT4-Demo", "$cap Global Entity", MetaTraderPlatform.MT4, MetaTraderAccountMode.DEMO),
                    BrokerServerOption("$cap-MT4-Live", "$cap Global Entity", MetaTraderPlatform.MT4, MetaTraderAccountMode.LIVE)
                )
            }
        }
    }

    fun entitiesFor(brokerId: String, platform: MetaTraderPlatform? = null): List<String> {
        val entries = catalogFor(brokerId)
        val filtered = if (platform != null && brokerId.lowercase() != "deriv") {
            entries.filter { it.platform == platform }.ifEmpty { entries }
        } else {
            entries
        }
        return filtered.map { it.entityName }.distinct()
    }

    fun serverOptionsFor(
        brokerId: String,
        platform: MetaTraderPlatform,
        mode: MetaTraderAccountMode? = null,
        entityFilter: String? = null
    ): List<BrokerServerOption> {
        val id = brokerId.trim().lowercase()
        val entries = catalogFor(id)
        // Deriv strictly runs Deriv MT5 (DMT5) across its regulated entities, so expose its DMT5 servers even if MT4 tab was active.
        val byPlatform = if (id == "deriv") {
            entries
        } else {
            entries.filter { it.platform == platform }.ifEmpty { entries }
        }
        val byEntity = if (!entityFilter.isNullOrBlank()) {
            byPlatform.filter { it.entityName == entityFilter }.ifEmpty { byPlatform }
        } else {
            byPlatform
        }
        val byMode = if (mode != null) {
            byEntity.filter { it.accountMode == mode }.ifEmpty { byEntity }
        } else {
            byEntity
        }
        return byMode.distinctBy { "${it.entityName}::${it.serverName}" }
    }

    fun serversFor(brokerId: String, platform: MetaTraderPlatform): List<String> {
        return serverOptionsFor(brokerId, platform).map { it.serverName }.distinct()
    }
}
