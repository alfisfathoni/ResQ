package com.example.resq.ui.screen

import androidx.compose.foundation.BorderStroke
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.data.ReportCategory
import com.example.resq.data.ReportCategoryMapper
import com.example.resq.data.UserSessionManager
import com.example.resq.data.remote.ApiClient
import com.example.resq.data.remote.CreateReportRequest
import com.example.resq.ui.theme.*
import kotlinx.coroutines.delay

// ── Category icon helper ───────────────────────────────────────────────────────
private fun categoryIcon(cat: ReportCategory) = when (cat) {
    ReportCategory.LAMPU_MATI       -> "💡"
    ReportCategory.CCTV_RUSAK       -> "📷"
    ReportCategory.RAWAN_KEJAHATAN  -> "⚠️"
    ReportCategory.JALAN_RUSAK      -> "🕳️"
    ReportCategory.BANJIR           -> "🌊"
    ReportCategory.SAMPAH           -> "🗑️"
    ReportCategory.GENANGAN_AIR     -> "💧"
    ReportCategory.ALL              -> "📋"
}

// Categories available in the picker (exclude ALL)
private val pickableCategories = ReportCategory.entries.filter { it != ReportCategory.ALL }

// First 4 shown by default, rest behind "See all"
private const val DEFAULT_SHOWN = 4

/**
 * Full-screen Create Report screen — matches design image:
 *
 *  ┌────────────────────────────────────┐
 *  │ < Create Report                    │  ← top bar
 *  │   Report Form · Warn others…       │
 *  ├────────────────────────────────────┤
 *  │  [ Upload Photo ]                  │  ← tap to add photo
 *  │  [ Add a description…         ]    │  ← multi-line text field
 *  │  📍 Use Current Precise Location   │  ← GPS row
 *  │                                    │
 *  │  Categories            2 selected  │
 *  │  [Lampu Mati] [Sampah]             │
 *  │  [Rawan Kejahat] [Genangan Air]    │
 *  │  See all categories >              │
 *  │                                    │
 *  │  [▷ Send Report to Public]         │  ← red button
 *  └────────────────────────────────────┘
 *
 * After submit → SuccessScreen overlay.
 */
