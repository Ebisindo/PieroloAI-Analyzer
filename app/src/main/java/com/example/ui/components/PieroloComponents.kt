package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AccountOperatingMode
import com.example.domain.DealingRangeMetrics
import com.example.domain.TradeDecision
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDim
import com.example.ui.theme.CrimsonBear
import com.example.ui.theme.CrimsonBearDim
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldBull
import com.example.ui.theme.EmeraldBullDim
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.SlateNeutralDim
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DecisionBadge(
    decision: TradeDecision,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (decision) {
        TradeDecision.BUY -> Triple(EmeraldBullDim, EmeraldBull, Icons.Rounded.TrendingUp)
        TradeDecision.SELL -> Triple(CrimsonBearDim, CrimsonBear, Icons.Rounded.TrendingDown)
        TradeDecision.WAIT -> Triple(AmberGoldDim, AmberGold, Icons.Rounded.PauseCircle)
        TradeDecision.NO_TRADE -> Triple(SlateNeutralDim, SlateNeutral, Icons.Rounded.Cancel)
        TradeDecision.INSUFFICIENT_EVIDENCE -> Triple(AmberGoldDim.copy(alpha = 0.7f), AmberGold, Icons.Rounded.ReportProblem)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = decision.label,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = decision.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

@Composable
fun OperatingModePill(
    mode: AccountOperatingMode,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = SlateCardElevated,
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = mode.label,
                tint = CyanAccent,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelSmall,
                color = CyanAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SampleAiNoticeBanner(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = AmberGoldDim.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberGold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun DealingRangeGauge(
    metrics: DealingRangeMetrics,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateCard,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Premium / Discount Position",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "${"%.1f".format(metrics.positionPercent)}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = JetBrainsMonoFamily,
                    color = when {
                        metrics.positionPercent > 50.0 + metrics.equilibriumTolerancePercent -> CrimsonBear
                        metrics.positionPercent < 50.0 - metrics.equilibriumTolerancePercent -> EmeraldBull
                        else -> AmberGold
                    }
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                val trackTop = 14.dp.toPx()
                val trackHeight = 16.dp.toPx()
                val width = size.width

                drawRoundRect(
                    color = EmeraldBull.copy(alpha = 0.25f),
                    topLeft = Offset(0f, trackTop),
                    size = Size(width * 0.5f, trackHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                drawRoundRect(
                    color = CrimsonBear.copy(alpha = 0.25f),
                    topLeft = Offset(width * 0.5f, trackTop),
                    size = Size(width * 0.5f, trackHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )

                drawRect(
                    color = EmeraldBull.copy(alpha = 0.45f),
                    topLeft = Offset(0f, trackTop),
                    size = Size(width * 0.21f, trackHeight)
                )
                drawRect(
                    color = CrimsonBear.copy(alpha = 0.45f),
                    topLeft = Offset(width * 0.79f, trackTop),
                    size = Size(width * 0.21f, trackHeight)
                )

                val eqX = width * 0.5f
                drawLine(
                    color = AmberGold,
                    start = Offset(eqX, 4.dp.toPx()),
                    end = Offset(eqX, size.height - 4.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )

                val clampedFraction = (metrics.positionPercent / 100.0).coerceIn(0.0, 1.0).toFloat()
                val markerX = width * clampedFraction
                drawCircle(
                    color = TextPrimary,
                    radius = 9.dp.toPx(),
                    center = Offset(markerX, trackTop + trackHeight / 2f)
                )
                drawCircle(
                    color = AmberGold,
                    radius = 5.dp.toPx(),
                    center = Offset(markerX, trackTop + trackHeight / 2f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "0% Low\n${formatPrice(metrics.rangeLow)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldBull
                )
                Text(
                    text = "50% EQ (±${"%.1f".format(metrics.equilibriumTolerancePercent)}%)\n${formatPrice(metrics.equilibrium)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberGold
                )
                Text(
                    text = "100% High\n${formatPrice(metrics.rangeHigh)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonBear
                )
            }
        }
    }
}

@Composable
fun RuleAuditRow(
    ruleName: String,
    passed: Boolean,
    detail: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = if (passed) EmeraldBullDim.copy(alpha = 0.35f) else CrimsonBearDim.copy(alpha = 0.28f),
                shape = MaterialTheme.shapes.small
            )
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (passed) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
            contentDescription = if (passed) "Passed" else "Failed",
            tint = if (passed) EmeraldBull else CrimsonBear,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = ruleName,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

fun formatPrice(value: Double, decimals: Int? = null): String {
    if (decimals != null) {
        return "%.${decimals}f".format(Locale.US, value)
    }
    return when {
        value >= 1000.0 -> "%.2f".format(Locale.US, value)
        value >= 50.0 -> "%.3f".format(Locale.US, value)
        else -> "%.5f".format(Locale.US, value)
    }
}

fun formatLotSize(lots: Double, decimals: Int = 2): String {
    return "%.${decimals}f".format(Locale.US, lots)
}

fun formatTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return formatter.format(Date(millis))
}
