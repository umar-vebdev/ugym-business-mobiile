package com.example.data

object SampleData {
    val branches = listOf(
        Branch(
            id = "b1",
            name = "Titan Fitness · Центр",
            shortName = "Titan · Центр",
            address = "Душанбе, пр. Рудаки 45",
        ),
        Branch(
            id = "b2",
            name = "Titan Fitness · Сомони",
            shortName = "Titan · Сомони",
            address = "Душанбе, ул. Исмоили Сомони 18",
        ),
    )

    val clients = listOf(
        GymClient(
            id = "c1",
            name = "Рустам Саидов",
            phone = "+992 90 123 45 67",
            email = "rustam.saidov@mail.tj",
            hasUGymId = true,
            status = MembershipStatus.ACTIVE,
            membershipTitle = "Безлимит · 1 месяц",
            membershipSummary = "Безлимит 30 дней · до 18 янв",
            remainingLabel = "14 дн",
            avatarResName = "img_avatar_rustam",
            freezeDaysUsed = 0,
            freezeDaysTotal = 7,
            validUntil = "До 12 янв 2027",
        ),
        GymClient(
            id = "c2",
            name = "Фаррух Каримов",
            phone = "+992 93 410 22 80",
            email = "farrukh@mail.tj",
            hasUGymId = false,
            status = MembershipStatus.EXPIRING,
            membershipTitle = "Пакет 12 занятий",
            membershipSummary = "Пакет 12 занятий · до 23 дек",
            remainingLabel = "2 визита",
            freezeDaysUsed = 2,
            freezeDaysTotal = 7,
            validUntil = "До 23 дек 2026",
        ),
        GymClient(
            id = "c3",
            name = "Мадина Назарова",
            phone = "+992 98 701 11 04",
            email = "madina.n@mail.tj",
            hasUGymId = true,
            status = MembershipStatus.FROZEN,
            membershipTitle = "Пакет 12 занятий",
            membershipSummary = "Заморозка до 28 дек",
            remainingLabel = "8 визитов",
            freezeDaysUsed = 4,
            freezeDaysTotal = 7,
            validUntil = "До 28 янв 2027",
        ),
        GymClient(
            id = "c4",
            name = "Алишер Мирзоев",
            phone = "+992 91 800 55 12",
            email = "alisher.m@mail.tj",
            hasUGymId = true,
            status = MembershipStatus.ACTIVE,
            membershipTitle = "Безлимит 30 дней",
            membershipSummary = "Безлимит 30 дн · до 10 янв",
            remainingLabel = "21 дн",
            freezeDaysUsed = 0,
            freezeDaysTotal = 7,
            validUntil = "До 10 янв 2027",
        ),
        GymClient(
            id = "c5",
            name = "Амирхон Назаров",
            phone = "+992 90 554 19 88",
            email = "amirkhon@mail.tj",
            hasUGymId = false,
            status = MembershipStatus.EXPIRING,
            membershipTitle = "Дневной · 12 визитов",
            membershipSummary = "Дневной · 12 визитов · до 25 дек",
            remainingLabel = "3 визита",
            freezeDaysUsed = 1,
            freezeDaysTotal = 7,
            validUntil = "До 25 дек 2026",
        ),
    )

    val paymentRequests = listOf(
        PaymentRequest(
            id = "pr1",
            clientId = "c1",
            clientName = "Рустам Саидов",
            hasUGymId = true,
            tariffTitle = "Безлимит 30 дней",
            expiresIn = "истекает через 4ч 15м",
            priceTjs = 350,
            note = "Оплата наличными или терминалом",
            avatarResName = "img_avatar_rustam",
        ),
        PaymentRequest(
            id = "pr2",
            clientId = "c3",
            clientName = "Мадина Назарова",
            hasUGymId = true,
            tariffTitle = "Пакет 12 занятий",
            expiresIn = "истекает через 11ч 40м",
            priceTjs = 280,
            note = "Заявка из приложения",
        ),
    )

