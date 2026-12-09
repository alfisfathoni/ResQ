package com.example.resq.ui.screen

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbUpOffAlt
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.data.CitizenReport
import com.example.resq.data.ReportCategory
import com.example.resq.data.ReportCategoryMapper
import com.example.resq.data.ReportComment
import com.example.resq.data.UserSessionManager
import com.example.resq.data.remote.ApiClient
import com.example.resq.data.remote.CreateCommentRequest
import com.example.resq.ui.components.CurrentAddressCard
import com.example.resq.ui.components.ResQBottomNavBar
import com.example.resq.ui.theme.*
import kotlinx.coroutines.launch

// ── Internal navigation ────────────────────────────────────────────────────────
private sealed class ReportSubScreen {
    object Feed   : ReportSubScreen()
    object Create : ReportSubScreen()
}

/**
 * Report Screen with internal navigation:
 * Feed → CreateReportScreen (full screen, inside same composable tree)
 *
 * Bottom nav stays wired to the parent Fragment navigation host.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onNavItemSelected   : (String) -> Unit = {},
    onCommunityFabClick : () -> Unit       = {},
) {
    val context        = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sessionManager = remember { UserSessionManager(context) }
    val api            = remember { ApiClient.getService(context) }
    var subScreen by remember { mutableStateOf<ReportSubScreen>(ReportSubScreen.Feed) }
    var reports by remember { mutableStateOf<List<CitizenReport>>(emptyList()) }
    var activeCategory by remember { mutableStateOf(ReportCategory.ALL) }
    var visibleCount   by remember { mutableIntStateOf(3) }
    var commentingReportId by remember { mutableStateOf<Int?>(null) }

    // Fetch live reports feed from backend when logged in
    LaunchedEffect(subScreen) {
        if (subScreen == ReportSubScreen.Feed && sessionManager.accessToken != null) {
            try {
                val res = api.getReports(limit = 30)
                val items = res.body()?.data
                if (res.isSuccessful && items != null) {
                    reports = items.mapIndexed { idx, dto ->
                        val cat = ReportCategoryMapper.fromBackendCategory(dto.category)
                        val authorName = dto.author?.fullName?.ifBlank { dto.author.username } ?: "Anonim"
                        val distText = dto.distanceKm?.let { "${it}km from you" } ?: "Dekat Anda"
                        CitizenReport(
                            id                  = idx + 1000,
                            authorName          = authorName,
                            authorInitial       = authorName.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                            authorColor         = cat.color,
                            timeAgo             = dto.createdAt.take(10),
                            distanceAway        = distText,
                            category            = cat,
                            description         = dto.description ?: dto.title,
                            imageRes            = null,
                            placeholderGradient = Pair(0xFF1A1A2E, 0xFF16213E),
                            upvotes             = dto.likeCount,
                            isUpvoted           = dto.likedByMe,
                            comments            = dto.commentCount,
                            backendId           = dto.id,
                            imageUrl            = dto.media?.mediaUrl,
                        )
                    }
                }
            } catch (_: Exception) {}
        }
    }

    // Route to Create screen
    when (subScreen) {
        is ReportSubScreen.Create -> {
            CreateReportScreen(
                onBack    = {
                    subScreen = ReportSubScreen.Feed
                },
                onSuccess = {
                    subScreen = ReportSubScreen.Feed
                },
            )
            return
        }
        else -> { /* render feed below */ }
    }

    // ── Feed ───────────────────────────────────────────────────────────────────
    val allReports     = remember(activeCategory, reports) {
        if (activeCategory == ReportCategory.ALL) reports else reports.filter { it.category == activeCategory }
    }
    val visibleReports = remember(allReports, visibleCount) { allReports.take(visibleCount) }
    val hasMore        = visibleCount < allReports.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier       = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp),
        ) {
            // ── Current Address Card ───────────────────────────────────────
            item {
                Spacer(modifier = Modifier.height(16.dp))
                CurrentAddressCard(modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.height(14.dp))
            }

            // ── Hazard Banner ──────────────────────────────────────────────
            item {
                HazardBanner(
                    modifier       = Modifier.padding(horizontal = 16.dp),
                    onCreateReport = { subScreen = ReportSubScreen.Create },
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // ── Filter Chips ───────────────────────────────────────────────
            item {
                FilterChipsRow(
                    activeCategory = activeCategory,
                    onSelect       = { cat ->
                        activeCategory = cat
                        visibleCount   = 3
                    },
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── Section Title ──────────────────────────────────────────────
            item {
                Row(
                    modifier          = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text       = "Latest Citizen Reports",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp,
                        color      = TextPrimary,
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(ResQRed, CircleShape),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // ── Feed ───────────────────────────────────────────────────────
            if (allReports.isEmpty()) {
                item {
                    Box(
                        modifier         = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Belum ada laporan di area ini.",
                            fontFamily = PoppinsFamily,
                            color      = TextSecondary,
                            fontSize   = 13.sp,
                        )
                    }
                }
            } else {
                items(visibleReports, key = { it.id }) { report ->
                    ReportCard(
                        report         = report,
                        onUpvoteClick  = {
                            val wasUpvoted = report.isUpvoted
                            reports = reports.map { r ->
                                if (r.id == report.id) {
                                    r.copy(
                                        isUpvoted = !wasUpvoted,
                                        upvotes   = if (!wasUpvoted) r.upvotes + 1 else (r.upvotes - 1).coerceAtLeast(0)
                                    )
                                } else r
                            }
                            val bId = report.backendId
                            if (bId != null && sessionManager.accessToken != null) {
                                coroutineScope.launch {
                                    try {
                                        if (wasUpvoted) api.unlikeReport(bId) else api.likeReport(bId)
                                    } catch (_: Exception) {}
                                }
                            }
                        },
                        onCommentClick = {
                            commentingReportId = report.id
                            val bId = report.backendId
                            if (bId != null && sessionManager.accessToken != null) {
                                coroutineScope.launch {
                                    try {
                                        val cRes = api.getReportComments(bId)
                                        val list = cRes.body()?.data
                                        if (cRes.isSuccessful && list != null) {
                                            val newComments = list.map { c ->
                                                ReportComment(
                                                    authorName = c.author?.fullName?.ifBlank { c.author.username } ?: "Anonim",
                                                    text       = c.content,
                                                    timeAgo    = c.createdAt.take(10),
                                                    backendId  = c.id,
                                                )
                                            }
                                            reports = reports.map { r ->
                                                if (r.id == report.id) {
                                                    r.copy(
                                                        commentList = newComments,
                                                        comments    = newComments.size
                                                    )
                                                } else r
                                            }
                                        }
                                    } catch (_: Exception) {}
                                }
                            }
                        },
                        onShareClick   = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "[ResQ Report - ${report.category.label}] ${report.description}"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan"))
                        },
                        onFlagClick    = {
                            Toast.makeText(
                                context,
                                "Laporan ditandai untuk ditinjau",
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                        modifier       = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // ── Load More ──────────────────────────────────────────────────
            if (hasMore) {
                item {
                    Box(
                        modifier         = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFF1E2022))
                                .clickable { visibleCount += 3 }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "Tampilkan lebih banyak",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 13.sp,
                                color      = Color.White,
                            )
                            Icon(
                                Icons.Default.KeyboardArrowDown, null,
                                tint     = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // ── Bottom Nav ─────────────────────────────────────────────────────
        ResQBottomNavBar(
            selectedRoute  = "report",
            onItemSelected = onNavItemSelected,
            onFabClick     = onCommunityFabClick,
            modifier       = Modifier.align(Alignment.BottomCenter),
        )

        val activeCommentReport = commentingReportId?.let { id ->
            reports.find { it.id == id }
        }
        if (activeCommentReport != null) {
            ReportCommentsSheet(
                report        = activeCommentReport,
                onDismiss     = { commentingReportId = null },
                onPostComment = { text ->
                    val newComment = ReportComment(authorName = sessionManager.userName ?: "Anda", text = text.trim())
                    reports = reports.map { r ->
                        if (r.id == activeCommentReport.id) {
                            r.copy(
                                comments    = r.comments + 1,
                                commentList = r.commentList + newComment
                            )
                        } else r
                    }
                    val bId = activeCommentReport.backendId
                    if (bId != null && sessionManager.accessToken != null) {
                        coroutineScope.launch {
                            try {
                                api.createReportComment(bId, CreateCommentRequest(text.trim()))
                            } catch (_: Exception) {}
                        }
                    }
                },
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sub-components (Feed only)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun HazardBanner(
    modifier       : Modifier = Modifier,
    onCreateReport : () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color.White, Color(0xFFFFE4E6)),
                )
            )
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier         = Modifier
                    .size(46.dp)
                    .background(ResQRed, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector        = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint               = Color.White,
                    modifier           = Modifier.size(24.dp),
                )
            }
            Column {
                Text(
                    "Report Nearby Hazards",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    color      = TextPrimary,
                )
                Text(
                    "Help fellow citizens",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize   = 12.sp,
                    color      = TextPrimary,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick  = onCreateReport,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape  = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ResQRed,
                contentColor   = Color.White,
            ),
        ) {
            Icon(
                imageVector        = Icons.Default.CameraAlt,
                contentDescription = null,
                modifier           = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "+  Create a Report",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 14.sp,
            )
        }
    }
}

@Composable
private fun FilterChipsRow(
    activeCategory : ReportCategory,
    onSelect       : (ReportCategory) -> Unit,
) {
    LazyRow(
        contentPadding        = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(ReportCategory.entries) { cat ->
            val isActive = activeCategory == cat
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isActive) ResQRed else Color(0xFFE5E7EB))
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    cat.label,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 12.sp,
                    color      = if (isActive) Color.White else TextPrimary,
                )
            }
        }
    }
}

@Composable
private fun ReportCard(
    report         : CitizenReport,
    onUpvoteClick  : () -> Unit = {},
    onCommentClick : () -> Unit = {},
    onShareClick   : () -> Unit = {},
    onFlagClick    : () -> Unit = {},
    modifier       : Modifier = Modifier,
) {
    val catColor = Color(report.category.color)
    var showMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White),
    ) {
        // Header
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier         = Modifier
                    .size(40.dp)
                    .background(Color(report.authorColor), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    report.authorInitial,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    color      = Color.White,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    report.authorName,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.sp,
                    color      = TextPrimary,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Text(report.timeAgo, fontFamily = PoppinsFamily, fontSize = 11.sp, color = TextSecondary)
                    Text("·", color = TextSecondary, fontSize = 11.sp)
                    Text(report.distanceAway, fontFamily = PoppinsFamily, fontSize = 11.sp, color = ResQRed)
                }
            }
            Box {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "Menu",
                    tint               = TextSecondary,
                    modifier           = Modifier
                        .size(20.dp)
                        .clickable { showMenu = true },
                )
                DropdownMenu(
                    expanded        = showMenu,
                    onDismissRequest = { showMenu = false },
                ) {
                    DropdownMenuItem(
                        text    = { Text("Bagikan Laporan", fontFamily = PoppinsFamily, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onShareClick()
                        },
                    )
                    DropdownMenuItem(
                        text    = { Text("Laporkan Konten", fontFamily = PoppinsFamily, fontSize = 13.sp, color = ResQRed) },
                        onClick = {
                            showMenu = false
                            onFlagClick()
                        },
                    )
                }
            }
        }

        // Category chip
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(ResQRed)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector        = Icons.Outlined.Info,
                contentDescription = null,
                tint               = Color.White,
                modifier           = Modifier.size(13.dp),
            )
            Text(
                report.category.label,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 11.sp,
                color      = Color.White,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Photo placeholder
        val (c1, c2) = report.placeholderGradient ?: Pair(0xFF2D3436L, 0xFF636E72L)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Brush.verticalGradient(listOf(Color(c1), Color(c2)))),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f))
                        )
                    ),
            )
        }

        // Description
        Text(
            report.description,
            fontFamily = PoppinsFamily,
            fontSize   = 12.sp,
            color      = TextPrimary,
            lineHeight = 18.sp,
            maxLines   = 4,
            overflow   = TextOverflow.Ellipsis,
            modifier   = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )

        // Footer
        HorizontalDivider(color = Color(0xFFF0F2F5), thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 14.dp))
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            val upvoteColor = if (report.isUpvoted) ResQRed else TextSecondary
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier              = Modifier.clickable { onUpvoteClick() },
            ) {
                Icon(
                    imageVector        = if (report.isUpvoted) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
                    contentDescription = "Upvote",
                    tint               = upvoteColor,
                    modifier           = Modifier.size(16.dp),
                )
                Text(
                    text       = "${report.upvotes} helpful",
                    fontFamily = PoppinsFamily,
                    fontWeight = if (report.isUpvoted) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize   = 11.sp,
                    color      = upvoteColor,
                )
            }
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier              = Modifier.clickable { onCommentClick() },
            ) {
                Icon(Icons.Default.ChatBubbleOutline, "Comment", tint = TextSecondary,
                    modifier = Modifier.size(16.dp))
                Text("${report.comments} comments", fontFamily = PoppinsFamily,
                    fontSize = 11.sp, color = TextSecondary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportCommentsSheet(
    report        : CitizenReport,
    onDismiss     : () -> Unit,
    onPostComment : (String) -> Unit,
) {
    var commentText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = Color.White,
        shape            = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text       = "Komentar (${report.comments})",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp,
                color      = TextPrimary,
            )

            if (report.commentList.isEmpty()) {
                Text(
                    text       = "Belum ada komentar. Jadilah yang pertama berkomentar.",
                    fontFamily = PoppinsFamily,
                    fontSize   = 12.sp,
                    color      = TextSecondary,
                    modifier   = Modifier.padding(vertical = 8.dp),
                )
            } else {
                LazyColumn(
                    modifier            = Modifier.heightIn(max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(report.commentList) { comment ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF3F4F6))
                                .padding(12.dp),
                        ) {
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text       = comment.authorName,
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize   = 12.sp,
                                    color      = TextPrimary,
                                )
                                Text(
                                    text       = comment.timeAgo,
                                    fontFamily = PoppinsFamily,
                                    fontSize   = 10.sp,
                                    color      = TextSecondary,
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text       = comment.text,
                                fontFamily = PoppinsFamily,
                                fontSize   = 12.sp,
                                color      = TextPrimary,
                            )
                        }
                    }
                }
            }

            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value         = commentText,
                    onValueChange = { commentText = it },
                    placeholder   = {
                        Text(
                            text       = "Tulis komentar...",
                            fontFamily = PoppinsFamily,
                            fontSize   = 12.sp,
                            color      = TextSecondary.copy(alpha = 0.6f),
                        )
                    },
                    singleLine    = true,
                    modifier      = Modifier.weight(1f),
                    shape         = RoundedCornerShape(12.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = ResQRed,
                        unfocusedBorderColor = Color(0xFFE5E7EB),
                        cursorColor          = ResQRed,
                    ),
                )
                IconButton(
                    onClick  = {
                        if (commentText.isNotBlank()) {
                            onPostComment(commentText)
                            commentText = ""
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .background(ResQRed, RoundedCornerShape(12.dp)),
                ) {
                    Icon(
                        imageVector        = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Kirim",
                        tint               = Color.White,
                        modifier           = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
