package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.OsrmRouteClient
import com.example.data.OsrmRouteResult
import com.example.data.TurfRepository
import com.example.model.MapSportFilter
import com.example.model.TurfStation
import com.example.ui.components.OptimizedTurfImage
import com.example.ui.formatRupees
import com.example.ui.theme.BookSlotAccent
import com.example.ui.theme.BookSlotDark
import com.example.ui.theme.EmeraldFresh
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.RoyalMauve
import com.example.ui.theme.SoftLavenderBg
import com.example.ui.theme.SoftLavenderSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

// Default user origin in Chennai (Egmore) when GPS permission is denied
private val ChennaiFallbackOrigin = GeoPoint(13.0732, 80.2609)
private val RoutePurpleInt = android.graphics.Color.parseColor("#6C3CE9")
private val RoutePurpleCompose = Color(0xFF6C3CE9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapExploreScreen(
    initialTurfId: String? = null,
    onBackClick: () -> Unit,
    onBookSlotClick: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(MapSportFilter.ALL) }
    var selectedSlotId by remember { mutableStateOf(TurfRepository.slotOptions.first().id) }
    var isTripFollowing by remember { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var userLocationPoint by remember { mutableStateOf<GeoPoint?>(null) }

    val allMapTurfs = remember(initialTurfId) {
        val base = TurfRepository.mapFeaturedTurfs.items
        if (initialTurfId.isNullOrBlank()) {
            base
        } else {
            val target = TurfRepository.getTurfById(initialTurfId)
            if (base.any { it.id == target.id }) base else listOf(target) + base
        }
    }

    val filteredTurfs = remember(allMapTurfs, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        allMapTurfs.filter { turf ->
            val matchesSport = selectedFilter.category == null || turf.sports.contains(selectedFilter.category)
            val matchesQuery = q.isEmpty() ||
                turf.name.lowercase(Locale.getDefault()).contains(q) ||
                turf.area.lowercase(Locale.getDefault()).contains(q) ||
                turf.detailLocation.lowercase(Locale.getDefault()).contains(q)
            matchesSport && matchesQuery
        }
    }

    var selectedTurf by remember(initialTurfId) {
        val requested = initialTurfId?.let { TurfRepository.getTurfById(it) }
        mutableStateOf(requested ?: allMapTurfs.first())
    }

    LaunchedEffect(filteredTurfs) {
        if (filteredTurfs.isNotEmpty() && filteredTurfs.none { it.id == selectedTurf.id }) {
            selectedTurf = filteredTurfs.first()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            userLocationPoint = readBestLastKnownLocation(context)
        }
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            userLocationPoint = readBestLastKnownLocation(context)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val effectiveUserPoint = userLocationPoint ?: ChennaiFallbackOrigin

    var routeResult by remember {
        mutableStateOf(
            OsrmRouteClient.buildFallbackRoute(
                userPoint = effectiveUserPoint,
                turfPoint = GeoPoint(selectedTurf.latitude, selectedTurf.longitude)
            )
        )
    }
    var isFetchingRoute by remember { mutableStateOf(false) }
    var cameraFitTrigger by remember { mutableIntStateOf(0) }

    // Fetch real driving route via OSRM on Dispatchers.IO whenever origin or selected turf changes
    LaunchedEffect(effectiveUserPoint.latitude, effectiveUserPoint.longitude, selectedTurf.id) {
        isFetchingRoute = true
        val turfPoint = GeoPoint(selectedTurf.latitude, selectedTurf.longitude)
        val fetched = OsrmRouteClient.fetchDrivingRoute(
            userPoint = effectiveUserPoint,
            turfPoint = turfPoint
        )
        routeResult = fetched
        isFetchingRoute = false
        if (!isTripFollowing) {
            cameraFitTrigger++
        }
    }

    val mapView = remember(context) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            val base = File(context.cacheDir, "osmdroid")
            osmdroidBasePath = base
            osmdroidTileCache = File(base, "tiles")
        }
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(12.6)
            controller.setCenter(ChennaiFallbackOrigin)
        }
    }

    // Bind MapView lifecycle & lightweight live GPS updates while resumed
    DisposableEffect(lifecycleOwner, mapView, hasLocationPermission) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val updated = GeoPoint(location.latitude, location.longitude)
                userLocationPoint = updated
                if (isTripFollowing) {
                    mapView.controller.animateTo(updated)
                }
            }

            @Deprecated("Deprecated in Android API 29")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }

        @SuppressLint("MissingPermission")
        fun startGpsUpdates() {
            if (!hasLocationPermission || locationManager == null) return
            try {
                readBestLastKnownLocation(context)?.let { userLocationPoint = it }
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        4000L,
                        12f,
                        listener
                    )
                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        5000L,
                        20f,
                        listener
                    )
                }
            } catch (_: Exception) {
                // Keep fallback coordinates safely
            }
        }

        fun stopGpsUpdates() {
            try {
                locationManager?.removeUpdates(listener)
            } catch (_: Exception) {
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    mapView.onResume()
                    startGpsUpdates()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    stopGpsUpdates()
                    mapView.onPause()
                }
                Lifecycle.Event.ON_DESTROY -> {
                    stopGpsUpdates()
                    mapView.onDetach()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            startGpsUpdates()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopGpsUpdates()
        }
    }

    val userRadarDrawable = remember(context) { createUserRadarDrawable(context) }

    // Synchronize route polyline, glowing radar user marker, and turf price pins
    LaunchedEffect(
        filteredTurfs,
        selectedTurf.id,
        routeResult,
        effectiveUserPoint.latitude,
        effectiveUserPoint.longitude,
        mapView
    ) {
        mapView.overlays.clear()

        // 1. Road route Polyline (#6C3CE9 solid or dashed fallback)
        val routeLine = Polyline(mapView).apply {
            setPoints(routeResult.points)
            infoWindow = null
            outlinePaint.color = RoutePurpleInt
            outlinePaint.strokeWidth = 5.5f * density.density
            outlinePaint.strokeCap = Paint.Cap.ROUND
            outlinePaint.strokeJoin = Paint.Join.ROUND
            outlinePaint.isAntiAlias = true
            if (routeResult.isFallback) {
                outlinePaint.pathEffect = DashPathEffect(floatArrayOf(22f, 16f), 0f)
            }
        }
        mapView.overlays.add(routeLine)

        // 2. Turf price pins
        filteredTurfs.forEach { turf ->
            val isSelected = turf.id == selectedTurf.id
            val marker = Marker(mapView).apply {
                position = GeoPoint(turf.latitude, turf.longitude)
                title = turf.name
                infoWindow = null
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = createPricePinDrawable(
                    context = context,
                    priceLabel = "${formatRupees(turf.pricePerHour)}/hr",
                    isSelected = isSelected
                )
                setOnMarkerClickListener { _, _ ->
                    isTripFollowing = false
                    selectedTurf = turf
                    true
                }
            }
            mapView.overlays.add(marker)
        }

        // 3. Glowing blue/purple radar user location marker on top
        val userMarker = Marker(mapView).apply {
            position = effectiveUserPoint
            title = if (hasLocationPermission) "Your Location" else "Egmore, Chennai"
            infoWindow = null
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            icon = userRadarDrawable
        }
        mapView.overlays.add(userMarker)

        mapView.invalidate()
    }

    // Auto-fit camera cleanly to show full route above the collapsed sheet
    LaunchedEffect(cameraFitTrigger, routeResult) {
        if (cameraFitTrigger == 0) return@LaunchedEffect
        val turfPoint = GeoPoint(selectedTurf.latitude, selectedTurf.longitude)
        val allPoints = (routeResult.points + effectiveUserPoint + turfPoint).distinctBy {
            "${it.latitude},${it.longitude}"
        }
        if (allPoints.size >= 2) {
            val bbox = BoundingBox.fromGeoPointsSafe(allPoints)
            val padPx = with(density) { 84.dp.roundToPx() }
            mapView.post {
                if (mapView.width > 0 && mapView.height > 0) {
                    mapView.zoomToBoundingBox(bbox, true, padPx)
                }
            }
        }
    }

    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val sheetPeekHeight = 264.dp + navBottomPadding
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded
        )
    )

    val recenterToGps: () -> Unit = {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            onFeedback("Showing Egmore, Chennai origin — grant GPS for live tracking")
        } else {
            readBestLastKnownLocation(context)?.let { userLocationPoint = it }
        }
        val target = userLocationPoint ?: ChennaiFallbackOrigin
        isTripFollowing = true
        mapView.controller.animateTo(target)
        mapView.controller.setZoom(16.2)
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = sheetPeekHeight,
        sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        sheetContainerColor = Color.White,
        sheetContentColor = InkDark,
        sheetShadowElevation = 0.dp,
        sheetTonalElevation = 0.dp,
        sheetDragHandle = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(4.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFD6D0DF))
                )
            }
        },
        sheetContent = {
            RapidoTurfBottomSheetContent(
                turf = selectedTurf,
                route = routeResult,
                isFetchingRoute = isFetchingRoute,
                isTripFollowing = isTripFollowing,
                hasLocationPermission = hasLocationPermission,
                selectedSlotId = selectedSlotId,
                onSelectSlot = { selectedSlotId = it },
                onStartTripOrRecenter = {
                    if (isTripFollowing) {
                        isTripFollowing = false
                        cameraFitTrigger++
                    } else {
                        recenterToGps()
                        coroutineScope.launch {
                            if (scaffoldState.bottomSheetState.currentValue == SheetValue.Expanded) {
                                scaffoldState.bottomSheetState.partialExpand()
                            }
                        }
                    }
                },
                onBookSlotClick = { onBookSlotClick(selectedTurf.id) }
            )
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = sheetPeekHeight - 28.dp)
                    .testTag("osmdroid_map_view")
            )

            // Top floating Back button + compact search & sport filters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("map_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = BookSlotDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = RoutePurpleCompose,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search Chennai turfs...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkDark),
                                    cursorBrush = SolidColor(BookSlotDark),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("map_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = InkMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = MapSportFilter.entries,
                        key = { it.name }
                    ) { filter ->
                        val isSelected = filter == selectedFilter
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) BookSlotDark else Color.White,
                            border = BorderStroke(1.dp, if (isSelected) BookSlotDark else SubtleBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedFilter = filter }
                                .testTag("map_filter_${filter.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) Color.White else BookSlotDark
                                )
                            }
                        }
                    }
                }
            }

            // Floating bottom-right "Recenter GPS" button anchored cleanly above the bottom sheet
            AnimatedVisibility(
                visible = scaffoldState.bottomSheetState.targetValue != SheetValue.Expanded,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = sheetPeekHeight + 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = recenterToGps)
                        .testTag("map_recenter_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Recenter GPS",
                            tint = RoutePurpleCompose,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Recenter GPS",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = BookSlotDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RapidoTurfBottomSheetContent(
    turf: TurfStation,
    route: OsrmRouteResult,
    isFetchingRoute: Boolean,
    isTripFollowing: Boolean,
    hasLocationPermission: Boolean,
    selectedSlotId: String,
    onSelectSlot: (String) -> Unit,
    onStartTripOrRecenter: () -> Unit,
    onBookSlotClick: () -> Unit
) {
    val etaLabel = remember(route, isFetchingRoute) {
        if (isFetchingRoute && route.isFallback) {
            "Calculating live route..."
        } else {
            val distStr = String.format(Locale.US, "%.1f", route.distanceKm)
            val prefix = if (route.isFallback) "Est. " else ""
            "$prefix${route.durationMinutes} mins • $distStr km away"
        }
    }

    val coreAmenities = remember {
        listOf(
            "Parking" to Icons.Rounded.LocalParking,
            "Drinking Water" to Icons.Rounded.LocalDrink,
            "Floodlights" to Icons.Rounded.Lightbulb,
            "Changing Room" to Icons.Rounded.Checkroom
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 22.dp)
    ) {
        // --- COLLAPSED / DEFAULT STATE ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = BookSlotDark,
                modifier = Modifier.testTag("map_eta_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Route,
                        contentDescription = null,
                        tint = LavenderAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = etaLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = SoftLavenderBg
            ) {
                Text(
                    text = if (hasLocationPermission) "Live GPS" else "Egmore Origin",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = RoyalMauve,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = turf.detailTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = BookSlotDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = turf.area,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatRupees(turf.pricePerHour),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = BookSlotDark
                    )
                    Text(
                        text = "/hr",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = SoftLavenderBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = turf.rating.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = BookSlotDark
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Side-by-side CTAs: Primary Book Slot -> & Secondary Start Trip / Recenter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isTripFollowing) RoutePurpleCompose else SoftLavenderBg,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isTripFollowing) RoutePurpleCompose else SubtleBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onStartTripOrRecenter)
                    .testTag("map_start_trip_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isTripFollowing) Icons.Rounded.MyLocation else Icons.Rounded.Navigation,
                        contentDescription = null,
                        tint = if (isTripFollowing) Color.White else BookSlotDark,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTripFollowing) "Fit Route" else "Start Trip",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isTripFollowing) Color.White else BookSlotDark,
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = BookSlotDark,
                modifier = Modifier
                    .weight(1.25f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onBookSlotClick)
                    .testTag("map_book_slot_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp, end = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Book Slot",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(LavenderAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = BookSlotDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // --- EXPANDED STATE ---
        Spacer(modifier = Modifier.height(22.dp))
        HorizontalDivider(color = SubtleBorder)
        Spacer(modifier = Modifier.height(18.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            OptimizedTurfImage(
                drawableRes = turf.heroImageRes,
                contentDescription = turf.detailTitle,
                targetWidth = maxWidth,
                targetHeight = 156.dp,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = BookSlotDark.copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = LavenderAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = turf.openHours,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SoftLavenderSurface,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "FULL ADDRESS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.6.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = RoyalMauve
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${turf.detailTitle}, ${turf.detailLocation}, Tamil Nadu",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = BookSlotDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${turf.bookedCountLabel} players booked • ${turf.minHours}–${turf.maxHours} hr slots",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Turf Amenities",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = BookSlotDark
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            coreAmenities.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (label, icon) ->
                        SheetAmenityChip(
                            label = label,
                            icon = icon,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Available Time Slots",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = BookSlotDark
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TurfRepository.slotOptions.chunked(2).forEach { rowSlots ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowSlots.forEach { slot ->
                        val isSelected = slot.id == selectedSlotId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) BookSlotDark else SoftLavenderBg,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) BookSlotDark else SubtleBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectSlot(slot.id) }
                                .testTag("map_sheet_slot_${slot.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = slot.displayLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isSelected) Color.White else BookSlotDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetAmenityChip(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftLavenderSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = RoyalMauve,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = BookSlotDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@SuppressLint("MissingPermission")
private fun readBestLastKnownLocation(context: Context): GeoPoint? {
    val hasFine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return null

    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = manager.getProviders(true)
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = manager.getLastKnownLocation(provider) ?: continue
            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                bestLocation = loc
            }
        }
        bestLocation?.let { GeoPoint(it.latitude, it.longitude) }
    } catch (_: Exception) {
        null
    }
}

private fun createUserRadarDrawable(context: Context): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val sizePx = (44f * density).roundToInt()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    // Outer translucent purple radar glow
    val outerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(46, 108, 60, 233)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 20f * density, outerGlowPaint)

    // Mid blue/purple radar ring
    val midRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(95, 79, 134, 247)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 13f * density, midRingPaint)

    // Crisp white border
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 8.5f * density, borderPaint)

    // Core glowing blue/purple beacon
    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#4F7DF9")
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 6.2f * density, corePaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createPricePinDrawable(
    context: Context,
    priceLabel: String,
    isSelected: Boolean
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 12.5f * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val textWidth = textPaint.measureText(priceLabel)
    val padH = 12f * density
    val pillW = (textWidth + padH * 2f).roundToInt()
    val pillH = (32f * density).roundToInt()
    val pointerH = (8f * density).roundToInt()
    val totalH = pillH + pointerH

    val bitmap = Bitmap.createBitmap(pillW, totalH, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.parseColor("#6C3CE9")
        else BookSlotAccent.let { android.graphics.Color.parseColor("#231733") }
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.parseColor("#CBB4E6")
        else android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * density
    }

    val rect = RectF(1.5f * density, 1.5f * density, pillW - 1.5f * density, pillH - 1.5f * density)
    val radius = pillH / 2f
    canvas.drawRoundRect(rect, radius, radius, fillPaint)
    canvas.drawRoundRect(rect, radius, radius, borderPaint)

    val pointerPath = AndroidPath().apply {
        val midX = pillW / 2f
        moveTo(midX - 6f * density, pillH - 2f * density)
        lineTo(midX, totalH.toFloat())
        lineTo(midX + 6f * density, pillH - 2f * density)
        close()
    }
    canvas.drawPath(pointerPath, fillPaint)

    val fontMetrics = textPaint.fontMetrics
    val textY = (pillH / 2f) - (fontMetrics.ascent + fontMetrics.descent) / 2f
    canvas.drawText(priceLabel, padH, textY, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}