    val visits = listOf(
        VisitEntry(
            id = "v1",
            clientId = "c2",
            clientName = "Фаррух Каримов",
            subtitle = "QR-код зала · осталось 7 визитов",
            timeLabel = "09:42",
            dateLabel = "Сегодня",
            method = "QR зала",
        ),
        VisitEntry(
            id = "v2",
            clientId = "c4",
            clientName = "Алишер Мирзоев",
            subtitle = "Отмечен вручную · Безлимит 30 дн",
            timeLabel = "09:15",
            dateLabel = "Сегодня",
            method = "Вручную",
        ),
        VisitEntry(
            id = "v3",
            clientId = "c1",
            clientName = "Рустам Саидов",
            subtitle = "QR зала · Titan Центр",
            timeLabel = "19:05",
            dateLabel = "17 дек",
            method = "QR зала",
        ),
    )

    val initialPosCart = listOf(
        ReceiptItem(
            id = "ci1",
            title = "Безлимит 30 дней",
            subtitle = "Абонемент · старт с даты оплаты",
            unitPriceTjs = 350,
            quantity = 1,
            isProduct = false,
        ),
        ReceiptItem(
            id = "ci2",
            title = "Протеиновый шейк",
            subtitle = "Товар · 1 шт",
            unitPriceTjs = 25,
            quantity = 1,
            isProduct = true,
        ),
        ReceiptItem(
            id = "ci3",
            title = "Вода 0.5 л",
            subtitle = "Товар · 1 шт",
            unitPriceTjs = 8,
            quantity = 1,
            isProduct = true,
        ),
    )

    val receipts = listOf(
        CompletedReceipt(
            id = "r1",
            number = 1042,
            clientId = "c1",
            clientName = "Рустам Саидов",
            dateLabel = "12 дек",
            summary = "Безлимит 1 мес",
            totalTjs = 350,
            paymentMethod = PaymentMethod.CASH,
        ),
        CompletedReceipt(
            id = "r2",
            number = 1041,
            clientId = "c2",
            clientName = "Фаррух Каримов",
            dateLabel = "11 дек",
            summary = "Пакет 12 занятий + Вода 0.5 л",
            totalTjs = 288,
            paymentMethod = PaymentMethod.TERMINAL,
        ),
        CompletedReceipt(
            id = "r3",
            number = 1040,
            clientId = "c4",
            clientName = "Алишер Мирзоев",
            dateLabel = "10 дек",
            summary = "Протеиновый батончик ×2",
            totalTjs = 50,
            paymentMethod = PaymentMethod.TRANSFER,
        ),
    )

    val tariffs = listOf(
        TariffItem(
            id = "t1",
            title = "Безлимит · 1 месяц",
            codeSpec = "unlimited_time · 30 дн",
            priceTjs = 350,
            isActive = true,
            startRule = "старт с 1-го визита",
        ),
        TariffItem(
            id = "t2",
            title = "Дневной · 12 визитов",
            codeSpec = "mixed · 12 визитов · 07:00–16:00 · 45 дн",
            priceTjs = 240,
            isActive = true,
            startRule = "старт с оплаты",
        ),
        TariffItem(
            id = "t3",
            title = "Пакет 12 занятий",
            codeSpec = "visit_pack · 12 визитов · 60 дн",
            priceTjs = 280,
            isActive = true,
            startRule = "старт с 1-го визита",
        ),
        TariffItem(
            id = "t4",
            title = "Безлимит · 3 месяца",
            codeSpec = "unlimited_time · 90 дн · заморозка 14 дн",
            priceTjs = 920,
            isActive = true,
            startRule = "старт с 1-го визита",
        ),
        TariffItem(
            id = "t5",
            title = "Разовый визит",
            codeSpec = "single_visit · 1 день",
            priceTjs = 35,
            isActive = true,
            startRule = "день покупки",
        ),
    )

