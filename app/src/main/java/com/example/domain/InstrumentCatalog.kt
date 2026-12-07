package com.example.domain

enum class InstrumentCategory(val label: String) {
    FOREX("Forex"),
    METALS("Metals"),
    DERIV_SYNTHETICS("Deriv Synthetics")
}

data class InstrumentSpec(
    val symbol: String,
    val displayName: String,
    val category: InstrumentCategory,
    val brokerLabel: String,
    val pipOrPointSize: Double,
    val unitLabel: String,
    val dollarPerUnitPerLot: Double,
    val minLotSize: Double,
    val lotStep: Double,
    val lotDecimals: Int,
    val priceDecimals: Int,
    val sampleHigh: String,
    val sampleLow: String,
    val sampleEntry: String,
    val sampleSl: String,
    val sampleTp: String
)

object InstrumentCatalog {

    val allInstruments: List<InstrumentSpec> = listOf(
        // Deriv Synthetic Indices
        InstrumentSpec(
            symbol = "V75",
            displayName = "Volatility 75 Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.001,
            lotStep = 0.001,
            lotDecimals = 3,
            priceDecimals = 2,
            sampleHigh = "248500.00",
            sampleLow = "224000.00",
            sampleEntry = "230200.00",
            sampleSl = "227900.00",
            sampleTp = "244500.00"
        ),
        InstrumentSpec(
            symbol = "V100",
            displayName = "Volatility 100 Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.50,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 2,
            sampleHigh = "1820.00",
            sampleLow = "1640.00",
            sampleEntry = "1685.00",
            sampleSl = "1668.00",
            sampleTp = "1795.00"
        ),
        InstrumentSpec(
            symbol = "V75(1s)",
            displayName = "Volatility 75 (1s) Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.005,
            lotStep = 0.001,
            lotDecimals = 3,
            priceDecimals = 2,
            sampleHigh = "5640.00",
            sampleLow = "5120.00",
            sampleEntry = "5250.00",
            sampleSl = "5195.00",
            sampleTp = "5560.00"
        ),
        InstrumentSpec(
            symbol = "V100(1s)",
            displayName = "Volatility 100 (1s) Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.20,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 2,
            sampleHigh = "1420.00",
            sampleLow = "1280.00",
            sampleEntry = "1315.00",
            sampleSl = "1300.00",
            sampleTp = "1395.00"
        ),
        InstrumentSpec(
            symbol = "V50",
            displayName = "Volatility 50 Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 4.00,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 4,
            sampleHigh = "218.5000",
            sampleLow = "194.2000",
            sampleEntry = "200.4000",
            sampleSl = "198.1000",
            sampleTp = "214.8000"
        ),
        InstrumentSpec(
            symbol = "V25",
            displayName = "Volatility 25 Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.50,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 3,
            sampleHigh = "2140.000",
            sampleLow = "1960.000",
            sampleEntry = "2005.000",
            sampleSl = "1985.000",
            sampleTp = "2115.000"
        ),
        InstrumentSpec(
            symbol = "V10",
            displayName = "Volatility 10 Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.50,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 3,
            sampleHigh = "6420.000",
            sampleLow = "6120.000",
            sampleEntry = "6195.000",
            sampleSl = "6160.000",
            sampleTp = "6375.000"
        ),
        InstrumentSpec(
            symbol = "BOOM1000",
            displayName = "Boom 1000 Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.20,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 4,
            sampleHigh = "12840.0000",
            sampleLow = "12320.0000",
            sampleEntry = "12450.0000",
            sampleSl = "12395.0000",
            sampleTp = "12780.0000"
        ),
        InstrumentSpec(
            symbol = "CRASH1000",
            displayName = "Crash 1000 Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.20,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 4,
            sampleHigh = "6480.0000",
            sampleLow = "6110.0000",
            sampleEntry = "6385.0000",
            sampleSl = "6425.0000",
            sampleTp = "6175.0000"
        ),
        InstrumentSpec(
            symbol = "STEPINDEX",
            displayName = "Step Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 10.0,
            minLotSize = 0.10,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 1,
            sampleHigh = "8420.0",
            sampleLow = "8260.0",
            sampleEntry = "8300.0",
            sampleSl = "8282.0",
            sampleTp = "8395.0"
        ),
        InstrumentSpec(
            symbol = "JUMP75",
            displayName = "Jump 75 Index",
            category = InstrumentCategory.DERIV_SYNTHETICS,
            brokerLabel = "Deriv (DMT5 / Deriv X)",
            pipOrPointSize = 1.0,
            unitLabel = "pts",
            dollarPerUnitPerLot = 1.0,
            minLotSize = 0.01,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 2,
            sampleHigh = "112500.00",
            sampleLow = "102000.00",
            sampleEntry = "104600.00",
            sampleSl = "103400.00",
            sampleTp = "110800.00"
        ),
        // Forex & Metals
        InstrumentSpec(
            symbol = "EURUSD",
            displayName = "Euro / US Dollar",
            category = InstrumentCategory.FOREX,
            brokerLabel = "Multi-Broker FX (Exness / Deriv / XM)",
            pipOrPointSize = 0.0001,
            unitLabel = "pips",
            dollarPerUnitPerLot = 10.0,
            minLotSize = 0.01,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 5,
            sampleHigh = "1.09800",
            sampleLow = "1.07200",
            sampleEntry = "1.07850",
            sampleSl = "1.07450",
            sampleTp = "1.09250"
        ),
        InstrumentSpec(
            symbol = "GBPUSD",
            displayName = "British Pound / US Dollar",
            category = InstrumentCategory.FOREX,
            brokerLabel = "Multi-Broker FX (Exness / Deriv / XM)",
            pipOrPointSize = 0.0001,
            unitLabel = "pips",
            dollarPerUnitPerLot = 10.0,
            minLotSize = 0.01,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 5,
            sampleHigh = "1.28600",
            sampleLow = "1.25800",
            sampleEntry = "1.26500",
            sampleSl = "1.26050",
            sampleTp = "1.28100"
        ),
        InstrumentSpec(
            symbol = "USDJPY",
            displayName = "US Dollar / Japanese Yen",
            category = InstrumentCategory.FOREX,
            brokerLabel = "Multi-Broker FX (Exness / Deriv / XM)",
            pipOrPointSize = 0.01,
            unitLabel = "pips",
            dollarPerUnitPerLot = 9.1,
            minLotSize = 0.01,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 3,
            sampleHigh = "155.800",
            sampleLow = "151.200",
            sampleEntry = "152.350",
            sampleSl = "151.650",
            sampleTp = "154.900"
        ),
        InstrumentSpec(
            symbol = "GBPJPY",
            displayName = "British Pound / Japanese Yen",
            category = InstrumentCategory.FOREX,
            brokerLabel = "Multi-Broker FX (Exness / Deriv / XM)",
            pipOrPointSize = 0.01,
            unitLabel = "pips",
            dollarPerUnitPerLot = 9.1,
            minLotSize = 0.01,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 3,
            sampleHigh = "196.400",
            sampleLow = "190.800",
            sampleEntry = "192.200",
            sampleSl = "191.350",
            sampleTp = "195.600"
        ),
        InstrumentSpec(
            symbol = "XAUUSD",
            displayName = "Gold / US Dollar",
            category = InstrumentCategory.METALS,
            brokerLabel = "Multi-Broker FX (Exness / Deriv / XM)",
            pipOrPointSize = 0.1,
            unitLabel = "pips",
            dollarPerUnitPerLot = 10.0,
            minLotSize = 0.01,
            lotStep = 0.01,
            lotDecimals = 2,
            priceDecimals = 2,
            sampleHigh = "2740.00",
            sampleLow = "2640.00",
            sampleEntry = "2668.00",
            sampleSl = "2652.00",
            sampleTp = "2725.00"
        )
    )

