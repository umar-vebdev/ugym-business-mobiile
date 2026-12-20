package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.UGymUiState
import com.example.ui.components.StatusBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymTopBar
import com.example.ui.theme.UGymThemeTokens

@Composable
fun ManagementScreen(
    state: UGymUiState,
    onSelectBranch: (String) -> Unit,
    onOpenKiosk: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenStorefront: () -> Unit,
    onOpenTariffs: () -> Unit,
    onOpenStaff: (Int) -> Unit,
    onOpenTrainerMode: () -> Unit,
    onOpenCreateCompany: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit,
) {
    val semantic = UGymThemeTokens.semantic

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        UGymTopBar(
            branches = state.branches,
            selectedBranch = state.selectedBranch,
            onBranchSelected = onSelectBranch,
            onKioskClick = onOpenKiosk,
            modifier = Modifier.widthIn(max = 600.dp),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Управление",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Сеть ${state.companyName} · Роль: ${state.activeRole.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Trial Subscription Card
            item {
                UGymCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    onClick = onOpenCreateCompany,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Тариф: Старт (Триал)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            StatusBadge(
                                text = "Осталось ${state.trialDaysLeft} дн",
                                containerColor = semantic.warningContainer,
                                contentColor = semantic.onWarningContainer,
                            )
                        }
                        Text(
                            text = "Филиалы: ${state.branches.size} из 3 · Сотрудники: ${state.staff.size + 3} из 15 · Активна до ${state.trialExpiryDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Menu List Card
            item {
                UGymCard(contentPadding = PaddingValues(0.dp)) {
                    ManagementMenuRow(
                        icon = Icons.Filled.BarChart,
                        title = "Аналитика и выручка",
                        subtitle = "42 850 TJS за декабрь · визиты",
                        onClick = onOpenAnalytics,
                        testTag = "menu_analytics",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ManagementMenuRow(
                        icon = Icons.Filled.Store,
                        title = "Витрина, фото и геозона",
                        subtitle = "${state.storefront.status.label} · ${state.storefront.photos.size} фото · ${state.storefront.geofenceRadiusMeters} м GPS",
                        onClick = onOpenStorefront,
                        testTag = "menu_storefront",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ManagementMenuRow(
                        icon = Icons.Filled.Sell,
                        title = "Тарифы и товары",
                        subtitle = "${state.tariffs.size} абонементов · ${state.inventory.size} позиций склада",
                        onClick = onOpenTariffs,
                        testTag = "menu_tariffs",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ManagementMenuRow(
                        icon = Icons.Filled.Badge,
                        title = "Сотрудники и роли",
                        subtitle = "3 администратора · 3 тренера",
                        onClick = { onOpenStaff(0) },
                        testTag = "menu_staff",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ManagementMenuRow(
                        icon = Icons.Filled.Campaign,
                        title = "Рассылки объявлений",
                        subtitle = "Push в uGym и SMS клиентам",
                        onClick = { onOpenStaff(1) },
                        testTag = "menu_broadcasts",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ManagementMenuRow(
                        icon = Icons.Filled.SportsGymnastics,
                        title = "Режим тренера",
                        subtitle = "Мои группы и отметка посещаемости",
                        onClick = onOpenTrainerMode,
                        testTag = "menu_trainer_mode",
                    )
                }
            }

            // Currency, Language & Theme
            item {
                UGymCard(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Валюта и язык",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "TJS (Сомони) · ${if (state.language == "RU") "Русский (ru)" else "Тоҷикӣ (tj)"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = onToggleLanguage) {
                                Text("Изменить")
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DarkMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Тёмная тема",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Switch(
                                checked = state.isDarkTheme,
                                onCheckedChange = { onToggleDarkTheme() },
                                modifier = Modifier.testTag("dark_theme_switch"),
                            )
                        }
                    }
                }
            }

            // Sign Out (opens Auth & Email OTP screen)
            item {
                UGymCard(
                    onClick = onSignOut,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.testTag("sign_out_button"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "  Выйти (экран входа и Email OTP)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagementMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
