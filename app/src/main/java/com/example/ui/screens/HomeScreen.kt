package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SportCategory
import com.example.model.StableList
import com.example.model.TurfStation
import com.example.model.UpcomingGame
import com.example.ui.ActiveHomeSheet
import com.example.ui.TurfUiState
import com.example.ui.TurfViewModel
import com.example.ui.components.OptimizedTurfImage
import com.example.ui.formatRupees
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.PlumSurfaceDark
import com.example.ui.theme.RoyalMauve
import com.example.ui.theme.SoftLavenderBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmGold

private val PromoGradientBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF2B1833),
        Color(0xFF553663),
        Color(0xFF744D82)
    )
)

@Composable
fun HomeScreen(
    uiState: TurfUiState,
    onSearchQueryChange: (String) -> Unit,
    onSportSelect: (SportCategory) -> Unit,
    onTurfClick: (String) -> Unit,
    onClaimOfferClick: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenSheet: (ActiveHomeSheet) -> Unit
) {
    val onLocationClick = remember(onOpenSheet) { { onOpenSheet(ActiveHomeSheet.LOCATION_PICKER) } }
    val onNotificationsClick = remember(onOpenSheet) { { onOpenSheet(ActiveHomeSheet.NOTIFICATIONS) } }
    val onFilterClick = remember(onOpenSheet) { { onOpenSheet(ActiveHomeSheet.FILTERS) } }
    val onInviteFriendsClick = remember(onOpenSheet) { { onOpenSheet(ActiveHomeSheet.INVITE_FRIENDS) } }
    val onViewTicketClick = remember(onOpenSheet) { { onOpenSheet(ActiveHomeSheet.VIEW_TICKET) } }
    val onViewMapClick = remember(onOpenSheet) { { onOpenSheet(ActiveHomeSheet.TURF_MAP) } }
    val onSeeAllClick = remember(onOpenSheet) { { onOpenSheet(ActiveHomeSheet.ALL_POPULAR) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepPlum)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "header", contentType = "header") {
                HomeHeaderSection(
                    selectedLocation = uiState.selectedLocation,
                    searchQuery = uiState.searchQuery,
                    selectedSport = uiState.selectedSport,
                    hasUnreadNotifications = uiState.hasUnreadNotifications,
                    onLocationClick = onLocationClick,
                    onMapClick = onViewMapClick,
                    onNotificationsClick = onNotificationsClick,
                    onSearchQueryChange = onSearchQueryChange,
                    onFilterClick = onFilterClick,
                    onSportSelect = onSportSelect
                )
            }

            item(key = "next_game", contentType = "next_game") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(Color.White)
                        .padding(start = 18.dp, end = 18.dp, top = 20.dp)
                ) {
                    NextGameSummaryCard(
                        game = uiState.upcomingGame,
                        invitedCount = uiState.invitedFriendNames.size,
                        onInviteFriendsClick = onInviteFriendsClick,
                        onViewTicketClick = onViewTicketClick
                    )
                }
            }

            item(key = "promo_banner", contentType = "promo_banner") {
                val areaName = remember(uiState.selectedLocation) {
                    uiState.selectedLocation.substringBefore(",")
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    PromoBannerCard(
                        locationArea = areaName,
                        promoClaimed = uiState.promoClaimed,
                        onClaimClick = onClaimOfferClick
                    )
                }
            }

            item(key = "near_you_header", contentType = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(start = 18.dp, end = 10.dp, top = 4.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.turf_stations_near_you),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkDark
                    )
                    Text(
                        text = stringResource(R.string.view_map),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = RoyalMauve,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onViewMapClick)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("home_view_map_button")
                    )
                }
            }

            if (uiState.filteredNearYouStations.isEmpty()) {
                item(key = "empty_stations", contentType = "empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        EmptyStationsCard(onResetFilters = onResetFilters)
                    }
                }
            } else {
                items(
                    items = uiState.filteredNearYouStations,
                    key = { it.id },
                    contentType = { "near_you_card" }
                ) { station ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    ) {
                        NearYouStationCard(
                            station = station,
                            onTurfClick = onTurfClick
                        )
                    }
                }
            }

            item(key = "popular_header", contentType = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(start = 18.dp, end = 10.dp, top = 18.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.popular_stations),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkDark
                    )
                    Text(
                        text = stringResource(R.string.see_all),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = RoyalMauve,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSeeAllClick)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("home_see_all_button")
                    )
                }
            }

            item(key = "popular_carousel", contentType = "popular_carousel") {
                PopularStationsCarousel(
                    stations = uiState.filteredPopularStations,
                    onTurfClick = onTurfClick
                )
            }
        }
    }
}

@Composable
private fun PopularStationsCarousel(
    stations: StableList<TurfStation>,
    onTurfClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(bottom = 12.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(
                items = stations,
                key = { "popular_${it.id}" },
                contentType = { "popular_card" }
            ) { station ->
                PopularStationCard(
                    station = station,
                    onTurfClick = onTurfClick
                )
            }
        }
    }
}

