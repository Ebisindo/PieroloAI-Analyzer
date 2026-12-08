package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonBear
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldBull
import com.example.ui.theme.EmeraldBullDim
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class PieroloRoute(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    PLATFORM("platform", "Platform", Icons.Filled.Explore, Icons.Outlined.Explore),
    MARKET_ANALYSIS("market_analysis", "Market Analysis", Icons.Filled.Insights, Icons.Outlined.Insights),
    DESK("desk", "Chart Analyzer", Icons.Filled.Analytics, Icons.Outlined.Analytics),
    RANGE_LAB("range_lab", "Risk Lab", Icons.Filled.Calculate, Icons.Outlined.Calculate),
    METHODOLOGY("methodology", "Methodology", Icons.Filled.Gavel, Icons.Outlined.Gavel),
    PRICING("pricing", "Pricing", Icons.Filled.Payments, Icons.Outlined.Payments),
    METATRADER("metatrader", "MetaTrader 4/5", Icons.Rounded.Terminal, Icons.Rounded.Terminal),
    ARCHIVE("archive", "Journal & Calendar", Icons.Filled.History, Icons.Outlined.History),
    RESOURCES("resources", "Resources", Icons.Filled.Help, Icons.Outlined.HelpOutline),
    RULES("rules", "isSuperAdmin", Icons.Rounded.AdminPanelSettings, Icons.Rounded.AdminPanelSettings)
}

@Composable
fun PieroloTopHeader(
    currentRoute: String,
    isWideScreen: Boolean,
    isSuperAdmin: Boolean,
    tierBadgeLabel: String,
    onOpenDrawer: () -> Unit,
    onNavigate: (PieroloRoute) -> Unit,
    onOpenSaaSSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var intelligenceMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateSurface,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("header_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open Navigation Menu",
                        tint = TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onNavigate(PieroloRoute.HOME) }
                        .testTag("header_brand_logo")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pierolo_foreground),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = "PieroloAI",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Analyzer",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                    }
                }
            }

            if (isWideScreen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    HeaderNavLink("Home", currentRoute == PieroloRoute.HOME.route) {
                        onNavigate(PieroloRoute.HOME)
                    }
                    HeaderNavLink("Platform", currentRoute == PieroloRoute.PLATFORM.route) {
                        onNavigate(PieroloRoute.PLATFORM)
                    }

                    Box {
                        TextButton(
                            onClick = { intelligenceMenuExpanded = true },
                            modifier = Modifier.testTag("header_dropdown_intelligence")
                        ) {
                            Text(
                                text = "Intelligence",
                                color = if (
                                    currentRoute == PieroloRoute.MARKET_ANALYSIS.route ||
                                    currentRoute == PieroloRoute.METHODOLOGY.route ||
                                    currentRoute == PieroloRoute.RANGE_LAB.route
                                ) EmeraldBull else TextSecondary
                            )
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = TextSecondary)
                        }
                        DropdownMenu(
                            expanded = intelligenceMenuExpanded,
                            onDismissRequest = { intelligenceMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Market Analysis") },
                                onClick = {
                                    intelligenceMenuExpanded = false
                                    onNavigate(PieroloRoute.MARKET_ANALYSIS)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Methodology") },
                                onClick = {
                                    intelligenceMenuExpanded = false
                                    onNavigate(PieroloRoute.METHODOLOGY)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Risk Management") },
                                onClick = {
                                    intelligenceMenuExpanded = false
                                    onNavigate(PieroloRoute.RANGE_LAB)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("MetaTrader 4/5") },
                                onClick = {
                                    intelligenceMenuExpanded = false
                                    onNavigate(PieroloRoute.METATRADER)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Journal & Calendar") },
                                onClick = {
                                    intelligenceMenuExpanded = false
                                    onNavigate(PieroloRoute.ARCHIVE)
                                }
                            )
                        }
                    }

                    HeaderNavLink("Chart Analyzer", currentRoute == PieroloRoute.DESK.route) {
                        onNavigate(PieroloRoute.DESK)
                    }
                    HeaderNavLink("Pricing", currentRoute == PieroloRoute.PRICING.route) {
                        onNavigate(PieroloRoute.PRICING)
                    }
                    HeaderNavLink("Resources", currentRoute == PieroloRoute.RESOURCES.route) {
                        onNavigate(PieroloRoute.RESOURCES)
                    }
                    if (isSuperAdmin) {
                        HeaderNavLink("isSuperAdmin", currentRoute == PieroloRoute.RULES.route) {
                            onNavigate(PieroloRoute.RULES)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = SlateCardElevated,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenSaaSSheet)
                    .testTag("header_plan_button")
            ) {
                Text(
                    text = tierBadgeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = AmberGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun HeaderNavLink(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    TextButton(onClick = onClick) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) EmeraldBull else TextSecondary
        )
    }
}

@Composable
fun PieroloDrawerContent(
    currentRoute: String,
    userEmail: String,
    tierBadgeLabel: String,
    isSuperAdmin: Boolean,
    onNavigate: (PieroloRoute) -> Unit,
    onSignOut: () -> Unit
) {
    val visibleRoutes = remember(isSuperAdmin) {
        buildList {
            add(PieroloRoute.HOME)
            add(PieroloRoute.PLATFORM)
            add(PieroloRoute.MARKET_ANALYSIS)
            add(PieroloRoute.DESK)
            add(PieroloRoute.RANGE_LAB)
            add(PieroloRoute.METHODOLOGY)
            add(PieroloRoute.METATRADER)
            add(PieroloRoute.ARCHIVE)
            add(PieroloRoute.PRICING)
            add(PieroloRoute.RESOURCES)
            if (isSuperAdmin) {
                add(PieroloRoute.RULES)
            }
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = SlateCard,
        drawerContentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_pierolo_foreground),
                    contentDescription = "PieroloAI",
                    modifier = Modifier.size(40.dp)
                )
                Column {
                    Text(
                        text = "PieroloAI Analyzer",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = userEmail.ifBlank { tierBadgeLabel },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 6.dp))

            visibleRoutes.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationDrawerItem(
                    label = { Text(dest.title) },
                    selected = selected,
                    onClick = { onNavigate(dest) },
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.title
                        )
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = EmeraldBullDim,
                        selectedIconColor = EmeraldBull,
                        selectedTextColor = EmeraldBull,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                        .testTag("drawer_${dest.route}")
                )
            }

            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 8.dp))

            NavigationDrawerItem(
                label = { Text("Sign Out", color = CrimsonBear) },
                selected = false,
                onClick = onSignOut,
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign Out",
                        tint = CrimsonBear
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_sign_out")
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}
