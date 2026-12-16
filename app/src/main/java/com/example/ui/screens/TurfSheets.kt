package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TurfRepository
import com.example.model.OpenMatchItem
import com.example.model.SortOption
import com.example.model.StableList
import com.example.model.StableSet
import com.example.model.TurfStation
import com.example.model.UpcomingGame
import com.example.model.toStableList
import com.example.ui.ActiveHomeSheet
import com.example.ui.TurfUiState
import com.example.ui.formatRupees
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.EmeraldFresh
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.RoyalMauve
import com.example.ui.theme.SoftLavenderBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmGold
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookingSlotBottomSheet(
    turf: TurfStation,
    promoClaimed: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        dayLabel: String,
        dayNumber: String,
        monthLabel: String,
        timeSlot: String,
        durationHours: Int,
        applyPromo: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateOptions = remember {
        listOf(
            Triple("SAT", "21", "NOV"),
            Triple("SUN", "22", "NOV"),
            Triple("MON", "23", "NOV"),
            Triple("TUE", "24", "NOV")
        )
    }
    val timeOptions = remember {
        listOf(
            "6:00 – 7:00 PM",
            "7:00 – 8:00 PM",
            "8:00 – 9:00 PM",
            "9:00 – 10:00 PM"
        )
    }

    var selectedDateIndex by remember { mutableIntStateOf(0) }
    var selectedTime by remember { mutableStateOf(timeOptions[1]) }
    var durationHours by remember { mutableIntStateOf(1) }
    var applyPromo by remember { mutableStateOf(promoClaimed) }

    val subtotal = turf.pricePerHour * durationHours
    val discount = if (applyPromo) subtotal / 2 else 0
    val total = subtotal - discount

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Book ${turf.detailTitle}",
                style = MaterialTheme.typography.headlineSmall,
                color = InkDark
            )
            Text(
                text = turf.detailLocation,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Select Date",
                style = MaterialTheme.typography.titleSmall,
                color = InkDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                dateOptions.forEachIndexed { index, (dow, day, month) ->
                    val selected = index == selectedDateIndex
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) DeepPlum else SoftLavenderBg,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedDateIndex = index }
                            .padding(vertical = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dow,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) LavenderAccent else InkMuted
                            )
                            Text(
                                text = day,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (selected) Color.White else InkDark
                            )
                            Text(
                                text = month,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White.copy(alpha = 0.8f) else InkMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Select Time Slot",
                style = MaterialTheme.typography.titleSmall,
                color = InkDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timeOptions.forEach { slot ->
                    FilterChip(
                        selected = slot == selectedTime,
                        onClick = { selectedTime = slot },
                        label = { Text(slot) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMauve,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Duration stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Duration",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark
                    )
                    Text(
                        text = "Allowed ${turf.minHours}–${turf.maxHours} hrs",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = SoftLavenderBg,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (durationHours > turf.minHours) durationHours--
                            }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease hours", tint = InkDark)
                        }
                    }
                    Text(
                        text = "$durationHours hr${if (durationHours > 1) "s" else ""}",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    Surface(
                        shape = CircleShape,
                        color = SoftLavenderBg,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (durationHours < turf.maxHours) durationHours++
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase hours", tint = InkDark)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Promo code row
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftLavenderBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Apply TAMBARAM50",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark
                        )
                        Text(
                            text = "50% off area launch promo",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldFresh
                        )
                    }
                    Switch(
                        checked = applyPromo,
                        onCheckedChange = { applyPromo = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = RoyalMauve)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = SubtleBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Payable",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Text(
                        text = formatRupees(total),
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkDark
                    )
                }

                Button(
                    onClick = {
                        val date = dateOptions[selectedDateIndex]
                        onConfirm(date.first, date.second, date.third, selectedTime, durationHours, applyPromo)
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("confirm_booking_button")
                ) {
                    Text(
                        text = "Confirm Booking",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeModalHost(
    uiState: TurfUiState,
    onDismiss: () -> Unit,
    onSelectLocation: (String) -> Unit,
    onApplyFilters: (Int, SortOption) -> Unit,
    onToggleInviteFriend: (String) -> Unit,
    onToggleJoinMatch: (String) -> Unit,
    onSendMatchMessage: (String, String) -> Unit,
    onOpenTurfDetails: (String) -> Unit
) {
    when (uiState.activeHomeSheet) {
        ActiveHomeSheet.NONE -> Unit

        ActiveHomeSheet.LOCATION_PICKER -> {
            ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("Choose Area", style = MaterialTheme.typography.titleLarge, color = InkDark)
                    Spacer(modifier = Modifier.height(12.dp))
                    TurfRepository.availableLocations.forEach { loc ->
                        val selected = loc == uiState.selectedLocation
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) SoftLavenderBg else Color.White,
                            border = BorderStroke(1.dp, if (selected) RoyalMauve else SubtleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectLocation(loc) }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = RoyalMauve)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(loc, style = MaterialTheme.typography.titleSmall, color = InkDark)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = RoyalMauve)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        ActiveHomeSheet.FILTERS -> {
            var tempMaxPrice by remember(uiState.maxPriceFilter) { mutableIntStateOf(uiState.maxPriceFilter) }
            var tempSort by remember(uiState.sortOption) { mutableStateOf(uiState.sortOption) }

            ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("Filter & Sort", style = MaterialTheme.typography.titleLarge, color = InkDark)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Max Hourly Rate: ${formatRupees(tempMaxPrice)}/hr",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark
                    )
                    Slider(
                        value = tempMaxPrice.toFloat(),
                        onValueChange = { tempMaxPrice = (it / 50f).roundToInt() * 50 },
                        valueRange = 600f..1500f,
                        colors = SliderDefaults.colors(
                            thumbColor = RoyalMauve,
                            activeTrackColor = RoyalMauve
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Sort By", style = MaterialTheme.typography.titleSmall, color = InkDark)
                    Spacer(modifier = Modifier.height(8.dp))

                    SortOption.entries.forEach { option ->
                        val selected = option == tempSort
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SoftLavenderBg else Color.White,
                            border = BorderStroke(1.dp, if (selected) RoyalMauve else SubtleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { tempSort = option }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(option.label, style = MaterialTheme.typography.bodyMedium, color = InkDark)
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = RoyalMauve)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onApplyFilters(tempMaxPrice, tempSort) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("Apply Filters")
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        ActiveHomeSheet.VIEW_TICKET -> {
            TicketPassSheet(game = uiState.upcomingGame, onDismiss = onDismiss)
        }

        ActiveHomeSheet.INVITE_FRIENDS -> {
            InviteFriendsSheet(
                invitedNames = uiState.invitedFriendNames,
                onToggleFriend = onToggleInviteFriend,
                onDismiss = onDismiss
            )
        }

        ActiveHomeSheet.OPEN_GAMES_CHAT -> {
            OpenGamesChatSheet(
                matches = uiState.openMatches,
                onToggleJoin = onToggleJoinMatch,
                onSendMessage = onSendMatchMessage,
                onDismiss = onDismiss
            )
        }

        ActiveHomeSheet.TURF_MAP -> {
            val mapStations = remember(uiState.allFilteredStations, uiState.allStations) {
                uiState.allFilteredStations.ifEmpty { uiState.allStations }.toStableList()
            }
            TurfMapSheet(
                stations = mapStations,
                onOpenDetails = { id ->
                    onDismiss()
                    onOpenTurfDetails(id)
                },
                onDismiss = onDismiss
            )
        }

        ActiveHomeSheet.NOTIFICATIONS -> {
            ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Notifications", style = MaterialTheme.typography.titleLarge, color = InkDark)
                    NotificationRow("Match Reminder", "Your 5-a-side at SwiftPlay starts Sat 7:00 PM.")
                    NotificationRow("50% Launch Code", "TAMBARAM50 is active for venues in Tambaram.")
                    NotificationRow("New Slot Alert", "GreenField Turf Hub opened 8 PM slots tonight.")
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        ActiveHomeSheet.ALL_POPULAR -> {
            ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("All Popular Stations", style = MaterialTheme.typography.titleLarge, color = InkDark)
                    Spacer(modifier = Modifier.height(10.dp))
                    val sortedPopular = remember(uiState.allStations) {
                        uiState.allStations.sortedByDescending { it.rating }.toStableList()
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(380.dp)
                    ) {
                        items(
                            items = sortedPopular,
                            key = { it.id },
                            contentType = { "popular_sheet_item" }
                        ) { station ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SoftLavenderBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        onDismiss()
                                        onOpenTurfDetails(station.id)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(station.name, style = MaterialTheme.typography.titleMedium, color = InkDark)
                                        Text("${station.area} • ★ ${station.rating}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                    }
                                    Text(
                                        text = "${formatRupees(station.pricePerHour)}/hr",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = RoyalMauve
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TicketPassSheet(game: UpcomingGame, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Match Entry Pass", style = MaterialTheme.typography.titleLarge, color = InkDark)
            Spacer(modifier = Modifier.height(4.dp))
            Text(game.venueSubtitle, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            Spacer(modifier = Modifier.height(16.dp))

            // Crisp deterministic QR pattern drawn via Canvas
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SoftLavenderBg,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.size(170.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    val grid = 9
                    val cell = size.width / grid
                    val pattern = listOf(
                        1,1,1,0,1,0,1,1,1,
                        1,0,1,1,0,1,1,0,1,
                        1,1,1,0,1,1,1,1,1,
                        0,1,0,1,0,1,0,0,0,
                        1,0,1,1,1,0,1,1,0,
                        0,1,0,0,1,1,0,1,1,
                        1,1,1,0,1,0,1,0,1,
                        1,0,1,1,0,1,0,1,0,
                        1,1,1,0,1,1,1,0,1
                    )
                    for (r in 0 until grid) {
                        for (c in 0 until grid) {
                            if (pattern[r * grid + c] == 1) {
                                drawRect(
                                    color = DeepPlum,
                                    topLeft = Offset(c * cell, r * cell),
                                    size = Size(cell * 0.88f, cell * 0.88f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Code: ${game.ticketCode}",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalMauve
            )
            Text(
                text = "${game.dayOfWeek}, ${game.dayNumber} ${game.month} • ${game.timeRange}",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSubtle
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Done")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InviteFriendsSheet(
    invitedNames: StableSet<String>,
    onToggleFriend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val squad = remember { listOf("Rohan K.", "Karthik R.", "Praveen V.", "Surya M.") }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text("Invite Squad", style = MaterialTheme.typography.titleLarge, color = InkDark)
            Text("Tap players to send a pitch invite link", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            Spacer(modifier = Modifier.height(14.dp))

            squad.forEach { friend ->
                val invited = friend in invitedNames
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (invited) SoftLavenderBg else Color.White,
                    border = BorderStroke(1.dp, if (invited) RoyalMauve else SubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleFriend(friend) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(friend, style = MaterialTheme.typography.titleSmall, color = InkDark)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (invited) RoyalMauve else SoftLavenderBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (invited) Icons.Rounded.Check else Icons.Rounded.Share,
                                    contentDescription = null,
                                    tint = if (invited) Color.White else RoyalMauve,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (invited) "Invited" else "Invite",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (invited) Color.White else RoyalMauve
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Done")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OpenGamesChatSheet(
    matches: StableList<OpenMatchItem>,
    onToggleJoin: (String) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var draftMessage by remember { mutableStateOf("") }
    var activeChatMatchId by remember { mutableStateOf(matches.firstOrNull()?.id ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text("Open Games & Squad Chat", style = MaterialTheme.typography.titleLarge, color = InkDark)
            Text("Join nearby matches or drop a message to hosts", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            Spacer(modifier = Modifier.height(12.dp))

            matches.forEach { match ->
                val isChatTarget = match.id == activeChatMatchId
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isChatTarget) SoftLavenderBg else Color.White,
                    border = BorderStroke(1.dp, if (isChatTarget) RoyalMauve else SubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { activeChatMatchId = match.id }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(match.title, style = MaterialTheme.typography.titleSmall, color = InkDark)
                                Text(
                                    text = "${match.turfName} • ${match.timeSlot}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (match.isJoined) EmeraldFresh else RoyalMauve,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onToggleJoin(match.id) }
                            ) {
                                Text(
                                    text = if (match.isJoined) "Joined" else "${match.spotsLeft} spots",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${match.hostName}: ${match.lastChatMessage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSubtle
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draftMessage,
                    onValueChange = { draftMessage = it },
                    placeholder = { Text("Message match host...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = DeepPlum,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            onSendMessage(activeChatMatchId, draftMessage)
                            draftMessage = ""
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TurfMapSheet(
    stations: StableList<TurfStation>,
    onOpenDetails: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStation by remember(stations) { mutableStateOf(stations.firstOrNull()) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text("Tambaram Turf Map", style = MaterialTheme.typography.titleLarge, color = InkDark)
            Text("Tap any price pin to inspect and book", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            Spacer(modifier = Modifier.height(12.dp))

            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFF3EFF8))
            ) {
                val mapWidthPx = constraints.maxWidth.toFloat()
                val mapHeightPx = constraints.maxHeight.toFloat()

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Stylised neighborhood roads & park zones
                    drawRect(
                        color = Color(0xFFE3F2EA),
                        topLeft = Offset(size.width * 0.52f, size.height * 0.14f),
                        size = Size(size.width * 0.36f, size.height * 0.38f)
                    )
                    val roadColor = Color.White
                    drawLine(
                        color = roadColor,
                        start = Offset(0f, size.height * 0.35f),
                        end = Offset(size.width, size.height * 0.52f),
                        strokeWidth = 14f
                    )
                    drawLine(
                        color = roadColor,
                        start = Offset(size.width * 0.42f, 0f),
                        end = Offset(size.width * 0.58f, size.height),
                        strokeWidth = 14f
                    )
                    drawLine(
                        color = LavenderAccent.copy(alpha = 0.65f),
                        start = Offset(0f, size.height * 0.72f),
                        end = Offset(size.width, size.height * 0.64f),
                        strokeWidth = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
                    )
                }

                stations.forEach { station ->
                    val isSelected = selectedStation?.id == station.id
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) DeepPlum else Color.White,
                        shadowElevation = 0.dp,
                        border = BorderStroke(1.dp, if (isSelected) DeepPlum else RoyalMauve),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset {
                                IntOffset(
                                    x = (station.mapXFraction * (mapWidthPx - 140f).coerceAtLeast(100f)).roundToInt(),
                                    y = (station.mapYFraction * (mapHeightPx - 80f).coerceAtLeast(60f)).roundToInt()
                                )
                            }
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedStation = station }
                    ) {
                        Text(
                            text = formatRupees(station.pricePerHour),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) Color.White else DeepPlum,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            selectedStation?.let { station ->
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SoftLavenderBg,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(station.name, style = MaterialTheme.typography.titleMedium, color = InkDark)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = WarmGold, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${station.rating} • ${station.distanceKm} km away",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                        }
                        Button(
                            onClick = { onOpenDetails(station.id) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMauve)
                        ) {
                            Text("View Turf")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun NotificationRow(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftLavenderBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkDark)
            Spacer(modifier = Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }
    }
}