    val inventory = listOf(
        InventoryItem("i1", "Вода 0.5 л без газа", stock = 48, priceTjs = 8),
        InventoryItem("i2", "Протеиновый батончик", stock = 5, priceTjs = 25),
        InventoryItem("i3", "Протеиновый шейк", stock = 19, priceTjs = 25),
        InventoryItem("i4", "Изотоник 0.5 л", stock = 22, priceTjs = 14),
        InventoryItem("i5", "Полотенце (аренда)", stock = 30, priceTjs = 10),
        InventoryItem("i6", "Предтренировочный шот", stock = 6, priceTjs = 18),
    )

    val scheduleDays = listOf(
        ScheduleDay("d1", "Сб", "19"),
        ScheduleDay("d2", "Вс", "20"),
        ScheduleDay("d3", "Пн", "21"),
        ScheduleDay("d4", "Вт", "22"),
        ScheduleDay("d5", "Ср", "23"),
    )

    val classSlots = listOf(
        ClassSlot(
            id = "s1",
            dayId = "d3",
            title = "Функциональный тренинг",
            timeRange = "18:30 – 19:30",
            room = "Зал #2",
            trainerName = "Зарина Каримова",
            trainerAvatarRes = "img_avatar_zarina",
            enrolled = 11,
            capacity = 15,
        ),
        ClassSlot(
            id = "s2",
            dayId = "d3",
            title = "Кроссфит WOD",
            timeRange = "20:00 – 21:00",
            room = "Основная зона",
            trainerName = "Тимур Шарипов",
            enrolled = 14,
            capacity = 14,
        ),
        ClassSlot(
            id = "s3",
            dayId = "d4",
            title = "Стретчинг и мобильность",
            timeRange = "17:30 – 18:30",
            room = "Зал #2",
            trainerName = "Зарина Каримова",
            trainerAvatarRes = "img_avatar_zarina",
            enrolled = 9,
            capacity = 12,
        ),
        ClassSlot(
            id = "s4",
            dayId = "d5",
            title = "Силовая база",
            timeRange = "19:00 – 20:00",
            room = "Зал #1",
            trainerName = "Тимур Шарипов",
            enrolled = 10,
            capacity = 14,
        ),
    )

    val classTemplates = listOf(
        ClassTemplate("ct1", "Вт, Чт, Сб · 18:30 (60 мин)", "Функциональный тренинг", 15, true),
        ClassTemplate("ct2", "Пн, Ср, Пт · 20:00 (60 мин)", "Кроссфит WOD", 14, true),
        ClassTemplate("ct3", "Вт, Чт · 17:30 (60 мин)", "Стретчинг и мобильность", 12, true),
    )

    val initialRosterBySlot = mapOf(
        "s1" to listOf(
            RosterMember("rm1", "c1", "Рустам Саидов", "#812", "Безлимит", AttendanceStatus.PRESENT, "img_avatar_rustam"),
            RosterMember("rm2", "c3", "Мадина Рахимова", "#815", "Пакет 12 визитов", AttendanceStatus.BOOKED),
            RosterMember("rm3", "c5", "Амирхон Назаров", "#819", "Отменил заранее", AttendanceStatus.CANCELLED),
        ),
        "s2" to listOf(
            RosterMember("rm4", "c2", "Фаррух Каримов", "#824", "Пакет 12 визитов", AttendanceStatus.PRESENT),
            RosterMember("rm5", "c4", "Алишер Мирзоев", "#827", "Безлимит 30 дн", AttendanceStatus.BOOKED),
        ),
    )

