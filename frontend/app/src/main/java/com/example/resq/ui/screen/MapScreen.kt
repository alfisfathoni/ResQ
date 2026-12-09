package com.example.resq.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.data.NearbyResponder
import com.example.resq.data.ResponderCategory
import com.example.resq.data.UserSessionManager
import com.example.resq.data.remote.ApiClient
import com.example.resq.data.remote.UpdateLocationRequest
import com.example.resq.ui.components.OsmMapView
import com.example.resq.ui.components.ResQBottomNavBar
import com.example.resq.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val USER_LAT = -6.2088
private const val USER_LNG = 106.8456

private enum class MapSortOption(val label: String) {
    DISTANCE("Terdekat"),
    ETA("Tercepat (ETA)"),
    NAME("Nama A-Z"),
}

// ── Category chip meta ─────────────────────────────────────────────────────────
private data class CategoryChipMeta(
    val category    : ResponderCategory,
    val icon        : ImageVector,
    val activeColor : Color,
)

private val categoryChips = listOf(
    CategoryChipMeta(ResponderCategory.HOSPITAL,  Icons.Default.LocalHospital,       Color(0xFFE53935)),
    CategoryChipMeta(ResponderCategory.POLICE,    Icons.Default.LocalPolice,         Color(0xFF1E88E5)),
    CategoryChipMeta(ResponderCategory.AMBULANCE, Icons.Default.MedicalServices,     Color(0xFFE53935)),
    CategoryChipMeta(ResponderCategory.FIRE,      Icons.Default.LocalFireDepartment, Color(0xFFFF6D00)),
    CategoryChipMeta(ResponderCategory.CONTACT,   Icons.Default.Contacts,            Color(0xFF8D6E63)),
)

// Colour per category (for card accents)
private fun categoryColor(cat: ResponderCategory) = when (cat) {
    ResponderCategory.HOSPITAL  -> Color(0xFFE53935)
    ResponderCategory.POLICE    -> Color(0xFF1E88E5)
    ResponderCategory.AMBULANCE -> Color(0xFFE53935)
    ResponderCategory.FIRE      -> Color(0xFFFF6D00)
    ResponderCategory.CONTACT   -> Color(0xFF8D6E63)
}

// Emoji used in photo placeholder circle
private fun categoryEmoji(cat: ResponderCategory) = when (cat) {
    ResponderCategory.HOSPITAL  -> "🏥"
    ResponderCategory.POLICE    -> "🚔"
    ResponderCategory.AMBULANCE -> "🚑"
    ResponderCategory.FIRE      -> "🚒"
    ResponderCategory.CONTACT   -> "📞"
}

// Background tint for the photo placeholder
private fun categoryBg(cat: ResponderCategory) = when (cat) {
    ResponderCategory.HOSPITAL  -> Color(0xFFFFEBEE)
    ResponderCategory.POLICE    -> Color(0xFFE3F2FD)
    ResponderCategory.AMBULANCE -> Color(0xFFFFEBEE)
    ResponderCategory.FIRE      -> Color(0xFFFFF3E0)
    ResponderCategory.CONTACT   -> Color(0xFFEFEBE9)
}

