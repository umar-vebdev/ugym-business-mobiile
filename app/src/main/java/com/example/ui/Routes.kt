package com.example.ui

import kotlinx.serialization.Serializable

object Routes {
    const val AUTH = "auth"
    const val CREATE_COMPANY = "create_company"
    const val RECEPTION = "reception"
    const val CLIENTS = "clients"
    const val CLIENT_360 = "client_360/{clientId}"
    const val POS = "pos"
    const val SCHEDULE = "schedule"
    const val MORE = "more"
    const val KIOSK_QR = "kiosk_qr"
    const val TRAINER_MODE = "trainer_mode"
    const val ANALYTICS = "analytics"
    const val STOREFRONT = "storefront"
    const val TARIFFS = "tariffs"
    const val STAFF_BROADCASTS = "staff_broadcasts/{initialTab}"

    fun client360(clientId: String): String = "client_360/$clientId"
    fun staffBroadcasts(initialTab: Int = 0): String = "staff_broadcasts/$initialTab"
}
