package com.example.data

import androidx.compose.runtime.Immutable

enum class UserRole(val label: String) {
    OWNER("Владелец"),
    ADMIN("Администратор"),
    TRAINER("Тренер"),
}

enum class MembershipStatus(val label: String) {
    ACTIVE("Активен"),
    EXPIRING("Истекает"),
    FROZEN("Заморожен"),
    CANCELLED("Отменён"),
}

enum class PaymentMethod(val label: String) {
    CASH("Наличные"),
    TERMINAL("Терминал"),
    TRANSFER("Перевод"),
}

enum class StorefrontStatus(val label: String) {
    PUBLISHED("Опубликован"),
    DRAFT("Черновик"),
    MODERATION("На модерации"),
}

enum class AttendanceStatus(val label: String) {
    PRESENT("Пришёл"),
    BOOKED("Записан"),
    CANCELLED("Отмена"),
}

enum class StaffRole(val label: String, val code: String) {
    ADMIN("Администратор", "admin"),
    TRAINER("Тренер", "trainer"),
}

@Immutable
data class Branch(
    val id: String,
    val name: String,
    val shortName: String,
    val address: String,
    val currency: String = "TJS",
)

@Immutable
data class GymClient(
    val id: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val hasUGymId: Boolean,
    val status: MembershipStatus,
    val membershipTitle: String,
    val membershipSummary: String,
    val remainingLabel: String,
    val avatarResName: String? = null,
    val freezeDaysUsed: Int = 0,
    val freezeDaysTotal: Int = 7,
    val validUntil: String = "",
)

@Immutable
data class PaymentRequest(
    val id: String,
    val clientId: String,
    val clientName: String,
    val hasUGymId: Boolean,
    val tariffTitle: String,
    val expiresIn: String,
    val priceTjs: Int,
    val note: String,
    val avatarResName: String? = null,
    val isPaid: Boolean = false,
)

@Immutable
data class VisitEntry(
    val id: String,
    val clientId: String,
    val clientName: String,
    val subtitle: String,
    val timeLabel: String,
    val dateLabel: String = "Сегодня",
    val method: String = "QR зала",
    val canCancel: Boolean = true,
)

@Immutable
data class ReceiptItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val unitPriceTjs: Int,
    val quantity: Int = 1,
    val isProduct: Boolean = false,
)

@Immutable
data class CompletedReceipt(
    val id: String,
    val number: Int,
    val clientId: String,
    val clientName: String,
    val dateLabel: String,
    val summary: String,
    val totalTjs: Int,
    val paymentMethod: PaymentMethod,
)

@Immutable
data class TariffItem(
    val id: String,
    val title: String,
    val codeSpec: String,
    val priceTjs: Int,
    val isActive: Boolean = true,
    val startRule: String = "старт с 1-го визита",
)

@Immutable
data class InventoryItem(
    val id: String,
    val title: String,
    val stock: Int,
    val priceTjs: Int,
    val unit: String = "шт",
    val lowThreshold: Int = 8,
) {
    val isLow: Boolean get() = stock <= lowThreshold
}

@Immutable
data class ScheduleDay(
    val id: String,
    val dayOfWeek: String,
    val dayNumber: String,
)

@Immutable
data class ClassSlot(
    val id: String,
    val dayId: String,
    val title: String,
    val timeRange: String,
    val room: String,
    val trainerName: String,
    val trainerAvatarRes: String? = null,
    val enrolled: Int,
    val capacity: Int,
    val isCancelled: Boolean = false,
)

@Immutable
data class ClassTemplate(
    val id: String,
    val daysSummary: String,
    val title: String,
    val capacity: Int,
    val isActive: Boolean = true,
)

@Immutable
data class RosterMember(
    val id: String,
    val clientId: String,
    val name: String,
    val bookingNumber: String,
    val membershipLabel: String,
    val status: AttendanceStatus,
    val avatarResName: String? = null,
)

