package com.example.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.example.data.TurfRepository
import com.example.model.BookingDraft
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.GameInvite
import com.example.model.InviteStatus
import com.example.model.OpenMatchItem
import com.example.model.PaymentMethod
import com.example.model.SortOption
import com.example.model.SportCategory
import com.example.model.StableList
import com.example.model.StableSet
import com.example.model.TimeSlotOption
import com.example.model.TurfStation
import com.example.model.UpcomingGame
import com.example.model.stableListOf
import com.example.model.toStableList
import com.example.model.toStableSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.NumberFormat
import java.util.Locale

@Immutable
enum class ActiveHomeSheet {
    NONE,
    LOCATION_PICKER,
    FILTERS,
    NOTIFICATIONS,
    INVITE_FRIENDS,
    VIEW_TICKET,
    OPEN_GAMES_CHAT,
    TURF_MAP,
    ALL_POPULAR
}

@Immutable
data class TurfUiState(
    val selectedLocation: String = TurfRepository.availableLocations.first(),
    val searchQuery: String = "",
    val selectedSport: SportCategory = SportCategory.FOOTBALL,
    val maxPriceFilter: Int = 1500,
    val sortOption: SortOption = SortOption.NEAREST,
    val allStations: StableList<TurfStation> = TurfRepository.turfStations,
    val filteredNearYouStations: StableList<TurfStation> = TurfRepository.turfStations.filter { it.isNearYou }.toStableList(),
    val filteredPopularStations: StableList<TurfStation> = TurfRepository.turfStations.filter { it.isPopular || it.rating >= 4.8 }.toStableList(),
    val allFilteredStations: StableList<TurfStation> = TurfRepository.turfStations,
    val favoriteTurfIds: StableSet<String> = StableSet(setOf("grand_slam")),
    val promoClaimed: Boolean = false,
    val upcomingGame: UpcomingGame = TurfRepository.initialUpcomingGame,
    val bookingDraft: BookingDraft = BookingDraft(),
    val openMatches: StableList<OpenMatchItem> = TurfRepository.initialOpenMatches,
    val chatThreads: StableList<ChatThread> = TurfRepository.initialChatThreads,
    val gameInvites: StableList<GameInvite> = TurfRepository.initialGameInvites,
    val socialSearchQuery: String = "",
    val socialActiveTab: Int = 0,
    val showTicketOverlay: Boolean = false,
    val activeHomeSheet: ActiveHomeSheet = ActiveHomeSheet.NONE,
    val invitedFriendNames: StableSet<String> = StableSet(emptySet()),
    val hasUnreadNotifications: Boolean = true
)

class TurfViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TurfUiState())
    val uiState: StateFlow<TurfUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            recomputeFilteredLists(state.copy(searchQuery = query))
        }
    }

    fun selectSport(sport: SportCategory) {
        _uiState.update { state ->
            if (state.selectedSport == sport) state
            else recomputeFilteredLists(state.copy(selectedSport = sport))
        }
    }

    fun selectLocation(location: String) {
        _uiState.update {
            it.copy(
                selectedLocation = location,
                activeHomeSheet = ActiveHomeSheet.NONE
            )
        }
    }

    fun updateFilters(maxPrice: Int, sortOption: SortOption) {
        _uiState.update { state ->
            recomputeFilteredLists(
                state.copy(
                    maxPriceFilter = maxPrice,
                    sortOption = sortOption,
                    activeHomeSheet = ActiveHomeSheet.NONE
                )
            )
        }
    }

    fun resetFilters() {
        _uiState.update { state ->
            recomputeFilteredLists(
                state.copy(
                    searchQuery = "",
                    selectedSport = SportCategory.FOOTBALL,
                    maxPriceFilter = 1500,
                    sortOption = SortOption.NEAREST
                )
            )
        }
    }

    fun claimPromoOffer() {
        _uiState.update {
            it.copy(
                promoClaimed = true,
                bookingDraft = it.bookingDraft.copy(applyPromo = true)
            )
        }
    }

    fun toggleFavorite(turfId: String) {
        _uiState.update { state ->
            val current = state.favoriteTurfIds.items
            val updated = if (turfId in current) current - turfId else current + turfId
            state.copy(favoriteTurfIds = updated.toStableSet())
        }
    }

    fun setTicketOverlayVisible(visible: Boolean) {
        _uiState.update { it.copy(showTicketOverlay = visible) }
    }

    fun openHomeSheet(sheet: ActiveHomeSheet) {
        _uiState.update {
            it.copy(
                activeHomeSheet = sheet,
                hasUnreadNotifications = if (sheet == ActiveHomeSheet.NOTIFICATIONS) false else it.hasUnreadNotifications
            )
        }
    }

    fun dismissHomeSheet() {
        _uiState.update { it.copy(activeHomeSheet = ActiveHomeSheet.NONE) }
    }

    fun setSocialTab(tabIndex: Int) {
        _uiState.update { it.copy(socialActiveTab = tabIndex) }
    }

    fun updateSocialSearch(query: String) {
        _uiState.update { it.copy(socialSearchQuery = query) }
    }

    fun markChatRead(chatId: String) {
        _uiState.update { state ->
            val updated = state.chatThreads.map { thread ->
                if (thread.id == chatId && thread.unreadCount > 0) {
                    thread.copy(unreadCount = 0, isReadByAll = true)
                } else {
                    thread
                }
            }.toStableList()
            state.copy(chatThreads = updated)
        }
    }

    fun sendChatMessage(chatId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val updated = state.chatThreads.map { thread ->
                if (thread.id == chatId) {
                    val newMsg = ChatMessage(
                        id = "msg_${System.currentTimeMillis()}_${thread.messages.size}",
                        senderName = "You",
                        text = trimmed,
                        timestamp = "Just Now",
                        isFromMe = true
                    )
                    thread.copy(
                        unreadCount = 0,
                        lastMessagePreview = trimmed,
                        timestamp = "Just Now",
                        isReadByAll = true,
                        messages = (thread.messages + newMsg).toStableList()
                    )
                } else {
                    thread
                }
            }.toStableList()
            state.copy(chatThreads = updated)
        }
    }

    fun shareTurfPassToChat(chatId: String) {
        _uiState.update { state ->
            val game = state.upcomingGame
            val passSummary = "${game.venueSubtitle} • ${game.dayOfWeek}, ${game.dayNumber} ${game.month} (${game.timeRange})"
            val updated = state.chatThreads.map { thread ->
                if (thread.id == chatId) {
                    val newMsg = ChatMessage(
                        id = "pass_${System.currentTimeMillis()}",
                        senderName = "You",
                        text = "Shared Turf Pass ${game.ticketCode}",
                        timestamp = "Just Now",
                        isFromMe = true,
                        attachedPassCode = game.ticketCode,
                        attachedPassSummary = passSummary
                    )
                    thread.copy(
                        unreadCount = 0,
                        lastMessagePreview = "Shared Turf Pass ${game.ticketCode}",
                        timestamp = "Just Now",
                        isReadByAll = true,
                        messages = (thread.messages + newMsg).toStableList()
                    )
                } else {
                    thread
                }
            }.toStableList()
            state.copy(chatThreads = updated)
        }
    }

    fun respondToInvite(inviteId: String, accepted: Boolean) {
        _uiState.update { state ->
            val updated = state.gameInvites.map { invite ->
                if (invite.id == inviteId) {
                    invite.copy(status = if (accepted) InviteStatus.ACCEPTED else InviteStatus.DECLINED)
                } else {
                    invite
                }
            }.toStableList()
            state.copy(gameInvites = updated)
        }
    }

    fun toggleFriendInvite(name: String) {
        _uiState.update { state ->
            val current = state.invitedFriendNames.items
            val updated = if (name in current) current - name else current + name
            state.copy(invitedFriendNames = updated.toStableSet())
        }
    }

    fun toggleJoinOpenMatch(matchId: String) {
        _uiState.update { state ->
            val updated = state.openMatches.map { item ->
                if (item.id == matchId) {
                    val nowJoined = !item.isJoined
                    item.copy(
                        isJoined = nowJoined,
                        spotsLeft = if (nowJoined) (item.spotsLeft - 1).coerceAtLeast(0) else item.spotsLeft + 1
                    )
                } else {
                    item
                }
            }.toStableList()
            state.copy(openMatches = updated)
        }
    }

    fun sendOpenMatchMessage(matchId: String, message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val updated = state.openMatches.map { item ->
                if (item.id == matchId) {
                    item.copy(lastChatMessage = "You: $trimmed")
                } else {
                    item
                }
            }.toStableList()
            state.copy(openMatches = updated)
        }
    }

    fun startBookingDraft(turfId: String) {
        _uiState.update { state ->
            state.copy(
                bookingDraft = state.bookingDraft.copy(
                    turfId = turfId,
                    applyPromo = state.promoClaimed
                )
            )
        }
    }

    fun saveSlotSelection(
        turfId: String,
        dayOfWeek: String,
        dayOfMonth: Int,
        monthShort: String,
        monthName: String,
        year: Int,
        timeSlot: TimeSlotOption,
        peopleCount: Int
    ) {
        _uiState.update { state ->
            state.copy(
                bookingDraft = state.bookingDraft.copy(
                    turfId = turfId,
                    dayOfWeek = dayOfWeek,
                    dayOfMonth = dayOfMonth,
                    monthShort = monthShort,
                    monthName = monthName,
                    year = year,
                    timeSlot = timeSlot,
                    peopleCount = peopleCount,
                    applyPromo = state.bookingDraft.applyPromo || state.promoClaimed
                )
            )
        }
    }

    fun updateCheckoutOptions(
        applyPromo: Boolean,
        paymentMethod: PaymentMethod,
        upiId: String
    ) {
        _uiState.update { state ->
            state.copy(
                promoClaimed = state.promoClaimed || applyPromo,
                bookingDraft = state.bookingDraft.copy(
                    applyPromo = applyPromo,
                    paymentMethod = paymentMethod,
                    upiId = upiId
                )
            )
        }
    }

    fun finalizeDraftBooking(): UpcomingGame {
        val state = _uiState.value
        val draft = state.bookingDraft
        val turf = TurfRepository.getTurfById(draft.turfId)
        val baseTotal = turf.pricePerHour * draft.timeSlot.durationHours
        val discount = if (draft.applyPromo) baseTotal / 2 else 0
        val platformFee = 40
        val totalPaid = (baseTotal - discount) + platformFee
        val codeSuffix = (10000..99999).random()
        val initials = turf.detailTitle
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "TP" }

        val newGame = UpcomingGame(
            id = "booking_${turf.id}_$codeSuffix",
            turfId = turf.id,
            dayOfWeek = draft.dayOfWeek.uppercase(Locale.getDefault()),
            dayNumber = draft.dayOfMonth.toString().padStart(2, '0'),
            month = draft.monthShort.uppercase(Locale.getDefault()),
            sportTitle = "${state.selectedSport.label} · ${draft.timeSlot.durationHours}hr Session",
            venueSubtitle = turf.name,
            timeRange = draft.timeSlot.passTimeLabel,
            extraPlayersCount = (draft.peopleCount - 4).coerceAtLeast(1),
            ticketCode = "#$initials-$codeSuffix",
            playerCount = draft.peopleCount,
            totalPaid = totalPaid,
            locationLabel = turf.detailLocation,
            latitude = turf.latitude,
            longitude = turf.longitude,
            thumbnailRes = turf.thumbnailRes
        )

        _uiState.update { current ->
            current.copy(upcomingGame = newGame)
        }
        return newGame
    }

    fun getTurf(turfId: String): TurfStation {
        return TurfRepository.getTurfById(turfId)
    }

    fun getChatThread(chatId: String): ChatThread {
        return _uiState.value.chatThreads.firstOrNull { it.id == chatId }
            ?: _uiState.value.chatThreads.first()
    }

    private fun recomputeFilteredLists(state: TurfUiState): TurfUiState {
        val query = state.searchQuery.trim().lowercase(Locale.getDefault())
        val allFiltered = filterStations(state.allStations, query, state.selectedSport, state.maxPriceFilter, state.sortOption)
        val nearYou = allFiltered.filter { it.isNearYou }.toStableList()
        val popular = allFiltered.filter { it.isPopular || it.rating >= 4.8 }.ifEmpty {
            state.allStations.filter { it.isPopular }
        }.toStableList()
        return state.copy(
            filteredNearYouStations = nearYou,
            filteredPopularStations = popular,
            allFilteredStations = allFiltered
        )
    }

    private fun filterStations(
        source: List<TurfStation>,
        query: String,
        selectedSport: SportCategory,
        maxPriceFilter: Int,
        sortOption: SortOption
    ): StableList<TurfStation> {
        val filtered = source.filter { station ->
            val matchesSport = selectedSport == SportCategory.FOOTBALL || station.sports.contains(selectedSport)
            val matchesQuery = query.isEmpty() ||
                station.name.lowercase(Locale.getDefault()).contains(query) ||
                station.area.lowercase(Locale.getDefault()).contains(query) ||
                station.sports.any { it.label.lowercase(Locale.getDefault()).contains(query) }
            val matchesPrice = station.pricePerHour <= maxPriceFilter
            matchesSport && matchesQuery && matchesPrice
        }
        val sorted = when (sortOption) {
            SortOption.NEAREST -> filtered
            SortOption.TOP_RATED -> filtered.sortedByDescending { it.rating }
            SortOption.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.pricePerHour }
        }
        return sorted.toStableList()
    }

    companion object {
        val sportCategories: StableList<SportCategory> = stableListOf(*SportCategory.entries.toTypedArray())
    }
}

fun formatRupees(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}