    val derivSynthetics: List<InstrumentSpec>
        get() = allInstruments.filter { it.category == InstrumentCategory.DERIV_SYNTHETICS }

    val forexAndMetals: List<InstrumentSpec>
        get() = allInstruments.filter { it.category != InstrumentCategory.DERIV_SYNTHETICS }

    fun resolve(symbolInput: String): InstrumentSpec? {
        val normalized = symbolInput.trim().uppercase().replace(" ", "")
        if (normalized.isBlank()) return null

        allInstruments.firstOrNull { it.symbol.uppercase() == normalized }?.let { return it }

        return when {
            normalized in setOf("VOLATILITY75", "VOL75", "R_75") -> resolve("V75")
            normalized in setOf("VOLATILITY100", "VOL100", "R_100") -> resolve("V100")
            normalized in setOf("VOLATILITY50", "VOL50", "R_50") -> resolve("V50")
            normalized in setOf("VOLATILITY25", "VOL25", "R_25") -> resolve("V25")
            normalized in setOf("VOLATILITY10", "VOL10", "R_10") -> resolve("V10")
            normalized in setOf("VOLATILITY75(1S)", "V751S", "1HZ75V") -> resolve("V75(1s)")
            normalized in setOf("VOLATILITY100(1S)", "V1001S", "1HZ100V") -> resolve("V100(1s)")
            normalized in setOf("STEP", "STPIDX") -> resolve("STEPINDEX")
            else -> null
        }
    }
}
