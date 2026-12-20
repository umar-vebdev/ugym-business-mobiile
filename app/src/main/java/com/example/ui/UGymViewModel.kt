package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceStatus
import com.example.data.Branch
import com.example.data.BroadcastRecord
import com.example.data.ClassSlot
import com.example.data.CompletedReceipt
import com.example.data.GymClient
import com.example.data.InventoryItem
import com.example.data.MembershipStatus
import com.example.data.PaymentMethod
import com.example.data.PreferencesManager
import com.example.data.ReceiptItem
import com.example.data.SampleData
import com.example.data.StaffMember
import com.example.data.StaffRole
import com.example.data.StorefrontPhoto
import com.example.data.StorefrontStatus
import com.example.data.TariffItem
import com.example.data.UGymUiState
import com.example.data.UserRole
import com.example.data.VisitEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UGymViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val _uiState = MutableStateFlow(SampleData.initialState)
    val uiState: StateFlow<UGymUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val dark = prefs.isDarkTheme.first()
            val branchId = prefs.selectedBranchId.first()
            val role = prefs.activeRole.first()
            val lang = prefs.language.first()
            _uiState.update {
                it.copy(
                    isDarkTheme = dark,
                    selectedBranchId = branchId,
                    activeRole = role,
                    language = lang,
                )
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun toggleDarkTheme() {
        val next = !_uiState.value.isDarkTheme
        _uiState.update { it.copy(isDarkTheme = next) }
        viewModelScope.launch { prefs.setDarkTheme(next) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == "RU") "TJ" else "RU"
        _uiState.update { it.copy(language = next, snackbarMessage = "Язык интерфейса: $next") }
        viewModelScope.launch { prefs.setLanguage(next) }
    }

    fun selectBranch(branchId: String) {
        _uiState.update {
            val name = it.branches.find { b -> b.id == branchId }?.shortName ?: ""
            it.copy(selectedBranchId = branchId, snackbarMessage = "Филиал: $name")
        }
        viewModelScope.launch { prefs.setBranchId(branchId) }
    }

    fun setRole(role: UserRole) {
        _uiState.update { it.copy(activeRole = role) }
        viewModelScope.launch { prefs.setRole(role) }
    }

    // --- Auth & Onboarding ---
    fun setPendingOtpEmail(email: String) {
        _uiState.update { it.copy(pendingOtpEmail = email.ifBlank { "rustam.saidov@mail.tj" }) }
    }

    fun completeAuth() {
        _uiState.update { it.copy(isAuthenticated = true, snackbarMessage = "Вход выполнен") }
    }

    fun signOut() {
        _uiState.update { it.copy(isAuthenticated = false) }
    }

    fun createCompanyTrial(companyName: String, branchName: String, address: String) {
        val safeCompany = companyName.trim().ifBlank { "Titan Fitness" }
        val safeBranch = branchName.trim().ifBlank { "Центр" }
        val newBranch = Branch(
            id = "b_${System.currentTimeMillis()}",
            name = "$safeCompany · $safeBranch",
            shortName = "$safeCompany · $safeBranch",
            address = address.trim().ifBlank { "Душанбе" },
        )
        _uiState.update {
            it.copy(
                companyName = safeCompany,
                branches = listOf(newBranch) + it.branches,
                selectedBranchId = newBranch.id,
                trialDaysLeft = 14,
                isAuthenticated = true,
                activeRole = UserRole.OWNER,
                snackbarMessage = "Триал 14 дней активирован для $safeCompany",
            )
        }
    }

    // --- Reception ---
    fun acceptPaymentRequest(requestId: String) {
        val req = _uiState.value.paymentRequests.find { it.id == requestId } ?: return
        if (req.isPaid) return
        val nextNum = (_uiState.value.receipts.maxOfOrNull { it.number } ?: 1042) + 1
        _uiState.update { state ->
            state.copy(
                paymentRequests = state.paymentRequests.map {
                    if (it.id == requestId) it.copy(isPaid = true) else it
                },
                receipts = listOf(
                    CompletedReceipt(
                        id = "r_${System.currentTimeMillis()}",
                        number = nextNum,
                        clientId = req.clientId,
                        clientName = req.clientName,
                        dateLabel = "Сегодня",
                        summary = req.tariffTitle,
                        totalTjs = req.priceTjs,
                        paymentMethod = PaymentMethod.CASH,
                    )
                ) + state.receipts,
                snackbarMessage = "Оплата ${req.priceTjs} TJS принята (${req.clientName})",
            )
        }
    }

    fun markVisit(clientId: String, method: String = "Вручную") {
        val client = _uiState.value.clients.find { it.id == clientId } ?: _uiState.value.clients.firstOrNull() ?: return
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val visit = VisitEntry(
            id = "v_${System.currentTimeMillis()}",
            clientId = client.id,
            clientName = client.name,
            subtitle = "$method · ${client.membershipTitle}",
            timeLabel = time,
            dateLabel = "Сегодня",
            method = method,
            canCancel = true,
        )
        _uiState.update {
            it.copy(
                visits = listOf(visit) + it.visits,
                visitsTodayCount = it.visitsTodayCount + 1,
                snackbarMessage = "Визит отмечен: ${client.name} ($time)",
            )
        }
    }

    fun cancelVisit(visitId: String) {
        _uiState.update { state ->
            val target = state.visits.find { it.id == visitId } ?: return@update state
            state.copy(
                visits = state.visits.filterNot { it.id == visitId },
                visitsTodayCount = (state.visitsTodayCount - 1).coerceAtLeast(0),
                snackbarMessage = "Визит отменён: ${target.clientName}",
            )
        }
    }

    // --- CRM & Client 360 ---
    fun addClient(name: String, phone: String, email: String, tariffId: String?) {
        val tariff = _uiState.value.tariffs.find { it.id == tariffId }
        val newClient = GymClient(
            id = "c_${System.currentTimeMillis()}",
            name = name.trim(),
            phone = phone.trim().ifBlank { "+992 90 000 00 00" },
            email = email.trim(),
            hasUGymId = false,
            status = MembershipStatus.ACTIVE,
            membershipTitle = tariff?.title ?: "Безлимит · 1 месяц",
            membershipSummary = "${tariff?.title ?: "Безлимит 30 дней"} · активен",
            remainingLabel = "30 дн",
            validUntil = "До 20 янв 2027",
        )
        _uiState.update {
            it.copy(
                clients = listOf(newClient) + it.clients,
                snackbarMessage = "Клиент ${newClient.name} добавлен",
            )
        }
    }

    fun toggleFreezeClientMembership(clientId: String) {
        _uiState.update { state ->
            val updated = state.clients.map { c ->
                if (c.id != clientId) c
                else if (c.status == MembershipStatus.FROZEN) {
                    c.copy(status = MembershipStatus.ACTIVE, membershipSummary = "${c.membershipTitle} · активен")
                } else {
                    c.copy(
                        status = MembershipStatus.FROZEN,
                        freezeDaysUsed = (c.freezeDaysUsed + 3).coerceAtMost(c.freezeDaysTotal),
                        membershipSummary = "Заморожен на 3 дня",
                    )
                }
            }
            val label = updated.find { it.id == clientId }?.status?.label ?: ""
            state.copy(clients = updated, snackbarMessage = "Статус абонемента: $label")
        }
    }

    fun cancelClientMembership(clientId: String) {
        _uiState.update { state ->
            val updated = state.clients.map { c ->
                if (c.id == clientId) c.copy(status = MembershipStatus.CANCELLED, membershipSummary = "Абонемент отменён")
                else c
            }
            state.copy(clients = updated, snackbarMessage = "Абонемент отменён")
        }
    }

    // --- POS / Касса ---
    fun selectPosClient(clientId: String) {
        _uiState.update { it.copy(selectedPosClientId = clientId) }
    }

    fun addProductToCart(item: InventoryItem) {
        _uiState.update { state ->
            val existing = state.posCart.find { it.title == item.title }
            val nextCart = if (existing != null) {
                state.posCart.map {
                    if (it.id == existing.id) it.copy(
                        quantity = it.quantity + 1,
                        subtitle = "Товар · ${it.quantity + 1} шт",
                    ) else it
                }
            } else {
                state.posCart + ReceiptItem(
                    id = "ci_${item.id}_${System.currentTimeMillis()}",
                    title = item.title,
                    subtitle = "Товар · 1 шт",
                    unitPriceTjs = item.priceTjs,
                    quantity = 1,
                    isProduct = true,
                )
            }
            state.copy(posCart = nextCart, snackbarMessage = "Добавлено: ${item.title}")
        }
    }

    fun addTariffToCart(tariff: TariffItem) {
        _uiState.update { state ->
            state.copy(
                posCart = listOf(
                    ReceiptItem(
                        id = "ci_${tariff.id}_${System.currentTimeMillis()}",
                        title = tariff.title,
                        subtitle = "Абонемент · ${tariff.startRule}",
                        unitPriceTjs = tariff.priceTjs,
                        quantity = 1,
                        isProduct = false,
                    )
                ) + state.posCart,
                snackbarMessage = "В чек добавлен тариф: ${tariff.title}",
            )
        }
    }

    fun updateCartQuantity(itemId: String, delta: Int) {
        _uiState.update { state ->
            val next = state.posCart.mapNotNull { item ->
                if (item.id != itemId) item
                else {
                    val qty = item.quantity + delta
                    if (qty <= 0) null
                    else item.copy(
                        quantity = qty,
                        subtitle = if (item.isProduct) "Товар · $qty шт" else item.subtitle,
                    )
                }
            }
            state.copy(posCart = next)
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(posPaymentMethod = method) }
    }

    fun completeSale() {
        val state = _uiState.value
        if (state.posCart.isEmpty()) {
            showMessage("Добавьте хотя бы одну позицию в чек")
            return
        }
        val client = state.selectedPosClient
        val total = state.posTotalTjs
        val nextNum = (state.receipts.maxOfOrNull { it.number } ?: 1042) + 1
        val summary = state.posCart.joinToString(" + ") {
            if (it.quantity > 1) "${it.title} ×${it.quantity}" else it.title
        }
        val receipt = CompletedReceipt(
            id = "r_${System.currentTimeMillis()}",
            number = nextNum,
            clientId = client?.id ?: "c1",
            clientName = client?.name ?: "Гость",
            dateLabel = "Сегодня",
            summary = summary,
            totalTjs = total,
            paymentMethod = state.posPaymentMethod,
        )
        // Decrement inventory stock for sold products
        val updatedInventory = state.inventory.map { inv ->
            val soldQty = state.posCart.filter { it.isProduct && it.title == inv.title }.sumOf { it.quantity }
            if (soldQty > 0) inv.copy(stock = (inv.stock - soldQty).coerceAtLeast(0)) else inv
        }
        _uiState.update {
            it.copy(
                receipts = listOf(receipt) + it.receipts,
                inventory = updatedInventory,
                posCart = emptyList(),
                snackbarMessage = "Чек #$nextNum проведён: $total TJS (${state.posPaymentMethod.label})",
            )
        }
    }

    // --- Tariffs & Inventory ---
    fun createTariff(title: String, priceTjs: Int, days: Int, visitsLimit: Int?) {
        val spec = if (visitsLimit != null) "visit_pack · $visitsLimit визитов · $days дн"
        else "unlimited_time · $days дн"
        val item = TariffItem(
            id = "t_${System.currentTimeMillis()}",
            title = title.trim(),
            codeSpec = spec,
            priceTjs = priceTjs,
            isActive = true,
        )
        _uiState.update {
            it.copy(tariffs = listOf(item) + it.tariffs, snackbarMessage = "Тариф «${item.title}» создан")
        }
    }

    fun toggleArchiveTariff(tariffId: String) {
        _uiState.update { state ->
            val next = state.tariffs.map {
                if (it.id == tariffId) it.copy(isActive = !it.isActive) else it
            }
            val target = next.find { it.id == tariffId }
            val msg = if (target?.isActive == true) "Тариф восстановлен" else "Тариф перенесён в архив"
            state.copy(tariffs = next, snackbarMessage = msg)
        }
    }

    fun restockItem(itemId: String, addQty: Int = 10) {
        _uiState.update { state ->
            val next = state.inventory.map {
                if (it.id == itemId) it.copy(stock = it.stock + addQty) else it
            }
            val item = next.find { it.id == itemId }
            state.copy(
                inventory = next,
                snackbarMessage = "Приход +$addQty шт: ${item?.title ?: ""}",
            )
        }
    }

    // --- Schedule & Trainer Mode ---
    fun selectScheduleDay(dayId: String) {
        _uiState.update { it.copy(selectedScheduleDayId = dayId) }
    }

    fun generateSlots() {
        val dayId = _uiState.value.selectedScheduleDayId
        val newSlot = ClassSlot(
            id = "s_${System.currentTimeMillis()}",
            dayId = dayId,
            title = "Функциональный тренинг",
            timeRange = "11:00 – 12:00",
            room = "Зал #2",
            trainerName = "Зарина Каримова",
            trainerAvatarRes = "img_avatar_zarina",
            enrolled = 4,
            capacity = 15,
        )
        _uiState.update {
            it.copy(
                classSlots = it.classSlots + newSlot,
                snackbarMessage = "Сгенерирована сетка слотов на 62 дня вперёд",
            )
        }
    }

    fun toggleCancelSlot(slotId: String) {
        _uiState.update { state ->
            val next = state.classSlots.map {
                if (it.id == slotId) it.copy(isCancelled = !it.isCancelled) else it
            }
            val slot = next.find { it.id == slotId }
            val msg = if (slot?.isCancelled == true) "Слот отменён, клиенты уведомлены" else "Слот восстановлен"
            state.copy(classSlots = next, snackbarMessage = msg)
        }
    }

    fun toggleRosterAttendance(slotId: String, memberId: String) {
        _uiState.update { state ->
            val currentList = state.rosterBySlotId[slotId].orEmpty()
            val updated = currentList.map { m ->
                if (m.id != memberId) m
                else {
                    val nextStatus = when (m.status) {
                        AttendanceStatus.BOOKED -> AttendanceStatus.PRESENT
                        AttendanceStatus.PRESENT -> AttendanceStatus.CANCELLED
                        AttendanceStatus.CANCELLED -> AttendanceStatus.BOOKED
                    }
                    m.copy(status = nextStatus)
                }
            }
            state.copy(rosterBySlotId = state.rosterBySlotId + (slotId to updated))
        }
    }

    // --- Storefront & Photos ---
    fun updateStorefront(address: String, hours: String, gpsEnabled: Boolean, radiusMeters: Int) {
        _uiState.update { state ->
            state.copy(
                storefront = state.storefront.copy(
                    status = StorefrontStatus.DRAFT,
                    districtAndAddress = address,
                    workingHours = hours,
                    gpsCheckEnabled = gpsEnabled,
                    geofenceRadiusMeters = radiusMeters,
                ),
            )
        }
    }

    fun addStorefrontPhotoUri(uriString: String) {
        _uiState.update { state ->
            if (state.storefront.photos.size >= 10) return@update state
            val newPhoto = StorefrontPhoto(
                id = "ph_${System.currentTimeMillis()}",
                caption = "Фото зала ${state.storefront.photos.size + 1}",
                uriString = uriString,
            )
            state.copy(
                storefront = state.storefront.copy(
                    status = StorefrontStatus.DRAFT,
                    photos = state.storefront.photos + newPhoto,
                ),
                snackbarMessage = "Фото добавлено. Витрина перешла в «Черновик»",
            )
        }
    }

    fun sendStorefrontToModeration() {
        _uiState.update { state ->
            state.copy(
                storefront = state.storefront.copy(status = StorefrontStatus.MODERATION),
                snackbarMessage = "Витрина отправлена на модерацию",
            )
        }
    }

    // --- Staff & Broadcasts ---
    fun inviteStaff(email: String, role: StaffRole) {
        val clean = email.trim()
        if (clean.isBlank() || !clean.contains("@")) {
            showMessage("Введите корректный email сотрудника")
            return
        }
        val namePart = clean.substringBefore("@").replace(".", " ")
            .split(" ").joinToString(" ") { it.replaceFirstChar(Char::titlecase) }
        val member = StaffMember(
            id = "st_${System.currentTimeMillis()}",
            name = namePart,
            email = clean,
            role = role,
            specialization = if (role == StaffRole.TRAINER) "Тренер зала" else "Администратор смены",
        )
        _uiState.update {
            it.copy(
                staff = listOf(member) + it.staff,
                snackbarMessage = "Приглашение отправлено на $clean",
            )
        }
    }

    fun sendBroadcast(channel: String, title: String, body: String) {
        if (title.isBlank() || body.isBlank()) {
            showMessage("Заполните заголовок и текст объявления")
            return
        }
        val rec = BroadcastRecord(
            id = "br_${System.currentTimeMillis()}",
            channel = channel,
            title = title.trim(),
            body = body.trim(),
            sentAt = "Сейчас",
            recipientsCount = 342,
        )
        _uiState.update {
            it.copy(
                broadcasts = listOf(rec) + it.broadcasts,
                snackbarMessage = "$channel отправлена (342 получателя)",
            )
        }
    }

    // --- Analytics ---
    fun selectAnalyticsPeriod(period: String) {
        _uiState.update { it.copy(analyticsPeriod = period) }
    }
}
