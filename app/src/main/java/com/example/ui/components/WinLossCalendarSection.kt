package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.DayJournalSummary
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WinLossCalendarSection(
    summaryByDate: Map<String, DayJournalSummary>,
    selectedDateUtc: String?,
    onSelectDate: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialNow = remember {
        Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    }
    var displayYear by rememberSaveable { mutableIntStateOf(initialNow.get(Calendar.YEAR)) }
    var displayMonthZeroBased by rememberSaveable { mutableIntStateOf(initialNow.get(Calendar.MONTH)) }

    val monthMeta = remember(displayYear, displayMonthZeroBased) {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(Calendar.YEAR, displayYear)
            set(Calendar.MONTH, displayMonthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val monthFormatter = SimpleDateFormat("MMMM yyyy", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val monthLabel = monthFormatter.format(cal.time)
        val firstDayOfWeekOffset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val monthPrefix = "%04d-%02d-".format(Locale.US, displayYear, displayMonthZeroBased + 1)
        Triple(monthLabel, firstDayOfWeekOffset to daysInMonth, monthPrefix)
    }

    val (monthLabel, offsetAndDays, monthPrefix) = monthMeta
    val (leadingEmpty, daysInMonth) = offsetAndDays

    val monthSummaries = remember(summaryByDate, monthPrefix) {
        summaryByDate.filterKeys { it.startsWith(monthPrefix) }.values
    }
    val monthWins = monthSummaries.sumOf { it.wins }
    val monthLosses = monthSummaries.sumOf { it.losses }
    val monthNetPnl = monthSummaries.sumOf { it.netPnlUsd }

    val shiftMonth: (Int) -> Unit = { delta ->
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(Calendar.YEAR, displayYear)
            set(Calendar.MONTH, displayMonthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        displayYear = cal.get(Calendar.YEAR)
        displayMonthZeroBased = cal.get(Calendar.MONTH)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("win_loss_calendar_card"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Win / Loss Activity Calendar",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                if (selectedDateUtc != null) {
                    TextButton(
                        onClick = { onSelectDate(null) },
                        modifier = Modifier.testTag("calendar_clear_date_filter")
                    ) {
                        Text("Show All", style = MaterialTheme.typography.labelMedium, color = CyanAccent)
                    }
                }
            }

            // Month navigation + monthly W/L tallies
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateCardElevated, MaterialTheme.shapes.medium)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { shiftMonth(-1) },
                    modifier = Modifier.testTag("calendar_prev_month")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        tint = TextPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${monthWins}W • ${monthLosses}L • Net ${if (monthNetPnl >= 0) "+" else ""}${"%.2f".format(Locale.US, monthNetPnl)}$",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = when {
                            monthNetPnl > 0.0 -> EmeraldBull
                            monthNetPnl < 0.0 -> CrimsonBear
                            else -> TextMuted
                        }
                    )
                }

                IconButton(
                    onClick = { shiftMonth(1) },
                    modifier = Modifier.testTag("calendar_next_month")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = TextPrimary
                    )
                }
            }

            // Day of week header
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { dayName ->
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Calendar cells rendered week by week
            val totalCells = leadingEmpty + daysInMonth
            val weeks = (totalCells + 6) / 7

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (weekIdx in 0 until weeks) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (colIdx in 0 until 7) {
                            val cellIndex = weekIdx * 7 + colIdx
                            val dayNum = cellIndex - leadingEmpty + 1
                            if (dayNum in 1..daysInMonth) {
                                val dateKey = "$monthPrefix%02d".format(Locale.US, dayNum)
                                val daySummary = summaryByDate[dateKey]
                                val isSelected = selectedDateUtc == dateKey
                                CalendarDayCell(
                                    dayNum = dayNum,
                                    dateKey = dateKey,
                                    summary = daySummary,
                                    isSelected = isSelected,
                                    onClick = {
                                        onSelectDate(if (isSelected) null else dateKey)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Legend row
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalendarLegendDot("Win Day", EmeraldBull)
                CalendarLegendDot("Loss Day", CrimsonBear)
                CalendarLegendDot("Open / BE", AmberGold)
                Text(
                    text = "Tap any day to filter journal logs",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNum: Int,
    dateKey: String,
    summary: DayJournalSummary?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasWins = (summary?.wins ?: 0) > 0
    val hasLosses = (summary?.losses ?: 0) > 0
    val hasOther = (summary?.breakevens ?: 0) + (summary?.openTrades ?: 0) > 0

    val (bgColor, borderColor, badgeText, badgeColor) = when {
        summary == null -> Quadruple(ObsidianBg, HairlineBorder, "", TextMuted)
        hasWins && !hasLosses -> Quadruple(
            EmeraldBullDim.copy(alpha = 0.72f),
            EmeraldBull.copy(alpha = 0.8f),
            "+${summary.wins}W",
            EmeraldBull
        )
        hasLosses && !hasWins -> Quadruple(
            CrimsonBearDim.copy(alpha = 0.72f),
            CrimsonBear.copy(alpha = 0.8f),
            "-${summary.losses}L",
            CrimsonBear
        )
        hasWins && hasLosses -> {
            val netPositive = summary.netPnlUsd >= 0.0
            Quadruple(
                if (netPositive) EmeraldBullDim.copy(alpha = 0.5f) else CrimsonBearDim.copy(alpha = 0.5f),
                if (netPositive) EmeraldBull else CrimsonBear,
                "${summary.wins}W/${summary.losses}L",
                if (netPositive) EmeraldBull else CrimsonBear
            )
        }
        hasOther -> Quadruple(
            AmberGoldDim.copy(alpha = 0.55f),
            AmberGold.copy(alpha = 0.75f),
            "${summary.totalCount}T",
            AmberGold
        )
        else -> Quadruple(ObsidianBg, HairlineBorder, "", TextMuted)
    }

    val effectiveBorder = if (isSelected) {
        BorderStroke(1.8.dp, CyanAccent)
    } else {
        BorderStroke(1.dp, borderColor)
    }

    Surface(
        modifier = modifier
            .height(50.dp)
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("calendar_day_$dateKey"),
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = effectiveBorder
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = dayNum.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (summary != null || isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) CyanAccent else TextPrimary
                )
                if (hasWins) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(EmeraldBull)
                    )
                }
                if (hasLosses) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(CrimsonBear)
                    )
                }
                if (!hasWins && !hasLosses && hasOther) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(AmberGold)
                    )
                }
            }

            if (badgeText.isNotEmpty()) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFamily,
                    color = badgeColor,
                    maxLines = 1
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CalendarLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
