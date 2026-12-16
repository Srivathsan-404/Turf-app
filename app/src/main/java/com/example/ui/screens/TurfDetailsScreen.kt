package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FacilityIconType
import com.example.model.TurfFacility
import com.example.model.TurfStation
import com.example.ui.components.OptimizedTurfImage
import com.example.ui.formatRupees
import com.example.ui.theme.CoralHeart
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.RoyalMauve
import com.example.ui.theme.SoftLavenderBg
import com.example.ui.theme.SoftLavenderSurface
import com.example.ui.theme.SubtleBorder

@Composable
fun TurfDetailsScreen(
    turf: TurfStation,
    isFavorite: Boolean,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDirectionsClick: () -> Unit,
    onBookNowClick: () -> Unit
) {
    var showVenuePanoramaDialog by remember { mutableStateOf(false) }

    val heartColor by animateColorAsState(
        targetValue = if (isFavorite) CoralHeart else InkDark,
        label = "favorite_heart_color"
    )

    val facilityRows = remember(turf.facilities) { turf.facilities.chunked(3) }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftLavenderBg,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("details_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = InkDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.turf_details_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = InkDark
                )

                Surface(
                    shape = CircleShape,
                    color = SoftLavenderBg,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("details_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Toggle favorite",
                            tint = heartColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepPlum,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onBookNowClick)
                        .testTag("details_book_now_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 28.dp, end = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.book_now),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(LavenderAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = DeepPlum,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "hero", contentType = "hero") {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    OptimizedTurfImage(
                        drawableRes = turf.heroImageRes,
                        contentDescription = turf.detailTitle,
                        targetWidth = maxWidth,
                        targetHeight = 236.dp,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, SubtleBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .size(48.dp)
                    ) {
                        IconButton(
                            onClick = { showVenuePanoramaDialog = true },
                            modifier = Modifier.testTag("details_venue_overview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = "Venue pitch overview",
                                tint = InkDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            item(key = "info_header", contentType = "info_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SoftLavenderBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = RoyalMauve,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = turf.rating.toString(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = InkDark
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SoftLavenderBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = RoyalMauve,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${turf.distanceKm} km away",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = InkSubtle
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DeepPlum,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onDirectionsClick)
                                .testTag("details_directions_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Directions,
                                    contentDescription = null,
                                    tint = LavenderAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Get Directions",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = turf.detailTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkDark
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = turf.detailLocation,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                            color = InkMuted
                        )
                    }
                }
            }

            item(key = "divider", contentType = "divider") {
                HorizontalDivider(color = SubtleBorder, thickness = 1.dp)
            }

            item(key = "social_price", contentType = "social_price") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.width(74.dp).height(34.dp)) {
                            val avatars = remember {
                                listOf(
                                    R.drawable.img_avatar_player1,
                                    R.drawable.img_avatar_player2,
                                    R.drawable.img_avatar_player3
                                )
                            }
                            avatars.forEachIndexed { index, avatarRes ->
                                OptimizedTurfImage(
                                    drawableRes = avatarRes,
                                    contentDescription = null,
                                    targetWidth = 34.dp,
                                    targetHeight = 34.dp,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .offset(x = (index * 20).dp)
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Color.White, CircleShape)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = turf.bookedCountLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = InkDark
                            )
                            Text(
                                text = "Have Booked",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = InkMuted
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatRupees(turf.pricePerHour),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = InkDark
                        )
                        Text(
                            text = " /hr",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }
            }

            item(key = "about_facilities", contentType = "facilities_grid") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.about_this_turf),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkDark
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        facilityRows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { facility ->
                                    FacilityCard(
                                        facility = facility,
                                        modifier = Modifier.weight(1f)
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

    if (showVenuePanoramaDialog) {
        AlertDialog(
            onDismissRequest = { showVenuePanoramaDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "${turf.detailTitle} Pitch Info",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark
                )
            },
            text = {
                Text(
                    text = "Supported sports: ${turf.sports.joinToString(", ") { it.label }}.\nHours: ${turf.openHours} (${turf.minHours}–${turf.maxHours} hrs per slot).\nAll facilities inspected for evening floodlit play.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSubtle
                )
            },
            confirmButton = {
                TextButton(onClick = { showVenuePanoramaDialog = false }) {
                    Text("Got it", color = RoyalMauve, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun FacilityCard(
    facility: TurfFacility,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SoftLavenderSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        shadowElevation = 0.dp,
        modifier = modifier.height(124.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (facility.iconType == FacilityIconType.PARKING) {
                    Text(
                        text = "P",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoyalMauve
                    )
                } else {
                    val icon = when (facility.iconType) {
                        FacilityIconType.DIMENSIONS -> Icons.Rounded.OpenInFull
                        FacilityIconType.TURF_SURFACE -> Icons.Rounded.Bolt
                        FacilityIconType.CAPACITY -> Icons.Rounded.Groups
                        FacilityIconType.BOUNDARY_NET -> Icons.Rounded.GridView
                        FacilityIconType.FLOODLIGHTS -> Icons.Rounded.Lightbulb
                        FacilityIconType.PARKING -> Icons.Rounded.LocalParking
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = facility.label,
                        tint = RoyalMauve,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = facility.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = InkDark,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