    val staff = listOf(
        StaffMember(
            id = "st1",
            name = "Дильшод Алиев",
            email = "dilshod@titan.tj",
            role = StaffRole.ADMIN,
            specialization = "Старший администратор",
        ),
        StaffMember(
            id = "st2",
            name = "Зарина Каримова",
            email = "zarina@titan.tj",
            role = StaffRole.TRAINER,
            specialization = "Функциональный тренинг · Стретчинг",
            avatarResName = "img_avatar_zarina",
        ),
        StaffMember(
            id = "st3",
            name = "Тимур Шарипов",
            email = "timur@titan.tj",
            role = StaffRole.TRAINER,
            specialization = "Кроссфит WOD · Силовая подготовка",
        ),
    )

    val broadcasts = listOf(
        BroadcastRecord(
            id = "br1",
            channel = "Push в uGym",
            title = "График работы в праздники",
            body = "31 декабря зал работает до 19:00, 1 января — выходной. Ждём вас на тренировках!",
            sentAt = "18 дек · 14:20",
            recipientsCount = 342,
        ),
    )

    val storefront = StorefrontState(
        status = StorefrontStatus.PUBLISHED,
        districtAndAddress = "Душанбе, р-н Исмоили Сомони, пр. Рудаки 45",
        workingHours = "Пн–Вс · 07:00 – 23:00",
        gpsCheckEnabled = true,
        geofenceRadiusMeters = 200,
        photos = listOf(
            StorefrontPhoto("ph1", "Интерьер зала 1", drawableResName = "img_gym_interior_1"),
            StorefrontPhoto("ph2", "Интерьер зала 2", drawableResName = "img_gym_interior_2"),
        ),
    )

    fun analyticsFor(period: String): AnalyticsSnapshot = when (period) {
        "Ноябрь" -> AnalyticsSnapshot(
            period = "Ноябрь",
            revenueTjs = 37600,
            growthPercent = "+9%",
            cashTjs = 21200,
            terminalTjs = 10900,
            transferTjs = 5500,
            qrVisits = 980,
            qrSharePercent = 83,
            manualVisits = 201,
            manualSharePercent = 17,
            expiringSoonCount = 14,
            inactive14DaysCount = 22,
            weeklyRevenueBars = listOf(
                "Н1" to 0.58f,
                "Н2" to 0.72f,
                "Н3" to 0.65f,
                "Н4" to 0.84f,
            ),
        )
        "Квартал" -> AnalyticsSnapshot(
            period = "Квартал",
            revenueTjs = 118450,
            growthPercent = "+18%",
            cashTjs = 66400,
            terminalTjs = 34150,
            transferTjs = 17900,
            qrVisits = 3190,
            qrSharePercent = 85,
            manualVisits = 562,
            manualSharePercent = 15,
            expiringSoonCount = 18,
            inactive14DaysCount = 27,
            weeklyRevenueBars = listOf(
                "Окт" to 0.68f,
                "Ноя" to 0.79f,
                "Дек" to 1.0f,
            ),
        )
        else -> AnalyticsSnapshot(
            period = "Декабрь",
            revenueTjs = 42850,
            growthPercent = "+14%",
            cashTjs = 24100,
            terminalTjs = 12450,
            transferTjs = 6300,
            qrVisits = 1124,
            qrSharePercent = 86,
            manualVisits = 182,
            manualSharePercent = 14,
            expiringSoonCount = 18,
            inactive14DaysCount = 27,
            weeklyRevenueBars = listOf(
                "Н1" to 0.62f,
                "Н2" to 0.78f,
                "Н3" to 0.89f,
                "Н4" to 1.0f,
            ),
        )
    }

    val initialState = UGymUiState(
        branches = branches,
        selectedBranchId = "b1",
        clients = clients,
        paymentRequests = paymentRequests,
        visits = visits,
        selectedPosClientId = "c1",
        posCart = initialPosCart,
        receipts = receipts,
        tariffs = tariffs,
        inventory = inventory,
        scheduleDays = scheduleDays,
        selectedScheduleDayId = "d3",
        classSlots = classSlots,
        classTemplates = classTemplates,
        rosterBySlotId = initialRosterBySlot,
        staff = staff,
        broadcasts = broadcasts,
        storefront = storefront,
    )
}