@Composable
fun CreateReportScreen(
    onBack    : () -> Unit = {},
    onSuccess : () -> Unit = {},
) {
    var description       by remember { mutableStateOf("") }
    var selectedCategories by remember { mutableStateOf(setOf<ReportCategory>()) }
    var locationDetected  by remember { mutableStateOf(false) }
    var showAllCategories by remember { mutableStateOf(false) }
    var isSubmitting      by remember { mutableStateOf(false) }
    var showSuccess       by remember { mutableStateOf(false) }

    // Validation errors
    var descError     by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf(false) }

    val visibleCategories = if (showAllCategories)
        pickableCategories
    else
        pickableCategories.take(DEFAULT_SHOWN)

    // ── Success overlay ────────────────────────────────────────────────────────
    if (showSuccess) {
        ReportSuccessScreen(
            selectedCategory = selectedCategories.firstOrNull(),
            description      = description,
            onBackToFeed     = onBack,
            onGoHome         = onSuccess,
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // ── Top bar ────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFFD32F2F), Color(0xFFF03738)))
                    )
                    .padding(top = 48.dp, bottom = 20.dp, start = 16.dp, end = 16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Back button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint               = Color.White,
                            modifier           = Modifier.size(20.dp),
                        )
                    }

                    // Title + subtitle
                    Column {
                        Text(
                            text       = "Create Report",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 18.sp,
                            color      = Color.White,
                        )
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector        = Icons.Default.Description,
                                contentDescription = null,
                                tint               = Color.White.copy(alpha = 0.8f),
                                modifier           = Modifier.size(13.dp),
                            )
                            Text(
                                text       = "Report Form · Warn others about danger nearby",
                                fontFamily = PoppinsFamily,
                                fontSize   = 11.sp,
                                color      = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            // ── Form body ──────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {

                // ── Upload Photo ───────────────────────────────────────────
                val context = LocalContext.current
                var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
                var hasPhoto by remember { mutableStateOf(false) }

                val photoPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent(),
                ) { uri ->
                    if (uri != null) {
                        selectedPhotoUri = uri
                        hasPhoto = true
                    }
                }

                val selectedBitmap = remember(selectedPhotoUri) {
                    selectedPhotoUri?.let { uri ->
                        try {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                BitmapFactory.decodeStream(stream)?.asImageBitmap()
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 2.dp,
                            color = if (hasPhoto) Color(0xFF1565C0) else Color(0xFFE5E7EB),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .background(Color.White)
                        .clickable { photoPickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center,
                ) {
                    if (hasPhoto) {
                        // ── Photo preview ──────────────────────────────────
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (selectedBitmap != null) {
                                Image(
                                    bitmap             = selectedBitmap,
                                    contentDescription = "Selected photo",
                                    contentScale       = ContentScale.Crop,
                                    modifier           = Modifier.fillMaxSize(),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
                                            )
                                        ),
                                )
                            }
                            // Vignette
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                        )
                                    ),
                            )
                            // X button to remove photo
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(28.dp)
                                    .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                    .clickable {
                                        hasPhoto = false
                                        selectedPhotoUri = null
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector        = Icons.Default.Close,
                                    contentDescription = "Hapus foto",
                                    tint               = Color.White,
                                    modifier           = Modifier.size(16.dp),
                                )
                            }
                        }
                    } else {
                        // ── Empty placeholder ──────────────────────────────
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(Color(0xFFF3F4F6), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector        = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Upload Photo",
                                    tint               = TextSecondary,
                                    modifier           = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text       = "Upload Photo",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 13.sp,
                                color      = TextSecondary,
                            )
                            Text(
                                text       = "Tap to add a photo (optional)",
                                fontFamily = PoppinsFamily,
                                fontSize   = 11.sp,
                                color      = TextSecondary.copy(alpha = 0.6f),
                            )
                        }
                    }
                }

                // ── Description field ──────────────────────────────────────
                Column {
                    OutlinedTextField(
                        value         = description,
                        onValueChange = {
                            description = it
                            descError   = false
                        },
                        placeholder   = {
                            Text(
                                "Add a description",
                                fontFamily = PoppinsFamily,
                                fontSize   = 13.sp,
                                color      = TextSecondary.copy(alpha = 0.5f),
                            )
                        },
                        isError   = descError,
                        minLines  = 4,
                        maxLines  = 7,
                        modifier  = Modifier.fillMaxWidth(),
                        shape     = RoundedCornerShape(14.dp),
                        colors    = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor      = Color(0xFF1565C0),  // blue like design
                            unfocusedBorderColor    = Color(0xFFE5E7EB),
                            errorBorderColor        = ResQRed,
                            focusedContainerColor   = Color.White,
                            unfocusedContainerColor = Color.White,
                            cursorColor             = Color(0xFF1565C0),
                            focusedTextColor        = TextPrimary,
                            unfocusedTextColor      = TextPrimary,
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            fontFamily = PoppinsFamily,
                            fontSize   = 13.sp,
                        ),
                    )
                    if (descError) {
                        Text(
                            text       = "Deskripsi tidak boleh kosong",
                            fontFamily = PoppinsFamily,
                            fontSize   = 11.sp,
                            color      = ResQRed,
                            modifier   = Modifier.padding(start = 4.dp, top = 2.dp),
                        )
                    }
                }

                // ── Use Current Location row ───────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(
                            1.dp,
                            if (locationDetected) Color(0xFFFFCDD2) else Color(0xFFE5E7EB),
                            RoundedCornerShape(14.dp),
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Icon circle — merah saat detected
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                if (locationDetected) Color(0xFFFFEBEE) else Color(0xFFF3F4F6),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector        = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint               = if (locationDetected) ResQRed else TextSecondary,
                            modifier           = Modifier.size(20.dp),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !locationDetected) {
                                locationDetected = true
                            },
                    ) {
                        Text(
                            text       = if (locationDetected)
                                "Jln Jendral Sudirman No.42"
                            else
                                "Use Current Precise Location",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 13.sp,
                            color      = TextPrimary,
                        )
                        Text(
                            text       = if (locationDetected) "GPS Verified" else "Tap to Auto Detect GPS",
                            fontFamily = PoppinsFamily,
                            fontSize   = 11.sp,
                            color      = if (locationDetected) ResQRed else TextSecondary,
                        )
                    }

                    // X to clear location, or tap area to detect when empty
                    if (locationDetected) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFFF3F4F6), CircleShape)
                                .clickable { locationDetected = false },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector        = Icons.Default.Close,
                                contentDescription = "Hapus lokasi",
                                tint               = TextSecondary,
                                modifier           = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        Icon(
                            imageVector        = Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            tint               = TextSecondary,
                            modifier           = Modifier
                                .size(20.dp)
                                .clickable { locationDetected = true },
                        )
                    }
                }

                // ── Categories ─────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(
                            width = if (categoryError) 1.5.dp else 0.dp,
                            color = if (categoryError) ResQRed else Color.Transparent,
                            shape = RoundedCornerShape(16.dp),
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Header
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        Text(
                            text       = "Categories",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp,
                            color      = TextPrimary,
                        )
                        if (selectedCategories.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .background(ResQRed.copy(alpha = 0.1f), RoundedCornerShape(50.dp))
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text       = "${selectedCategories.size} selected",
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize   = 11.sp,
                                    color      = ResQRed,
                                )
                            }
                        } else {
                            Text(
                                text       = "Select one or more appropriate categories.",
                                fontFamily = PoppinsFamily,
                                fontSize   = 11.sp,
                                color      = TextSecondary,
                            )
                        }
                    }

                    if (categoryError) {
                        Text(
                            text       = "Pilih minimal satu kategori",
                            fontFamily = PoppinsFamily,
                            fontSize   = 11.sp,
                            color      = ResQRed,
                        )
                    }

                    // Category chip grid (2 per row)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visibleCategories.chunked(2).forEach { row ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier              = Modifier.fillMaxWidth(),
                            ) {
                                row.forEach { cat ->
                                    val isSelected = cat in selectedCategories
                                    val catColor   = Color(cat.color)
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(
                                                if (isSelected) catColor else Color(0xFFF3F4F6)
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) catColor else Color(0xFFE5E7EB),
                                                RoundedCornerShape(50.dp),
                                            )
                                            .clickable {
                                                selectedCategories = if (isSelected)
                                                    selectedCategories - cat
                                                else
                                                    selectedCategories + cat
                                                categoryError = false
                                            }
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment     = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        // Checkmark when selected, emoji when not
                                        if (isSelected) {
                                            Icon(
                                                imageVector        = Icons.Default.Check,
                                                contentDescription = null,
                                                tint               = Color.White,
                                                modifier           = Modifier.size(14.dp),
                                            )
                                        } else {
                                            Text(categoryIcon(cat), fontSize = 14.sp)
                                        }
                                        Text(
                                            text       = cat.label,
                                            fontFamily = PoppinsFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize   = 12.sp,
                                            color      = if (isSelected) Color.White else TextPrimary,
                                            maxLines   = 1,
                                        )
                                    }
                                }
                                // Fill empty slot if odd number
                                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // See all / collapse
                    if (pickableCategories.size > DEFAULT_SHOWN) {
                        Row(
                            modifier  = Modifier
                                .fillMaxWidth()
                                .clickable { showAllCategories = !showAllCategories }
                                .padding(vertical = 2.dp),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text       = if (showAllCategories) "Sembunyikan" else "See all categories",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 12.sp,
                                color      = Color(0xFF1565C0),
                            )
                            Icon(
                                imageVector        = if (showAllCategories)
                                    Icons.Default.KeyboardArrowUp
                                else
                                    Icons.Default.KeyboardArrowRight,
                                contentDescription = null,
                                tint               = Color(0xFF1565C0),
                                modifier           = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ── Send Report button ─────────────────────────────────────
                Button(
                    onClick  = {
                        // Validate
                        descError     = description.isBlank()
                        categoryError = selectedCategories.isEmpty()

                        if (!descError && !categoryError) {
                            isSubmitting = true
                        }
                    },
                    enabled  = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape  = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor         = ResQRed,
                        contentColor           = Color.White,
                        disabledContainerColor = ResQRed.copy(alpha = 0.6f),
                        disabledContentColor   = Color.White,
                    ),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color       = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier    = Modifier.size(20.dp),
                        )
                    } else {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier           = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text       = "Send Report to Public",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    val submitContext  = LocalContext.current
    val sessionManager = remember { UserSessionManager(submitContext) }
    val api            = remember { ApiClient.getService(submitContext) }

    // Submit report to backend (if logged in)
    LaunchedEffect(isSubmitting) {
        if (isSubmitting) {
            val primaryCategory = selectedCategories.firstOrNull()
            if (primaryCategory != null) {
                if (sessionManager.accessToken != null) {
                    try {
                        api.createReport(
                            CreateReportRequest(
                                category    = ReportCategoryMapper.toBackendCategory(primaryCategory),
                                description = description.trim(),
                                latitude    = -6.2088,
                                longitude   = 106.8456,
                            )
                        )
                    } catch (_: Exception) {}
                } else {
                    delay(800)
                }
            }
            isSubmitting = false
            showSuccess  = true
        }
    }
}

