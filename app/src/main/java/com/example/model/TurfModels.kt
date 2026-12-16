package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.SportsBaseball
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class StableList<T>(val items: List<T> = emptyList()) : List<T> by items

@Immutable
data class StableSet<T>(val items: Set<T> = emptySet()) : Set<T> by items

fun <T> stableListOf(vararg elements: T): StableList<T> = StableList(elements.toList())

fun <T> List<T>.toStableList(): StableList<T> =
    if (this is StableList<T>) this else StableList(this)

fun <T> Set<T>.toStableSet(): StableSet<T> =
    if (this is StableSet<T>) this else StableSet(this)

@Immutable
enum class SportCategory(
    val label: String,
    val icon: ImageVector
) {
    FOOTBALL("Football", Icons.Rounded.SportsSoccer),
    CRICKET("Cricket", Icons.Rounded.SportsBaseball),
    BASKETBALL("Basketball", Icons.Rounded.SportsBasketball),
    BADMINTON("Badminton", Icons.Rounded.DirectionsRun),
    SWIMMING("Swimming", Icons.Rounded.Pool),
    TENNIS("Tennis", Icons.Rounded.SportsTennis)
}

@Immutable
enum class MapSportFilter(
    val label: String,
    val category: SportCategory?
) {
    ALL("All", null),
    FOOTBALL("Football", SportCategory.FOOTBALL),
    CRICKET("Cricket", SportCategory.CRICKET),
    BADMINTON("Badminton", SportCategory.BADMINTON)
}

@Immutable
enum class FacilityIconType {
    DIMENSIONS,
    TURF_SURFACE,
    CAPACITY,
    PARKING,
    BOUNDARY_NET,
    FLOODLIGHTS
}

@Immutable
data class TurfFacility(
    val label: String,
    val iconType: FacilityIconType
)

@Immutable
data class TurfStation(
    val id: String,
    val name: String,
    val detailTitle: String,
    val area: String,
    val city: String,
    val detailLocation: String,
    val pricePerHour: Int,
    val rating: Double,
    val distanceKm: Double,
    val minHours: Int,
    val maxHours: Int,
    val openHours: String,
    val bookedCountLabel: String,
    @DrawableRes val thumbnailRes: Int,
    @DrawableRes val heroImageRes: Int,
    val sports: StableList<SportCategory>,
    val isNearYou: Boolean,
    val isPopular: Boolean,
    val isMapFeatured: Boolean = false,
    val latitude: Double = 12.9249,
    val longitude: Double = 80.1000,
    val mapXFraction: Float,
    val mapYFraction: Float,
    val facilities: StableList<TurfFacility>
)

@Immutable
data class UpcomingGame(
    val id: String,
    val turfId: String = "apex_arena",
    val dayOfWeek: String,
    val dayNumber: String,
    val month: String,
    val sportTitle: String,
    val venueSubtitle: String,
    val timeRange: String,
    val extraPlayersCount: Int,
    val ticketCode: String,
    val playerCount: Int = 16,
    val totalPaid: Int = 1200,
    val locationLabel: String = "Tambaram, Chennai",
    val latitude: Double = 12.9249,
    val longitude: Double = 80.1000,
    @DrawableRes val thumbnailRes: Int = 0
)

@Immutable
data class OpenMatchItem(
    val id: String,
    val title: String,
    val turfName: String,
    val timeSlot: String,
    val spotsLeft: Int,
    val hostName: String,
    val lastChatMessage: String,
    val isJoined: Boolean = false
)

@Immutable
enum class SortOption(val label: String) {
    NEAREST("Nearest first"),
    TOP_RATED("Top rated"),
    PRICE_LOW_TO_HIGH("Price: low to high")
}

@Immutable
data class TimeSlotOption(
    val id: String,
    val displayLabel: String,
    val passTimeLabel: String,
    val durationHours: Int = 2
)

@Immutable
enum class PaymentMethod(
    val title: String,
    val subtitle: String
) {
    UPI("UPI Instant Pay", "GPay, PhonePe, Paytm or UPI ID"),
    CARD("Credit / Debit Card", "Visa, Mastercard, RuPay"),
    PAY_AT_VENUE("Pay at Turf", "Settle via QR at entrance")
}

@Immutable
data class BookingDraft(
    val turfId: String = "greenfield_hub",
    val dayOfWeek: String = "Wed",
    val dayOfMonth: Int = 16,
    val monthShort: String = "DEC",
    val monthName: String = "December",
    val year: Int = 2026,
    val timeSlot: TimeSlotOption = TimeSlotOption(
        id = "slot_04_06",
        displayLabel = "04:00-06:00",
        passTimeLabel = "16:00-18:00"
    ),
    val peopleCount: Int = 16,
    val applyPromo: Boolean = false,
    val paymentMethod: PaymentMethod = PaymentMethod.UPI,
    val upiId: String = "ajith@okaxis"
)

@Immutable
data class ChatMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val timestamp: String,
    val isFromMe: Boolean,
    val attachedPassCode: String? = null,
    val attachedPassSummary: String? = null
)

@Immutable
data class ChatThread(
    val id: String,
    val name: String,
    @DrawableRes val avatarRes: Int,
    val isOnline: Boolean,
    val unreadCount: Int,
    val lastMessagePreview: String,
    val timestamp: String,
    val isReadByAll: Boolean,
    val messages: StableList<ChatMessage>
)

@Immutable
enum class InviteStatus {
    PENDING,
    ACCEPTED,
    DECLINED
}

@Immutable
data class GameInvite(
    val id: String,
    val inviterName: String,
    @DrawableRes val inviterAvatarRes: Int,
    val sport: SportCategory,
    val turfName: String,
    val dateLabel: String,
    val timeSlot: String,
    val spotsInfo: String,
    val status: InviteStatus = InviteStatus.PENDING
)
