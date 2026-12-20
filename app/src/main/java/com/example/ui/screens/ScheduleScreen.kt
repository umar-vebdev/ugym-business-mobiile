package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceStatus
import com.example.data.ClassSlot
import com.example.data.StaffRole
import com.example.data.UGymUiState
import com.example.ui.components.AvatarImage
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.UGymCard
import com.example.ui.components.UGymTopBar
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.UGymThemeTokens

@Composable
fun ScheduleScreen(
    state: UGymUiState,
    onSelectBranch: (String) -> Unit,
    onOpenKiosk: () -> Unit,
    onSelectDay: (String) -> Unit,
    onGenerateSlots: () -> Unit,
    onToggleCancelSlot: (String) -> Unit,
    onToggleRosterAttendance: (slotId: String, memberId: String) -> Unit,
    onOpenTrainerMode: () -> Unit,
) {
    val semantic = UGymThemeTokens.semantic
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeRosterSlot by remember { mutableStateOf<ClassSlot?>(null) }

    val daySlots = remember(state.classSlots, state.selectedScheduleDayId) {
        state.classSlots.filter { it.dayId == state.selectedScheduleDayId }
    }
    val trainers = remember(state.staff) {
        state.staff.filter { it.role == StaffRole.TRAINER }
    }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "График и тренеры",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onGenerateSlots)
                            .testTag("schedule_generate_button"),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesomeMotion,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Сгенерировать",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            item {
                SegmentedTabBar(
                    tabs = listOf("Слоты", "Шаблоны", "Тренеры"),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                )
            }

            when (selectedTab) {
                0 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.scheduleDays.forEach { day ->
                                val selected = day.id == state.selectedScheduleDayId
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 58.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectDay(day.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = day.dayOfWeek,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = day.dayNumber,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (daySlots.isEmpty()) {
                        item {
                            UGymCard {
                                Text(
                                    text = "На этот день слоты не созданы. Нажмите «Сгенерировать» сверху.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(daySlots, key = { it.id }) { slot ->
                            val isFull = slot.enrolled >= slot.capacity
                            UGymCard(contentPadding = PaddingValues(16.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            AvatarImage(slot.trainerName, slot.trainerAvatarRes, size = 44.dp)
                                            Column {
                                                Text(
                                                    text = slot.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = "${slot.timeRange} · ${slot.trainerName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        StatusBadge(
                                            text = if (slot.isCancelled) "Отменён" else "${slot.enrolled} / ${slot.capacity}",
                                            containerColor = when {
                                                slot.isCancelled -> MaterialTheme.colorScheme.errorContainer
                                                isFull -> semantic.warningContainer
                                                else -> semantic.successContainer
                                            },
                                            contentColor = when {
                                                slot.isCancelled -> MaterialTheme.colorScheme.onErrorContainer
                                                isFull -> semantic.onWarningContainer
                                                else -> semantic.onSuccessContainer
                                            },
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { activeRosterSlot = slot },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text("Список группы", style = MaterialTheme.typography.labelMedium)
                                        }
                                        TextButton(
                                            onClick = { onToggleCancelSlot(slot.id) },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Text(
                                                text = if (slot.isCancelled) "Восстановить" else "Отменить слот",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (slot.isCancelled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    items(state.classTemplates, key = { it.id }) { tpl ->
                        UGymCard(contentPadding = PaddingValues(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tpl.daysSummary,
                                        style = MonoSmallStyle,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "${tpl.title} · до ${tpl.capacity} мест",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                StatusBadge(
                                    text = if (tpl.isActive) "Активен" else "Пауза",
                                    containerColor = semantic.successContainer,
                                    contentColor = semantic.onSuccessContainer,
                                )
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Генерация сетки доступна на период до 62 дней вперёд.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }

                2 -> {
                    items(trainers, key = { it.id }) { tr ->
                        UGymCard(
                            onClick = onOpenTrainerMode,
                            contentPadding = PaddingValues(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AvatarImage(tr.name, tr.avatarResName, size = 48.dp)
                                    Column {
                                        Text(tr.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            tr.specialization,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                StatusBadge(
                                    text = tr.statusLabel,
                                    containerColor = semantic.successContainer,
                                    contentColor = semantic.onSuccessContainer,
                                )
                            }
                        }
                    }
                    item {
                        TextButton(
                            onClick = onOpenTrainerMode,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Text("Открыть интерфейс тренера →")
                        }
                    }
                }
            }
        }
    }

    activeRosterSlot?.let { slot ->
        val roster = state.rosterBySlotId[slot.id].orEmpty()
        AlertDialog(
            onDismissRequest = { activeRosterSlot = null },
            title = { Text("${slot.title} (${slot.timeRange})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (roster.isEmpty()) {
                        Text("Записей пока нет", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        roster.forEach { member ->
                            val (bg, fg) = when (member.status) {
                                AttendanceStatus.PRESENT -> semantic.successContainer to semantic.onSuccessContainer
                                AttendanceStatus.BOOKED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                                AttendanceStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleRosterAttendance(slot.id, member.id) },
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(member.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Запись ${member.bookingNumber} · ${member.membershipLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    StatusBadge(member.status.label, bg, fg)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeRosterSlot = null }) { Text("Готово") }
            },
        )
    }
}