@Composable
private fun HomeHeaderSection(
    selectedLocation: String,
    searchQuery: String,
    selectedSport: SportCategory,
    hasUnreadNotifications: Boolean,
    onLocationClick: () -> Unit,
    onMapClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onSportSelect: (SportCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepPlum)
            .statusBarsPadding()
            .padding(top = 12.dp, bottom = 22.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OptimizedTurfImage(
                drawableRes = R.drawable.img_avatar_user,
                contentDescription = "User avatar",
                targetWidth = 46.dp,
                targetHeight = 46.dp,
                contentScale = ContentScale.Crop,
                placeholderColor = PlumSurfaceDark,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onLocationClick)
                        .padding(vertical = 2.dp, horizontal = 2.dp)
                        .testTag("home_location_selector")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = LavenderAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = selectedLocation,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Change location",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.home_greeting),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = PlumSurfaceDark,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = onMapClick,
                    modifier = Modifier.testTag("home_map_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = "Explore Turf Map",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = PlumSurfaceDark,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("home_notifications_button")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        if (hasUnreadNotifications) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(LavenderAccent)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .height(54.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            color = InkDark
                        ),
                        cursorBrush = SolidColor(RoyalMauve),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.testTag("home_clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = InkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onFilterClick,
                    modifier = Modifier.testTag("home_filter_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(RoyalMauve),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Filter turfs",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = TurfViewModel.sportCategories,
                key = { it.name },
                contentType = { "sport_category" }
            ) { category ->
                SportCategoryItem(
                    category = category,
                    isSelected = category == selectedSport,
                    onSportSelect = onSportSelect
                )
            }
        }
    }
}

@Composable
private fun SportCategoryItem(
    category: SportCategory,
    isSelected: Boolean,
    onSportSelect: (SportCategory) -> Unit
) {
    val onClick = remember(category, onSportSelect) { { onSportSelect(category) } }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("sport_category_${category.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) RoyalMauve else PlumSurfaceDark),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.label,
                tint = Color.White,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = category.label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f)
        )
    }
}

@Composable
private fun NextGameSummaryCard(
    game: UpcomingGame,
    invitedCount: Int,
    onInviteFriendsClick: () -> Unit,
    onViewTicketClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SubtleBorder),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftLavenderBg,
                    modifier = Modifier
                        .width(62.dp)
                        .height(70.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = game.dayOfWeek,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InkMuted
                        )
                        Text(
                            text = game.dayNumber,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = InkDark
                        )
                        Text(
                            text = game.month,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InkMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftLavenderBg
                    ) {
                        Text(
                            text = stringResource(R.string.your_next_game),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = RoyalMauve,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = game.sportTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = game.venueSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = SubtleBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = RoyalMauve,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = game.timeRange,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = InkSubtle
                    )
                }

                Box(modifier = Modifier.width(96.dp).height(28.dp)) {
                    val avatars = remember {
                        listOf(
                            R.drawable.img_avatar_player1,
                            R.drawable.img_avatar_player2,
                            R.drawable.img_avatar_player3,
                            R.drawable.img_avatar_user
                        )
                    }
                    avatars.forEachIndexed { idx, resId ->
                        OptimizedTurfImage(
                            drawableRes = resId,
                            contentDescription = null,
                            targetWidth = 28.dp,
                            targetHeight = 28.dp,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .offset(x = (idx * 16).dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = 64.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(DeepPlum)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+${game.extraPlayersCount + invitedCount}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftLavenderBg,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onInviteFriendsClick)
                        .testTag("home_invite_friends_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GroupAdd,
                            contentDescription = null,
                            tint = InkDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.invite_friends),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                            color = InkDark
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RoyalMauve,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onViewTicketClick)
                        .testTag("home_view_ticket_button")
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.view_ticket),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoBannerCard(
    locationArea: String,
    promoClaimed: Boolean,
    onClaimClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(PromoGradientBrush)
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.16f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.limited_time_offer),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Save 50% in $locationArea!",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Use code ",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                    color = Color.White.copy(alpha = 0.88f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "TAMBARAM50",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = " at checkout to save",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "50% on turf bookings in this area.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                color = Color.White.copy(alpha = 0.88f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Glassmorphic pill CTA: semi-transparent white fill, 1.dp translucent white border, zero shadow & zero blur
            Surface(
                shape = RoundedCornerShape(50),
                color = if (promoClaimed) Color.White.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.18f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (promoClaimed) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.35f)
                ),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onClaimClick)
                    .testTag("home_claim_offer_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (promoClaimed) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = if (promoClaimed) "Offer Applied" else stringResource(R.string.claim_offer),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun NearYouStationCard(
    station: TurfStation,
    onTurfClick: (String) -> Unit
) {
    val onClick = remember(station.id, onTurfClick) { { onTurfClick(station.id) } }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SubtleBorder),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("turf_card_${station.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OptimizedTurfImage(
                drawableRes = station.thumbnailRes,
                contentDescription = station.name,
                targetWidth = 104.dp,
                targetHeight = 112.dp,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(104.dp)
                    .height(112.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftLavenderBg
                    ) {
                        Text(
                            text = "${formatRupees(station.pricePerHour)}/hr",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = RoyalMauve,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = station.area,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${station.minHours}–${station.maxHours} hrs • ${station.openHours}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp
                        ),
                        color = InkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalMauve,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onClick)
                            .testTag("book_button_${station.id}")
                    ) {
                        Text(
                            text = "Book",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PopularStationCard(
    station: TurfStation,
    onTurfClick: (String) -> Unit
) {
    val onClick = remember(station.id, onTurfClick) { { onTurfClick(station.id) } }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SubtleBorder),
        shadowElevation = 0.dp,
        modifier = Modifier
            .width(232.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("popular_turf_card_${station.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                OptimizedTurfImage(
                    drawableRes = station.thumbnailRes,
                    contentDescription = station.name,
                    targetWidth = 212.dp,
                    targetHeight = 126.dp,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC211428),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = station.rating.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = station.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = station.area,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${formatRupees(station.pricePerHour)}/hr",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkDark
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalMauve,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onClick)
                ) {
                    Text(
                        text = "Book",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStationsCard(onResetFilters: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SoftLavenderBg,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = RoyalMauve,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No matching turf stations",
                style = MaterialTheme.typography.titleMedium,
                color = InkDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Try clearing your search or raising the max hourly price.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onResetFilters,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMauve)
            ) {
                Text("Reset Filters")
            }
        }
    }
}
