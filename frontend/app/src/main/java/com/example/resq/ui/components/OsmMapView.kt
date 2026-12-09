package com.example.resq.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.resq.data.NearbyResponder
import com.example.resq.data.ResponderCategory
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.compose.ui.platform.LocalContext

// ── Category colours ───────────────────────────────────────────────────────────
private fun categoryColor(cat: ResponderCategory): Int = when (cat) {
    ResponderCategory.HOSPITAL  -> AndroidColor.parseColor("#E53935")
    ResponderCategory.POLICE    -> AndroidColor.parseColor("#1E88E5")
    ResponderCategory.AMBULANCE -> AndroidColor.parseColor("#E53935")
    ResponderCategory.FIRE      -> AndroidColor.parseColor("#FF6D00")
    ResponderCategory.CONTACT   -> AndroidColor.parseColor("#8D6E63")
}

private fun categoryEmoji(cat: ResponderCategory): String = when (cat) {
    ResponderCategory.HOSPITAL  -> "🏥"
    ResponderCategory.POLICE    -> "🚔"
    ResponderCategory.AMBULANCE -> "🚑"
    ResponderCategory.FIRE      -> "🚒"
    ResponderCategory.CONTACT   -> "👤"
}

/**
 * Pin-drop shaped marker bitmap (teardrop) with coloured fill + emoji/dot inside.
 */
private fun createPinBitmap(color: Int, label: String, selected: Boolean): Bitmap {
    val w = 96
    val h = 128
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val headR   = w / 2f - 4f
    val cx      = w / 2f
    val headCy  = headR + 4f
    val tipY    = h.toFloat() - 4f

    // Shadow
    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = AndroidColor.parseColor("#40000000")
    }
    canvas.drawOval(RectF(cx - headR + 4, tipY - 8, cx + headR - 4, tipY + 4), shadowPaint)

    val pinColor = if (selected) AndroidColor.parseColor("#22C55E") else color

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = pinColor }
    val path = Path().apply {
        moveTo(cx, tipY)
        cubicTo(cx - headR * 0.6f, tipY - 20f, cx - headR, headCy + headR * 0.9f, cx - headR, headCy)
        arcTo(RectF(cx - headR, headCy - headR, cx + headR, headCy + headR), 180f, 180f, false)
        cubicTo(cx + headR, headCy + headR * 0.9f, cx + headR * 0.6f, tipY - 20f, cx, tipY)
        close()
    }
    canvas.drawPath(path, fillPaint)

    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (selected) 7f else 5f
    }
    canvas.drawCircle(cx, headCy, headR, strokePaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize   = 36f
        textAlign  = Paint.Align.CENTER
        this.color = AndroidColor.WHITE
    }
    val textY = headCy - (textPaint.ascent() + textPaint.descent()) / 2f
    canvas.drawText(label, cx, textY, textPaint)

    return bmp
}