/**
 * Full Map Screen — matches design image:
 *
 * Layout (top → bottom):
 *  ┌─────────────────────────────────────────┐
 *  │  [Search bar            ] [🔧 filter]   │  ← floating over map
 *  │  [Hospital] [Police] [Ambulance] …      │  ← chip row
 *  │                                         │
 *  │       OSMDroid interactive map          │
 *  │   (pin-drop markers + radar rings)      │
 *  │                                         │
 *  ├─────────────────────────────────────────┤
 *  │  ── drag handle ──                      │
 *  │  Hospital                 5 ditemukan   │  ← bottom sheet
 *  │  ┌─────────────────────────────────┐    │
 *  │  │ 🏥  Bhakti Asih General…  [Buka]│    │
 *  │  │     Jl. Raya Kesehatan · 1.2km  │    │
 *  │  └─────────────────────────────────┘    │
 *  ├─────────────────────────────────────────┤
 *  │  [Home] [Map●] [Community] [Rep] [Prof] │  ← bottom nav
 *  └─────────────────────────────────────────┘
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onNavItemSelected   : (String) -> Unit = {},
    onCommunityFabClick : () -> Unit       = {},
) {
    val context        = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sessionManager = remember { UserSessionManager(context) }
    val api            = remember { ApiClient.getService(context) }

    // ── UI State ───────────────────────────────────────────────────────────────
    var searchQuery       by remember { mutableStateOf("") }
    var activeCategory    by remember { mutableStateOf<ResponderCategory?>(ResponderCategory.HOSPITAL) }
    var isScanning        by remember { mutableStateOf(false) }
    var visibleResponders by remember { mutableStateOf<List<NearbyResponder>>(emptyList()) }
    var selectedResponder by remember { mutableStateOf<NearbyResponder?>(null) }
    var sheetExpanded     by remember { mutableStateOf(true) }
    var showFilterSheet   by remember { mutableStateOf(false) }
    var maxDistanceKm     by remember { mutableStateOf<Double?>(null) }
    var sortBy            by remember { mutableStateOf(MapSortOption.DISTANCE) }
    var gpsSharingEnabled by remember { mutableStateOf(true) }
    var recenterTrigger   by remember { mutableIntStateOf(0) }

    suspend fun fetchCategoryResponders(cat: ResponderCategory): List<NearbyResponder> {
        if (sessionManager.accessToken == null) return emptyList()
        return try {
            if (cat == ResponderCategory.CONTACT) {
                val res = api.getActiveSharingSessions()
                val sessions = res.body()?.data.orEmpty()
                val mapped = sessions.mapIndexedNotNull { idx, s ->
                    val loc = s.ownerLocation ?: return@mapIndexedNotNull null
                    val ownerName = s.owner?.fullName?.ifBlank { s.owner.username } ?: "Teman"
                    NearbyResponder(
                        id         = 2000 + idx,
                        name       = ownerName,
                        address    = s.destination?.name ?: "Berbagi lokasi aktif",
                        category   = ResponderCategory.CONTACT,
                        lat        = loc.latitude,
                        lng        = loc.longitude,
                        distanceKm = 0.5,
                        etaMinutes = 3,
                    )
                }
                mapped
            } else {
                val facilityType = when (cat) {
                    ResponderCategory.HOSPITAL  -> "HOSPITAL,CLINIC"
                    ResponderCategory.POLICE    -> "POLICE"
                    ResponderCategory.AMBULANCE -> "HOSPITAL,CLINIC"
                    ResponderCategory.FIRE      -> "FIRE_STATION"
                    ResponderCategory.CONTACT   -> null
                }
                val res = api.getNearbyFacilities(
                    lat      = USER_LAT,
                    lng      = USER_LNG,
                    radiusKm = 15.0,
                    type     = facilityType,
                )
                val facilities = res.body()?.data.orEmpty()
                val mapped = facilities.mapIndexed { idx, f ->
                    val km = f.distanceKm ?: 1.0
                    NearbyResponder(
                        id         = 3000 + idx,
                        name       = f.name,
                        address    = f.address ?: "Jakarta",
                        category   = cat,
                        lat        = f.latitude,
                        lng        = f.longitude,
                        distanceKm = km,
                        etaMinutes = (km * 4).toInt().coerceAtLeast(2),
                    )
                }
                mapped
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // Initial load of HOSPITAL facilities from backend
    LaunchedEffect(Unit) {
        visibleResponders = fetchCategoryResponders(ResponderCategory.HOSPITAL)
    }

    // Best-effort live location update when GPS Sharing is active
    LaunchedEffect(gpsSharingEnabled) {
        if (gpsSharingEnabled && sessionManager.accessToken != null) {
            try {
                api.updateLiveLocation(UpdateLocationRequest(USER_LAT, USER_LNG))
            } catch (_: Exception) {}
        }
    }

    // ── Radar pulse (Compose-layer animation while scanning) ───────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val radarScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.25f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = EaseInOut),
            RepeatMode.Reverse,
        ),
        label = "radarScale",
    )
    val radarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue  = 0.4f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = EaseInOut),
            RepeatMode.Reverse,
        ),
        label = "radarAlpha",
    )

    // ── Rotate animation for radar icon ───────────────────────────────────────
    val radarRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = 360f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "radarRot",
    )

    // ── Filtered list (search + radius + sort within active results) ──────────
    val filteredList = remember(visibleResponders, searchQuery, maxDistanceKm, sortBy) {
        val searched = visibleResponders.filter { responder ->
            val matchesQuery = searchQuery.isBlank() ||
                responder.name.contains(searchQuery, ignoreCase = true) ||
                responder.address.contains(searchQuery, ignoreCase = true)
            val matchesRadius = maxDistanceKm == null || responder.distanceKm <= maxDistanceKm!!
            matchesQuery && matchesRadius
        }
        when (sortBy) {
            MapSortOption.DISTANCE -> searched.sortedBy { it.distanceKm }
            MapSortOption.ETA      -> searched.sortedBy { it.etaMinutes }
            MapSortOption.NAME     -> searched.sortedBy { it.name }
        }
    }

    // Trigger scan: start animation, wait 1.5s, populate results
    fun scanCategory(cat: ResponderCategory) {
        activeCategory    = cat
        isScanning        = true
        visibleResponders = emptyList()
        selectedResponder = null
        sheetExpanded     = false
    }

    LaunchedEffect(activeCategory, isScanning) {
        if (activeCategory != null && isScanning) {
            delay(800)
            visibleResponders = fetchCategoryResponders(activeCategory!!)
            isScanning        = false
            sheetExpanded     = true
        }
    }

    // ── Bottom sheet scaffold ──────────────────────────────────────────────────
    val sheetState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue    = SheetValue.PartiallyExpanded,
            skipHiddenState = false,
        )
    )

    LaunchedEffect(sheetExpanded, filteredList.size) {
        try {
            if (sheetExpanded && filteredList.isNotEmpty()) {
                sheetState.bottomSheetState.partialExpand()
            } else if (!sheetExpanded) {
                sheetState.bottomSheetState.hide()
            }
        } catch (_: Exception) {}
    }

    // ── Root ───────────────────────────────────────────────────────────────────
    Box(modifier = Modifier.fillMaxSize()) {

        BottomSheetScaffold(
            scaffoldState        = sheetState,
            sheetPeekHeight      = 330.dp,
            sheetDragHandle      = null,
            sheetShape           = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            sheetContainerColor  = Color.White,
            sheetShadowElevation = 16.dp,
            sheetContent         = {
                SheetContent(
                    activeCategory    = activeCategory,
                    isScanning        = isScanning,
                    filteredList      = filteredList,
                    selectedResponder = selectedResponder,
                    onCardClick       = { r ->
                        selectedResponder = r
                        // Collapse sheet to PartiallyExpanded so map & red route are clearly visible
                        coroutineScope.launch {
                            try {
                                sheetState.bottomSheetState.partialExpand()
                            } catch (_: Exception) {}
                        }
                    },
                    onNavigate        = { r ->
                        val navUri = Uri.parse("google.navigation:q=${r.lat},${r.lng}&mode=d")
                        val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
                            setPackage("com.google.android.apps.maps")
                        }
                        if (navIntent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(navIntent)
                        } else {
                            val browserUri = Uri.parse(
                                "https://www.google.com/maps/dir/?api=1" +
                                "&origin=$USER_LAT,$USER_LNG" +
                                "&destination=${r.lat},${r.lng}&travelmode=driving"
                            )
                            context.startActivity(Intent(Intent.ACTION_VIEW, browserUri))
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                // ── OSMDroid Map ───────────────────────────────────────────
                OsmMapView(
                    modifier          = Modifier.fillMaxSize(),
                    centerLat         = USER_LAT,
                    centerLng         = USER_LNG,
                    zoomLevel         = 14.5,
                    responders        = visibleResponders,
                    selectedResponder = selectedResponder,
                    showRadar         = isScanning,
                    activeCategory    = activeCategory,
                    recenterTrigger   = recenterTrigger,
                    onMarkerClick     = { r ->
                        selectedResponder = r
                        sheetExpanded     = true
                    },
                )

                // ── Floating top bar ───────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 10.dp),
                ) {
                    // Search bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .shadow(8.dp, RoundedCornerShape(50.dp))
                            .background(Color.White, RoundedCornerShape(50.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Search,
                            contentDescription = "Search",
                            tint               = TextSecondary,
                            modifier           = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        // Inline text field (no OutlinedTextField chrome)
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text      = "Search",
                                    style     = TextStyle(
                                        fontFamily = PoppinsFamily,
                                        fontSize   = 13.sp,
                                        color      = TextSecondary.copy(alpha = 0.55f),
                                    ),
                                )
                            }
                            BasicTextField(
                                value         = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine    = true,
                                cursorBrush   = SolidColor(ResQRed),
                                textStyle     = TextStyle(
                                    fontFamily = PoppinsFamily,
                                    fontSize   = 13.sp,
                                    color      = TextPrimary,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        // Clear icon
                        if (searchQuery.isNotBlank()) {
                            Icon(
                                imageVector        = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint               = TextSecondary,
                                modifier           = Modifier
                                    .size(18.dp)
                                    .clickable { searchQuery = "" },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Category chips
                    LazyRow(
                        contentPadding        = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(categoryChips) { chip ->
                            val isActive = activeCategory == chip.category
                            Row(
                                modifier = Modifier
                                    .shadow(5.dp, RoundedCornerShape(50.dp))
                                    .background(
                                        if (isActive) chip.activeColor else Color.White,
                                        RoundedCornerShape(50.dp),
                                    )
                                    .border(
                                        1.5.dp,
                                        if (isActive) chip.activeColor else Color(0xFFE5E7EB),
                                        RoundedCornerShape(50.dp),
                                    )
                                    .clickable { scanCategory(chip.category) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector        = chip.icon,
                                    contentDescription = chip.category.label,
                                    tint               = if (isActive) Color.White else chip.activeColor,
                                    modifier           = Modifier.size(16.dp),
                                )
                                Text(
                                    text       = chip.category.label,
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize   = 13.sp,
                                    color      = if (isActive) Color.White else TextPrimary,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // GPS Sharing : Active pill (matches mockup)
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .shadow(6.dp, RoundedCornerShape(50.dp))
                            .background(Color.White, RoundedCornerShape(50.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (gpsSharingEnabled) BadgeGreenSolid else TextSecondary,
                                    CircleShape,
                                ),
                        )
                        Text(
                            text       = if (gpsSharingEnabled) "GPS Sharing : Active" else "GPS Sharing : Off",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize   = 12.sp,
                            color      = TextPrimary,
                        )
                        Switch(
                            checked         = gpsSharingEnabled,
                            onCheckedChange = { gpsSharingEnabled = it },
                            modifier        = Modifier.height(28.dp),
                            colors          = SwitchDefaults.colors(
                                checkedThumbColor   = Color.White,
                                checkedTrackColor   = BadgeGreenSolid,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0xFFD1D5DB),
                            ),
                        )
                    }
                }

                // ── Left floating quick-category column (matches mockup) ─────
                val quickCategories = listOf(
                    Triple(ResponderCategory.HOSPITAL, Icons.Default.MedicalServices, Color(0xFFE53935)),
                    Triple(ResponderCategory.POLICE,   Icons.Default.LocalPolice,     Color(0xFF1E88E5)),
                    Triple(ResponderCategory.CONTACT,  Icons.Default.Groups,          Color(0xFF1E2022)),
                    Triple(ResponderCategory.FIRE,     Icons.Default.LocalFireDepartment, Color(0xFFFF6D00)),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 14.dp, top = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    quickCategories.forEach { (cat, icon, tint) ->
                        val isSelectedCat = activeCategory == cat
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(6.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelectedCat) tint.copy(alpha = 0.14f) else Color.White)
                                .border(
                                    width = if (isSelectedCat) 1.5.dp else 0.dp,
                                    color = if (isSelectedCat) tint else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { scanCategory(cat) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector        = icon,
                                contentDescription = cat.label,
                                tint               = tint,
                                modifier           = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // ── Right floating recenter button (matches mockup) ──────────
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 18.dp)
                        .size(44.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { recenterTrigger++ },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector        = Icons.Default.MyLocation,
                        contentDescription = "Recenter",
                        tint               = ResQRed,
                        modifier           = Modifier.size(22.dp),
                    )
                }

                // ── Radar pulse overlay (Compose layer, shown while scanning) ──
                if (isScanning) {
                    val radarColor = when (activeCategory) {
                        ResponderCategory.POLICE    -> Color(0xFF1E88E5)
                        ResponderCategory.FIRE      -> Color(0xFFFF6D00)
                        ResponderCategory.CONTACT   -> Color(0xFF8D6E63)
                        else                        -> ResQRed
                    }

                    // Outer pulsing ring
                    Box(
                        modifier         = Modifier
                            .align(Alignment.Center)
                            .scale(radarScale)
                            .alpha(radarAlpha)
                            .size(140.dp)
                            .background(radarColor.copy(alpha = 0.12f), CircleShape)
                            .border(2.dp, radarColor.copy(alpha = 0.4f), CircleShape),
                    )
                    // Middle ring
                    Box(
                        modifier         = Modifier
                            .align(Alignment.Center)
                            .scale(radarScale * 0.65f)
                            .alpha(radarAlpha)
                            .size(140.dp)
                            .background(radarColor.copy(alpha = 0.18f), CircleShape)
                            .border(2.dp, radarColor.copy(alpha = 0.5f), CircleShape),
                    )
                    // Inner centre button with rotating radar icon
                    Box(
                        modifier         = Modifier
                            .align(Alignment.Center)
                            .size(60.dp)
                            .background(radarColor, CircleShape)
                            .border(3.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Radar,
                            contentDescription = "Scanning",
                            tint               = Color.White,
                            modifier           = Modifier.size(32.dp),
                        )
                    }

                    // Scanning label below the radar
                    Box(
                        modifier         = Modifier
                            .align(Alignment.Center)
                            .padding(top = 80.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text       = "Mencari ${activeCategory?.label} terdekat…",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 12.sp,
                                color      = Color.White,
                            )
                        }
                    }
                }
            }
        }

        // ── Bottom Nav Bar — always on top of everything ───────────────────────
        ResQBottomNavBar(
            selectedRoute  = "map",
            onItemSelected = onNavItemSelected,
            onFabClick     = onCommunityFabClick,
            modifier       = Modifier.align(Alignment.BottomCenter),
        )

        if (showFilterSheet) {
            MapFilterBottomSheet(
                selectedCategory = activeCategory,
                maxDistanceKm    = maxDistanceKm,
                sortBy           = sortBy,
                onDismiss        = { showFilterSheet = false },
                onApply          = { category, radius, sort ->
                    maxDistanceKm   = radius
                    sortBy          = sort
                    showFilterSheet = false
                    if (category != activeCategory || visibleResponders.isEmpty()) {
                        activeCategory    = category
                        isScanning        = false
                        selectedResponder = null
                        visibleResponders = if (category == null) {
                            emptyList()
                        } else {
                            emptyList()
                        }
                        sheetExpanded = true
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MapFilterBottomSheet(
    selectedCategory : ResponderCategory?,
    maxDistanceKm    : Double?,
    sortBy           : MapSortOption,
    onDismiss        : () -> Unit,
    onApply          : (ResponderCategory?, Double?, MapSortOption) -> Unit,
) {
    var tempCategory by remember { mutableStateOf(selectedCategory) }
    var tempRadius   by remember { mutableStateOf(maxDistanceKm) }
    var tempSort     by remember { mutableStateOf(sortBy) }

    val radiusOptions = listOf(
        null to "Semua",
        1.5  to "≤ 1.5 km",
        2.5  to "≤ 2.5 km",
        5.0  to "≤ 5 km",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = Color.White,
        shape            = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(
                    text       = "Filter Responder",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 18.sp,
                    color      = TextPrimary,
                )
                Text(
                    text       = "Reset",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp,
                    color      = ResQRed,
                    modifier   = Modifier.clickable {
                        tempCategory = null
                        tempRadius   = null
                        tempSort     = MapSortOption.DISTANCE
                    },
                )
            }

            // 1. Kategori
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text       = "Kategori",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp,
                    color      = TextPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement   = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChoiceChip(
                        label    = "Semua",
                        selected = tempCategory == null,
                        onClick  = { tempCategory = null },
                    )
                    ResponderCategory.entries.forEach { cat ->
                        FilterChoiceChip(
                            label    = "${cat.emoji} ${cat.label}",
                            selected = tempCategory == cat,
                            onClick  = { tempCategory = cat },
                        )
                    }
                }
            }

            // 2. Radius Jarak
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text       = "Radius Jarak",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp,
                    color      = TextPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement   = Arrangement.spacedBy(8.dp),
                ) {
                    radiusOptions.forEach { (value, label) ->
                        FilterChoiceChip(
                            label    = label,
                            selected = tempRadius == value,
                            onClick  = { tempRadius = value },
                        )
                    }
                }
            }

            // 3. Urutkan
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text       = "Urutkan Berdasarkan",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp,
                    color      = TextPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement   = Arrangement.spacedBy(8.dp),
                ) {
                    MapSortOption.entries.forEach { option ->
                        FilterChoiceChip(
                            label    = option.label,
                            selected = tempSort == option,
                            onClick  = { tempSort = option },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick  = { onApply(tempCategory, tempRadius, tempSort) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape  = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ResQRed,
                    contentColor   = Color.White,
                ),
            ) {
                Text(
                    text       = "Terapkan Filter",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun FilterChoiceChip(
    label    : String,
    selected : Boolean,
    onClick  : () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) ResQRed else Color(0xFFF3F4F6))
            .border(
                width = 1.dp,
                color = if (selected) ResQRed else Color(0xFFE5E7EB),
                shape = RoundedCornerShape(50.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text       = label,
            fontFamily = PoppinsFamily,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize   = 12.sp,
            color      = if (selected) Color.White else TextPrimary,
        )
    }
}

// ── Bottom sheet content ──────────────────────────────────────────────────────

@Composable
private fun SheetContent(
    activeCategory    : ResponderCategory?,
    isScanning        : Boolean,
    filteredList      : List<NearbyResponder>,
    selectedResponder : NearbyResponder?,
    onCardClick       : (NearbyResponder) -> Unit,
    onNavigate        : (NearbyResponder) -> Unit,
) {
    // Drag handle
    Box(
        modifier         = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color(0xFFDDE1E7)),
        )
    }

    // Sheet header
    if (activeCategory != null) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val chipColor = categoryColor(activeCategory)
                Box(
                    modifier         = Modifier
                        .size(32.dp)
                        .background(chipColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(categoryEmoji(activeCategory), fontSize = 16.sp)
                }
                Text(
                    text       = activeCategory.label,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 18.sp,
                    color      = TextPrimary,
                )
            }
            if (!isScanning) {
                Text(
                    text       = "${filteredList.size} ditemukan",
                    fontFamily = PoppinsFamily,
                    fontSize   = 12.sp,
                    color      = TextSecondary,
                )
            }
        }
    }

    HorizontalDivider(color = Color(0xFFF0F2F5), thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 16.dp))

    // List or loading
    LazyColumn(
        contentPadding      = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier            = Modifier.fillMaxWidth(),
    ) {
        if (isScanning) {
            item {
                Box(
                    modifier         = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color       = ResQRed,
                            strokeWidth = 3.dp,
                            modifier    = Modifier.size(36.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Mencari ${activeCategory?.label} terdekat…",
                            fontFamily = PoppinsFamily,
                            fontSize   = 13.sp,
                            color      = TextSecondary,
                        )
                    }
                }
            }
        } else {
            items(filteredList, key = { it.id }) { responder ->
                ResponderCard(
                    responder    = responder,
                    isSelected   = selectedResponder?.id == responder.id,
                    onClick      = { onCardClick(responder) },
                    onNavigate   = { onNavigate(responder) },
                )
            }
        }
    }
}

// ── Responder card — matches design: photo circle + name + address + badges + Buka ──

@Composable
private fun ResponderCard(
    responder  : NearbyResponder,
    isSelected : Boolean,
    onClick    : () -> Unit,
    onNavigate : () -> Unit,
) {
    val accentColor = categoryColor(responder.category)
    val borderColor = if (isSelected) accentColor else Color(0xFFF0F2F5)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ── Photo placeholder circle (matches design thumbnail) ────────────
        Box(
            modifier         = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(categoryBg(responder.category)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text     = categoryEmoji(responder.category),
                fontSize = 26.sp,
            )
        }

        // ── Name + address + distance row ──────────────────────────────────
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = responder.name,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 13.sp,
                color      = TextPrimary,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text       = responder.address,
                fontFamily = PoppinsFamily,
                fontSize   = 11.sp,
                color      = TextSecondary,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Distance badge
                Badge(
                    text  = "${responder.distanceKm} km",
                    color = accentColor,
                )
                // ETA badge
                Badge(
                    text  = "${responder.etaMinutes} menit",
                    color = Color(0xFF64748B),
                )
            }
        }

        // ── Action button: "Hubungi" (blue) for Contact, "Buka" (green) for others ──
        val isContact = responder.category == ResponderCategory.CONTACT
        val btnBg     = if (isContact) Color(0xFFDBEAFE) else Color(0xFFDCFCE7)
        val btnTint   = if (isContact) Color(0xFF1D4ED8) else Color(0xFF16A34A)
        val btnIcon   = if (isContact) Icons.Default.Call else Icons.Filled.Navigation
        val btnLabel  = if (isContact) "Hubungi" else "Buka"

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(btnBg)
                .clickable(onClick = onNavigate)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector        = btnIcon,
                    contentDescription = btnLabel,
                    tint               = btnTint,
                    modifier           = Modifier.size(15.dp),
                )
                Text(
                    text       = btnLabel,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 13.sp,
                    color      = btnTint,
                )
            }
        }
    }
}

@Composable
private fun Badge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(50.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text       = text,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize   = 10.sp,
            color      = color,
        )
    }
}
