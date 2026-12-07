package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDim
import com.example.ui.theme.CrimsonBear
import com.example.ui.theme.CrimsonBearDim
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldBull
import com.example.ui.theme.EmeraldBullDim
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class CapabilityVisualType {
    MARKET_BIAS,
    MARKET_STRUCTURE,
    LIQUIDITY,
    PREMIUM_DISCOUNT,
    INSTITUTIONAL_POIS,
    PRECISION_ENTRY,
    RISK_MANAGEMENT
}

@Composable
fun HeroSmcSchematicDiagram(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "2D Institutional SMC diagram showing dealing range, buy-side and sell-side liquidity, order block, fair value gap, and M15 market structure shift."
            },
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SMC / ICT ARCHITECTURE SCHEMATIC",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFamily,
                    color = CyanAccent
                )
                Text(
                    text = "D1 • H4 • H1 • M15",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFamily,
                    color = TextMuted
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .background(ObsidianBg, MaterialTheme.shapes.medium)
                    .padding(10.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

                    // Upper Premium Zone band (top 30%)
                    drawRoundRect(
                        color = CrimsonBear.copy(alpha = 0.08f),
                        topLeft = Offset(0f, 0f),
                        size = Size(w, h * 0.30f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    // Lower Discount Zone band (bottom 30%)
                    drawRoundRect(
                        color = EmeraldBull.copy(alpha = 0.09f),
                        topLeft = Offset(0f, h * 0.70f),
                        size = Size(w, h * 0.30f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    // Equilibrium 50% dashed line
                    drawLine(
                        color = AmberGold.copy(alpha = 0.7f),
                        start = Offset(0f, h * 0.50f),
                        end = Offset(w, h * 0.50f),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = dash
                    )

                    // BSL (Top liquidity) line
                    drawLine(
                        color = CrimsonBear.copy(alpha = 0.7f),
                        start = Offset(w * 0.06f, h * 0.14f),
                        end = Offset(w * 0.94f, h * 0.14f),
                        strokeWidth = 1.3.dp.toPx(),
                        pathEffect = dash
                    )

                    // SSL (Bottom liquidity) line
                    drawLine(
                        color = EmeraldBull.copy(alpha = 0.7f),
                        start = Offset(w * 0.06f, h * 0.86f),
                        end = Offset(w * 0.94f, h * 0.86f),
                        strokeWidth = 1.3.dp.toPx(),
                        pathEffect = dash
                    )

                    // Institutional OB Zone inside Discount
                    drawRoundRect(
                        color = EmeraldBull.copy(alpha = 0.24f),
                        topLeft = Offset(w * 0.48f, h * 0.72f),
                        size = Size(w * 0.24f, h * 0.12f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Fair Value Gap (FVG) zone
                    drawRoundRect(
                        color = CyanAccent.copy(alpha = 0.22f),
                        topLeft = Offset(w * 0.61f, h * 0.54f),
                        size = Size(w * 0.22f, h * 0.10f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Market structure path: BSL sweep -> expansion down -> MSS shift -> POI pullback -> expansion to BSL
                    val structurePath = Path().apply {
                        moveTo(w * 0.06f, h * 0.60f)
                        lineTo(w * 0.20f, h * 0.26f)
                        lineTo(w * 0.30f, h * 0.44f)
                        lineTo(w * 0.42f, h * 0.89f) // SSL sweep
                        lineTo(w * 0.55f, h * 0.46f) // M15 MSS shift above internal high
                        lineTo(w * 0.64f, h * 0.76f) // Retrace into OB / Discount
                        lineTo(w * 0.92f, h * 0.12f) // Target BSL
                    }
                    drawPath(
                        path = structurePath,
                        color = TextPrimary,
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Confirmation nodes
                    drawCircle(
                        color = AmberGold,
                        radius = 4.5.dp.toPx(),
                        center = Offset(w * 0.42f, h * 0.89f)
                    )
                    drawCircle(
                        color = CyanAccent,
                        radius = 4.5.dp.toPx(),
                        center = Offset(w * 0.55f, h * 0.46f)
                    )
                    drawCircle(
                        color = EmeraldBull,
                        radius = 5.5.dp.toPx(),
                        center = Offset(w * 0.64f, h * 0.76f)
                    )
                    drawCircle(
                        color = CrimsonBear,
                        radius = 4.5.dp.toPx(),
                        center = Offset(w * 0.92f, h * 0.12f)
                    )
                }

                // Crisp corner legends
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DiagramTagPill("100% PREMIUM • BSL", CrimsonBear, CrimsonBearDim)
                    DiagramTagPill("TP TARGET", CrimsonBear, CrimsonBearDim)
                }

                DiagramTagPill(
                    text = "50% EQ",
                    fg = AmberGold,
                    bg = AmberGoldDim,
                    modifier = Modifier.align(Alignment.CenterStart)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DiagramTagPill("0% DISCOUNT • SSL", EmeraldBull, EmeraldBullDim)
                    DiagramTagPill("M15 MSS + OB/FVG", CyanAccent, SlateCardElevated)
                }
            }
        }
    }
}

@Composable
private fun DiagramTagPill(
    text: String,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = bg.copy(alpha = 0.88f),
        border = BorderStroke(0.8.dp, fg.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = JetBrainsMonoFamily,
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun CapabilityMicroDiagram(
    type: CapabilityVisualType,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(52.dp, 40.dp),
        shape = MaterialTheme.shapes.small,
        color = SlateCardElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp)
        ) {
            val w = size.width
            val h = size.height
            val dash = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)

            when (type) {
                CapabilityVisualType.MARKET_BIAS -> {
                    listOf(0.25f, 0.55f, 0.85f).forEachIndexed { idx, xFrac ->
                        val startY = h * (0.85f - idx * 0.08f)
                        val endY = h * (0.35f - idx * 0.12f)
                        drawLine(
                            color = accent,
                            start = Offset(w * xFrac, startY),
                            end = Offset(w * xFrac, endY),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = accent,
                            radius = 2.2.dp.toPx(),
                            center = Offset(w * xFrac, endY)
                        )
                    }
                }

                CapabilityVisualType.MARKET_STRUCTURE -> {
                    val path = Path().apply {
                        moveTo(0f, h * 0.85f)
                        lineTo(w * 0.30f, h * 0.35f)
                        lineTo(w * 0.52f, h * 0.65f)
                        lineTo(w * 0.82f, h * 0.14f)
                        lineTo(w, h * 0.38f)
                    }
                    drawPath(
                        path = path,
                        color = accent,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawCircle(accent, 2.5.dp.toPx(), Offset(w * 0.30f, h * 0.35f))
                    drawCircle(EmeraldBull, 2.5.dp.toPx(), Offset(w * 0.52f, h * 0.65f))
                    drawCircle(accent, 2.5.dp.toPx(), Offset(w * 0.82f, h * 0.14f))
                }

                CapabilityVisualType.LIQUIDITY -> {
                    drawLine(CrimsonBear, Offset(0f, h * 0.22f), Offset(w, h * 0.22f), 1.5.dp.toPx(), pathEffect = dash)
                    drawLine(EmeraldBull, Offset(0f, h * 0.78f), Offset(w, h * 0.78f), 1.5.dp.toPx(), pathEffect = dash)
                    val path = Path().apply {
                        moveTo(w * 0.1f, h * 0.52f)
                        lineTo(w * 0.45f, h * 0.12f)
                        lineTo(w * 0.85f, h * 0.65f)
                    }
                    drawPath(path, accent, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
                }

                CapabilityVisualType.PREMIUM_DISCOUNT -> {
                    drawRect(CrimsonBear.copy(alpha = 0.35f), Offset(0f, 0f), Size(w, h * 0.42f))
                    drawRect(EmeraldBull.copy(alpha = 0.35f), Offset(0f, h * 0.58f), Size(w, h * 0.42f))
                    drawLine(AmberGold, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 1.6.dp.toPx(), pathEffect = dash)
                    drawCircle(TextPrimary, 3.dp.toPx(), Offset(w * 0.65f, h * 0.74f))
                }

                CapabilityVisualType.INSTITUTIONAL_POIS -> {
                    drawRoundRect(
                        color = accent.copy(alpha = 0.28f),
                        topLeft = Offset(w * 0.10f, h * 0.58f),
                        size = Size(w * 0.78f, h * 0.28f),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                    drawRoundRect(
                        color = CyanAccent.copy(alpha = 0.28f),
                        topLeft = Offset(w * 0.26f, h * 0.18f),
                        size = Size(w * 0.62f, h * 0.22f),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }

                CapabilityVisualType.PRECISION_ENTRY -> {
                    val path = Path().apply {
                        moveTo(0f, h * 0.75f)
                        lineTo(w * 0.40f, h * 0.30f)
                        lineTo(w * 0.62f, h * 0.64f)
                        lineTo(w, h * 0.15f)
                    }
                    drawPath(path, EmeraldBull, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                    drawCircle(AmberGold, 3.2.dp.toPx(), Offset(w * 0.62f, h * 0.64f))
                }

                CapabilityVisualType.RISK_MANAGEMENT -> {
                    drawRect(EmeraldBull.copy(alpha = 0.45f), Offset(w * 0.18f, 0f), Size(w * 0.64f, h * 0.62f))
                    drawRect(CrimsonBear.copy(alpha = 0.45f), Offset(w * 0.18f, h * 0.66f), Size(w * 0.64f, h * 0.34f))
                    drawLine(TextPrimary, Offset(0f, h * 0.64f), Offset(w, h * 0.64f), 1.5.dp.toPx())
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MtfSequenceFlowDiagram(
    onTimeframeClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val steps = listOf(
        Triple("D1", "Direction", EmeraldBull),
        Triple("H4", "Structure & P/D", CyanAccent),
        Triple("H1", "Transition", CyanAccent),
        Triple("M15", "Confirmation", AmberGold),
        Triple("M5", "Optional Precision", TextMuted)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Institutional Market Analysis Flow",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "Tap any stage to inspect its structural role in the 4-timeframe mechanism.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                steps.forEachIndexed { idx, (tf, role, accent) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = SlateCardElevated,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onTimeframeClick(tf) }
                                .testTag("mtf_flow_node_${tf.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = tf,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                                Text(
                                    text = role,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (idx < steps.lastIndex) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumDiscountModelDiagram(
    livePositionPercent: Double?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Premium and Discount 100%, 50% Equilibrium, 0% model. Premium or Discount alone is never an entry signal."
            },
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Premium & Discount Model",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (livePositionPercent != null) {
                    Text(
                        text = "Live: ${"%.1f".format(livePositionPercent)}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = CyanAccent
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 480.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PdRangeBarCanvas(
                            livePositionPercent = livePositionPercent,
                            modifier = Modifier
                                .width(150.dp)
                                .height(130.dp)
                        )
                        PdZonesCaptionColumn(modifier = Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PdRangeBarCanvas(
                            livePositionPercent = livePositionPercent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        )
                        PdZonesCaptionColumn(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun PdRangeBarCanvas(
    livePositionPercent: Double?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(ObsidianBg, MaterialTheme.shapes.medium)
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)

            drawRoundRect(
                color = CrimsonBear.copy(alpha = 0.25f),
                topLeft = Offset(0f, 0f),
                size = Size(w, h * 0.48f),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
            drawRoundRect(
                color = EmeraldBull.copy(alpha = 0.25f),
                topLeft = Offset(0f, h * 0.52f),
                size = Size(w, h * 0.48f),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
            drawLine(
                color = AmberGold,
                start = Offset(0f, h * 0.50f),
                end = Offset(w, h * 0.50f),
                strokeWidth = 1.8.dp.toPx(),
                pathEffect = dash
            )

            // Illustrative price marker (or live dealing range price)
            val pct = (livePositionPercent ?: 28.0).coerceIn(0.0, 100.0).toFloat() / 100f
            val markerY = h * (1f - pct)
            drawLine(CyanAccent, Offset(0f, markerY), Offset(w, markerY), 1.5.dp.toPx())
            drawCircle(CyanAccent, 4.5.dp.toPx(), Offset(w * 0.78f, markerY))
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "100% High • Bearish LH Zone",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                color = CrimsonBear
            )
            Text(
                text = "50% Equilibrium",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                color = AmberGold
            )
            Text(
                text = "0% Low • Bullish HL Zone",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                color = EmeraldBull
            )
        }
    }
}

@Composable
private fun PdZonesCaptionColumn(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "• Above 50% (Premium): Only evaluate bearish LH / short liquidity sweep setups.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Text(
            text = "• Below 50% (Discount): Only evaluate bullish HL / long liquidity sweep setups.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Surface(
            shape = MaterialTheme.shapes.small,
            color = AmberGoldDim.copy(alpha = 0.5f),
            border = BorderStroke(0.8.dp, AmberGold.copy(alpha = 0.45f))
        ) {
            Text(
                text = "Rule: Premium or Discount alone is never an entry signal — structure confirmation is required.",
                style = MaterialTheme.typography.labelSmall,
                color = AmberGold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChartPipelineDiagram(
    onStartAnalyze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stages = listOf(
        "1. Upload Chart",
        "2. Detect Structure",
        "3. Identify Liquidity",
        "4. Evaluate POIs",
        "5. Validate Entry",
        "6. Audit Report"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chart Analysis Pipeline",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldBullDim,
                    border = BorderStroke(1.dp, EmeraldBull.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onStartAnalyze)
                        .testTag("pipeline_launch_analyzer_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Open Analyzer",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldBull
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = EmeraldBull,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stages.forEachIndexed { idx, label ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = SlateCardElevated,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (idx == 0 || idx == stages.lastIndex) CyanAccent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
