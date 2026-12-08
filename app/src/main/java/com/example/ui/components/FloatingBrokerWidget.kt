package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BrokerPartnerConfig
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonBear
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldBull
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BrokerLogoBadge(
    broker: BrokerPartnerConfig,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    onLogoClick: (() -> Unit)? = null
) {
    val id = broker.brokerId.trim().lowercase()
    val nameLower = broker.brokerName.trim().lowercase()
    val officialDrawableRes = when {
        id == "deriv" || "deriv" in nameLower -> R.drawable.logo_broker_deriv
        id == "exness" || "exness" in nameLower -> R.drawable.logo_broker_exness
        id == "xm" || nameLower == "xm" || nameLower.startsWith("xm ") -> R.drawable.logo_broker_xm
        id == "icmarkets" || id == "ic_markets" || "ic markets" in nameLower -> R.drawable.logo_broker_icmarkets
        else -> null
    }
    val accent = when (officialDrawableRes) {
        R.drawable.logo_broker_deriv -> CrimsonBear
        R.drawable.logo_broker_exness -> AmberGold
        R.drawable.logo_broker_xm -> CrimsonBear
        R.drawable.logo_broker_icmarkets -> EmeraldBull
        else -> CyanAccent
    }
    val containerColor = when (officialDrawableRes) {
        R.drawable.logo_broker_icmarkets -> Color.White
        R.drawable.logo_broker_deriv -> Color(0xFFFF444F)
        else -> ObsidianBg
    }
    val hasEmbeddedReferral = broker.referralUrl.startsWith("https://")
    val shape = RoundedCornerShape(12.dp)

    val baseModifier = modifier
        .size(size)
        .then(
            if (onLogoClick != null) {
                Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onLogoClick)
            } else {
                Modifier
            }
        )
        .semantics {
            contentDescription = if (hasEmbeddedReferral && onLogoClick != null) {
                "${broker.brokerName} logo with embedded IB referral link. Tap to open trading account registration."
            } else {
                "${broker.brokerName} partner logo"
            }
        }
        .testTag("broker_logo_${broker.brokerId}")

    Surface(
        modifier = baseModifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(
            width = if (hasEmbeddedReferral) 1.6.dp else 1.dp,
            color = if (hasEmbeddedReferral) accent.copy(alpha = 0.9f) else HairlineBorder
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape),
            contentAlignment = Alignment.Center
        ) {
            if (officialDrawableRes != null) {
                val innerPad = when (officialDrawableRes) {
                    R.drawable.logo_broker_deriv,
                    R.drawable.logo_broker_xm -> 0.dp
                    else -> 3.dp
                }
                val scaleMode = when (officialDrawableRes) {
                    R.drawable.logo_broker_deriv -> ContentScale.Crop
                    else -> ContentScale.Fit
                }
                Image(
                    painter = painterResource(id = officialDrawableRes),
                    contentDescription = null,
                    contentScale = scaleMode,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPad)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(7.dp)
                ) {
                    val w = this.size.width
                    drawCircle(
                        color = accent.copy(alpha = 0.22f),
                        radius = w * 0.44f,
                        center = Offset(w * 0.5f, this.size.height * 0.5f)
                    )
                    drawCircle(
                        color = accent,
                        radius = w * 0.44f,
                        center = Offset(w * 0.5f, this.size.height * 0.5f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                val initials = broker.brokerName
                    .split(" ")
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    .take(2)
                    .joinToString("")
                    .ifBlank { "IB" }
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            if (hasEmbeddedReferral) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(8.dp)
                        .background(ObsidianBg, CircleShape)
                        .padding(1.dp)
                        .background(EmeraldBull, CircleShape)
                )
            }
        }
    }
}

@Composable
fun FloatingBrokerPartnerWidget(
    configuredBrokers: List<BrokerPartnerConfig>,
    isSuperAdmin: Boolean,
    onOpenBrokerReferral: (BrokerPartnerConfig) -> Unit,
    onConnectMetaTrader: (BrokerPartnerConfig) -> Unit,
    onOpenAdminBrokerConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var minimized by rememberSaveable { mutableStateOf(false) }

    if (configuredBrokers.isEmpty()) {
        if (isSuperAdmin) {
            Surface(
                modifier = modifier
                    .shadow(8.dp, RoundedCornerShape(50))
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenAdminBrokerConfig)
                    .testTag("floating_broker_admin_hint"),
                shape = RoundedCornerShape(50),
                color = SlateCardElevated,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Configure Broker IB",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberGold
                    )
                }
            }
        }
        return
    }

    if (minimized) {
        Surface(
            modifier = modifier
                .shadow(10.dp, RoundedCornerShape(50))
                .minimumInteractiveComponentSize()
                .clickable {
                    minimized = false
                    expanded = false
                }
                .testTag("floating_broker_restore_pill"),
            shape = RoundedCornerShape(50),
            color = SlateCardElevated,
            border = BorderStroke(1.dp, EmeraldBull.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Show Partner Brokers",
                    tint = EmeraldBull,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Brokers (${configuredBrokers.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }
        }
        return
    }

    Column(
        modifier = modifier.widthIn(max = 360.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, MaterialTheme.shapes.large)
                    .testTag("floating_broker_expanded_card"),
                shape = MaterialTheme.shapes.large,
                color = SlateCard,
                border = BorderStroke(1.2.dp, EmeraldBull.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tap a broker logo to trade",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { expanded = false },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("floating_broker_collapse_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Collapse broker widget",
                                tint = TextSecondary
                            )
                        }
                    }

                    configuredBrokers.forEach { broker ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = SlateCardElevated,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    BrokerLogoBadge(
                                        broker = broker,
                                        size = 46.dp,
                                        onLogoClick = { onOpenBrokerReferral(broker) }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = broker.brokerName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = broker.platforms.take(2).joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanAccent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onOpenBrokerReferral(broker) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldBull,
                                            contentColor = ObsidianBg
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("widget_open_account_${broker.brokerId}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Open Account", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            expanded = false
                                            onConnectMetaTrader(broker)
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("widget_connect_mt_${broker.brokerId}")
                                    ) {
                                        Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("MT4 / MT5", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compact Docked Floating Pill showing Clickable Broker Logos
        Surface(
            modifier = Modifier
                .shadow(12.dp, RoundedCornerShape(50))
                .testTag("floating_broker_dock_pill"),
            shape = RoundedCornerShape(50),
            color = SlateCardElevated,
            border = BorderStroke(1.2.dp, EmeraldBull.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    configuredBrokers.take(4).forEach { broker ->
                        BrokerLogoBadge(
                            broker = broker,
                            size = 36.dp,
                            onLogoClick = { onOpenBrokerReferral(broker) }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 4.dp)
                        .testTag("floating_broker_expand_trigger")
                ) {
                    Text(
                        text = if (expanded) "Hide" else "Brokers",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldBull
                    )
                    Text(
                        text = "Open Account",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = TextSecondary
                    )
                }

                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                        contentDescription = if (expanded) "Collapse partners" else "Expand partners",
                        tint = EmeraldBull
                    )
                }

                IconButton(
                    onClick = { minimized = true },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("floating_broker_minimize_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Minimize partner widget",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