@Immutable
data class StaffMember(
    val id: String,
    val name: String,
    val email: String,
    val role: StaffRole,
    val specialization: String = "",
    val avatarResName: String? = null,
    val statusLabel: String = "В штате",
)

@Immutable
data class BroadcastRecord(
    val id: String,
    val channel: String,
    val title: String,
    val body: String,
    val sentAt: String,
    val recipientsCount: Int,
)

@Immutable
data class StorefrontPhoto(
    val id: String,
    val caption: String,
    val drawableResName: String? = null,
    val uriString: String? = null,
)

@Immutable
data class StorefrontState(
    val status: StorefrontStatus = StorefrontStatus.PUBLISHED,
    val districtAndAddress: String = "Душанбе, р-н Исмоили Сомони, пр. Рудаки 45",
    val workingHours: String = "Пн–Вс · 07:00 – 23:00",
    val gpsCheckEnabled: Boolean = true,
    val geofenceRadiusMeters: Int = 200,
    val photos: List<StorefrontPhoto> = emptyList(),
)

@Immutable
data class AnalyticsSnapshot(
    val period: String,
    val revenueTjs: Int,
    val growthPercent: String,
    val cashTjs: Int,
    val terminalTjs: Int,
    val transferTjs: Int,
    val qrVisits: Int,
    val qrSharePercent: Int,
    val manualVisits: Int,
    val manualSharePercent: Int,
    val expiringSoonCount: Int,
    val inactive14DaysCount: Int,
    val weeklyRevenueBars: List<Pair<String, Float>>,
)

@Immutable
data class UGymUiState(
    val isDarkTheme: Boolean = false,
    val isAuthenticated: Boolean = true,
    val language: String = "RU",
    val companyName: String = "Titan Fitness",
    val branches: List<Branch> = emptyList(),
    val selectedBranchId: String = "b1",
    val activeRole: UserRole = UserRole.OWNER,
    val shiftAdminName: String = "Дильшод А.",
    val trialDaysLeft: Int = 11,
    val trialExpiryDate: String = "30 дек 2026",
    val visitsTodayCount: Int = 48,
    val clients: List<GymClient> = emptyList(),
    val paymentRequests: List<PaymentRequest> = emptyList(),
    val visits: List<VisitEntry> = emptyList(),
    val selectedPosClientId: String = "c1",
    val posCart: List<ReceiptItem> = emptyList(),
    val posPaymentMethod: PaymentMethod = PaymentMethod.CASH,
    val receipts: List<CompletedReceipt> = emptyList(),
    val tariffs: List<TariffItem> = emptyList(),
    val inventory: List<InventoryItem> = emptyList(),
    val scheduleDays: List<ScheduleDay> = emptyList(),
    val selectedScheduleDayId: String = "d3",
    val classSlots: List<ClassSlot> = emptyList(),
    val classTemplates: List<ClassTemplate> = emptyList(),
    val rosterBySlotId: Map<String, List<RosterMember>> = emptyMap(),
    val staff: List<StaffMember> = emptyList(),
    val broadcasts: List<BroadcastRecord> = emptyList(),
    val storefront: StorefrontState = StorefrontState(),
    val analyticsPeriod: String = "Декабрь",
    val kioskPin: String = "1234",
    val snackbarMessage: String? = null,
    val pendingOtpEmail: String = "rustam.saidov@mail.tj",
) {
    val selectedBranch: Branch
        get() = branches.find { it.id == selectedBranchId } ?: Branch(
            id = "b1",
            name = "Titan Fitness · Центр",
            shortName = "Titan · Центр",
            address = "пр. Рудаки 45",
        )

    val selectedPosClient: GymClient?
        get() = clients.find { it.id == selectedPosClientId } ?: clients.firstOrNull()

    val posTotalTjs: Int
        get() = posCart.sumOf { it.unitPriceTjs * it.quantity }

    val pendingRequestsCount: Int
        get() = paymentRequests.count { !it.isPaid }
}