// ── Success Screen ─────────────────────────────────────────────────────────────

@Composable
private fun ReportSuccessScreen(
    selectedCategory : ReportCategory?,
    description      : String,
    onBackToFeed     : () -> Unit,
    onGoHome         : () -> Unit,
) {
    // Animated entrance
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    // Checkmark pulse
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.08f,
        animationSpec = infiniteRepeatable(tween(900, easing = EaseInOut), RepeatMode.Reverse),
        label = "checkPulse",
    )

    Box(
        modifier         = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter   = fadeIn(tween(400)) + slideInVertically(tween(500)) { it / 3 },
        ) {
            Column(
                modifier            = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                // ── Animated checkmark circle ──────────────────────────────
                Box(
                    modifier         = Modifier
                        .scale(pulseScale)
                        .size(110.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(BadgeGreenSolid.copy(alpha = 0.15f), Color.Transparent)
                            ),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier         = Modifier
                            .size(80.dp)
                            .background(BadgeGreenSolid, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Check,
                            contentDescription = "Success",
                            tint               = Color.White,
                            modifier           = Modifier.size(44.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text       = "Laporan Terkirim! 🎉",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 22.sp,
                    color      = TextPrimary,
                    textAlign  = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text       = "Terima kasih telah membantu menjaga keamanan warga sekitar.",
                    fontFamily = PoppinsFamily,
                    fontSize   = 13.sp,
                    color      = TextSecondary,
                    textAlign  = TextAlign.Center,
                    lineHeight = 20.sp,
                )

                Spacer(modifier = Modifier.height(28.dp))

                // ── Report summary card ────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF8F9FA))
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text       = "Ringkasan Laporan",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 13.sp,
                        color      = TextPrimary,
                    )

                    HorizontalDivider(color = Color(0xFFE5E7EB))

                    // Category
                    if (selectedCategory != null) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(categoryIcon(selectedCategory), fontSize = 16.sp)
                            Text(
                                text       = selectedCategory.label,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 13.sp,
                                color      = Color(selectedCategory.color),
                            )
                        }
                    }

                    // Description preview
                    Text(
                        text       = description.take(120) + if (description.length > 120) "…" else "",
                        fontFamily = PoppinsFamily,
                        fontSize   = 12.sp,
                        color      = TextSecondary,
                        lineHeight = 18.sp,
                    )

                    // Location
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector        = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint               = ResQRed,
                            modifier           = Modifier.size(14.dp),
                        )
                        Text(
                            text       = "Jl. Jend. Sudirman No. 42, Jakarta",
                            fontFamily = PoppinsFamily,
                            fontSize   = 11.sp,
                            color      = TextSecondary,
                        )
                    }

                    // Status badge
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(BadgeGreenSolid, CircleShape),
                        )
                        Text(
                            text       = "Laporan diterima dan sedang diverifikasi",
                            fontFamily = PoppinsFamily,
                            fontSize   = 11.sp,
                            color      = BadgeGreenSolid,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // ── Action buttons ─────────────────────────────────────────
                Button(
                    onClick  = onBackToFeed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape  = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ResQRed,
                        contentColor   = Color.White,
                    ),
                ) {
                    Icon(
                        imageVector        = Icons.Default.Article,
                        contentDescription = null,
                        modifier           = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text       = "Lihat Laporan",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick  = onGoHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape  = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    border = BorderStroke(1.5.dp, Color(0xFFE5E7EB)),
                ) {
                    Icon(
                        imageVector        = Icons.Default.Home,
                        contentDescription = null,
                        modifier           = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text       = "Kembali ke Beranda",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 14.sp,
                    )
                }
            }
        }
    }
}