@Composable
fun OsmMapView(
    modifier          : Modifier                  = Modifier,
    centerLat         : Double                    = -6.2088,
    centerLng         : Double                    = 106.8456,
    zoomLevel         : Double                    = 15.0,
    responders        : List<NearbyResponder>     = emptyList(),
    selectedResponder : NearbyResponder?          = null,
    showRadar         : Boolean                   = false,
    activeCategory    : ResponderCategory?        = null,
    recenterTrigger   : Int                       = 0,
    onMarkerClick     : (NearbyResponder) -> Unit = {},
) {
    val context   = LocalContext.current
    val userPoint = remember(centerLat, centerLng) { LatLng(centerLat, centerLng) }
    var isMapLoaded by remember { mutableStateOf(false) }

    // Ensure MapsInitializer is ready so BitmapDescriptorFactory works safely
    remember(context) {
        try {
            MapsInitializer.initialize(context)
        } catch (_: Exception) {}
        true
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userPoint, zoomLevel.toFloat())
    }

    // Recenter camera when recenter button is pressed
    LaunchedEffect(recenterTrigger, isMapLoaded) {
        if (recenterTrigger > 0 && isMapLoaded) {
            try {
                cameraPositionState.animate(
                    update = CameraUpdateFactory.newLatLngZoom(userPoint, 15.5f),
                    durationMs = 600,
                )
            } catch (_: Exception) {}
        }
    }

    // Auto-zoom to route bounds when a responder is selected, or reset to user location
    LaunchedEffect(selectedResponder?.id, responders.size, isMapLoaded) {
        if (!isMapLoaded) return@LaunchedEffect
        try {
            when {
                selectedResponder != null -> {
                    val targetPoint = LatLng(selectedResponder.lat, selectedResponder.lng)
                    val bounds = LatLngBounds.Builder()
                        .include(userPoint)
                        .include(targetPoint)
                        .build()
                    cameraPositionState.animate(
                        update = CameraUpdateFactory.newLatLngBounds(bounds, 140),
                        durationMs = 700,
                    )
                }
                responders.isNotEmpty() -> {
                    cameraPositionState.animate(
                        update = CameraUpdateFactory.newLatLngZoom(userPoint, 14.5f),
                        durationMs = 600,
                    )
                }
                else -> {
                    cameraPositionState.animate(
                        update = CameraUpdateFactory.newLatLngZoom(userPoint, zoomLevel.toFloat()),
                        durationMs = 400,
                    )
                }
            }
        } catch (_: Exception) {}
    }

    val uiSettings = remember {
        MapUiSettings(
            zoomControlsEnabled     = false,
            myLocationButtonEnabled = false,
            compassEnabled          = true,
            mapToolbarEnabled       = false,
        )
    }

    val mapProperties = remember {
        MapProperties(
            mapType = MapType.NORMAL,
        )
    }

    GoogleMap(
        modifier            = modifier,
        cameraPositionState = cameraPositionState,
        properties          = mapProperties,
        uiSettings          = uiSettings,
        onMapLoaded         = { isMapLoaded = true },
    ) {
        // ── Radar rings (shown only while scanning) ───────────────────────────
        if (showRadar) {
            val scanColor = when (activeCategory) {
                ResponderCategory.POLICE  -> Color(0xFF1E88E5)
                ResponderCategory.FIRE    -> Color(0xFFFF6D00)
                ResponderCategory.CONTACT -> Color(0xFF8D6E63)
                else                      -> Color(0xFFE53935)
            }
            listOf(400.0, 800.0, 1200.0).forEach { radius ->
                Circle(
                    center      = userPoint,
                    radius      = radius,
                    fillColor   = scanColor.copy(alpha = 0.12f),
                    strokeColor = scanColor,
                    strokeWidth = 4f,
                )
            }
        }

        // ── Red route polyline to active/selected responder ───────────────────
        val routeTarget = selectedResponder ?: responders.firstOrNull()
        if (!showRadar && routeTarget != null) {
            val targetPoint = LatLng(routeTarget.lat, routeTarget.lng)
            val midPoint    = LatLng(userPoint.latitude, targetPoint.longitude)
            Polyline(
                points   = listOf(userPoint, midPoint, targetPoint),
                color    = Color(0xFFE53935),
                width    = 12f,
                startCap = RoundCap(),
                endCap   = RoundCap(),
            )
        }

        // ── Green user location pin ───────────────────────────────────────────
        val userIcon = remember(isMapLoaded) {
            if (!isMapLoaded) null
            else try {
                BitmapDescriptorFactory.fromBitmap(
                    createPinBitmap(
                        color    = AndroidColor.parseColor("#22C55E"),
                        label    = "●",
                        selected = false,
                    )
                )
            } catch (_: Exception) { null }
        }
        Marker(
            state = remember(userPoint) { MarkerState(position = userPoint) },
            title = "Lokasi Anda",
            icon  = userIcon,
        )

        // ── Responder pin markers ─────────────────────────────────────────────
        responders.forEach { responder ->
            val isSelected = selectedResponder?.id == responder.id
            val markerIcon = remember(responder.id, isSelected, isMapLoaded) {
                if (!isMapLoaded) null
                else try {
                    BitmapDescriptorFactory.fromBitmap(
                        createPinBitmap(
                            color    = categoryColor(responder.category),
                            label    = categoryEmoji(responder.category),
                            selected = isSelected,
                        )
                    )
                } catch (_: Exception) { null }
            }
            Marker(
                state   = remember(responder.id, responder.lat, responder.lng) {
                    MarkerState(position = LatLng(responder.lat, responder.lng))
                },
                title   = responder.name,
                snippet = "${responder.distanceKm} km · ${responder.etaMinutes} menit",
                icon    = markerIcon,
                onClick = {
                    onMarkerClick(responder)
                    true
                },
            )
        }
    }
}
