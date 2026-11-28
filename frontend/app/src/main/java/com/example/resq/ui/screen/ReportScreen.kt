package com.example.resq.ui.screen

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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ThumbUpOffAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.data.CitizenReport
import com.example.resq.data.DummyReports
import com.example.resq.data.ReportCategory
import com.example.resq.ui.components.CurrentAddressCard
import com.example.resq.ui.components.ResQBottomNavBar
import com.example.resq.ui.theme.*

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
@Composable
fun ReportScreen(
    onNavItemSelected   : (String) -> Unit = {},
    onCommunityFabClick : () -> Unit       = {},
) {
    var subScreen by remember { mutableStateOf<ReportSubScreen>(ReportSubScreen.Feed) }

    // Route to Create screen
    when (subScreen) {
        is ReportSubScreen.Create -> {
            CreateReportScreen(
                onBack    = { subScreen = ReportSubScreen.Feed },
                onSuccess = { subScreen = ReportSubScreen.Feed },
            )
            return
        }
        else -> { /* render feed below */ }
    }

    // ── Feed ───────────────────────────────────────────────────────────────────
    var activeCategory by remember { mutableStateOf(ReportCategory.ALL) }
    var visibleCount   by remember { mutableIntStateOf(3) }

    val allReports     = remember(activeCategory) { DummyReports.byCategory(activeCategory) }
    val visibleReports = remember(allReports, visibleCount) { allReports.take(visibleCount) }
    val hasMore        = visibleCount < allReports.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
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
                        report   = report,
                        modifier = Modifier.padding(horizontal = 16.dp),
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFD32F2F), Color(0xFFF03738))))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier         = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Warning, null, tint = Color.White,
                        modifier = Modifier.size(22.dp))
                }
                Column {
                    Text(
                        "Report Nearby Hazards",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp,
                        color      = Color.White,
                    )
                    Text(
                        "Help fellow citizens",
                        fontFamily = PoppinsFamily,
                        fontSize   = 11.sp,
                        color      = Color.White.copy(alpha = 0.85f),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .clickable(onClick = onCreateReport)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(Icons.Default.CameraAlt, null, tint = ResQRed,
                    modifier = Modifier.size(16.dp))
                Text(
                    "+ Create a Report",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 12.sp,
                    color      = ResQRed,
                )
            }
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
            val isActive  = activeCategory == cat
            val catColor  = Color(cat.color)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(if (isActive) catColor else Color.White)
                    .border(
                        1.5.dp,
                        if (isActive) catColor else Color(0xFFE5E7EB),
                        RoundedCornerShape(50.dp),
                    )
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
    report   : CitizenReport,
    modifier : Modifier = Modifier,
) {
    val catColor = Color(report.category.color)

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
                    Icon(Icons.Default.LocationOn, null, tint = TextSecondary,
                        modifier = Modifier.size(11.dp))
                    Text(report.distanceAway, fontFamily = PoppinsFamily, fontSize = 11.sp, color = TextSecondary)
                }
            }
            Icon(Icons.Default.MoreVert, "Menu", tint = TextSecondary,
                modifier = Modifier.size(20.dp).clickable { })
        }

        // Category chip
        Box(
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(catColor)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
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
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier              = Modifier.clickable { },
            ) {
                Icon(Icons.Default.ThumbUpOffAlt, "Upvote", tint = TextSecondary,
                    modifier = Modifier.size(16.dp))
                Text("${report.upvotes} helpful", fontFamily = PoppinsFamily,
                    fontSize = 11.sp, color = TextSecondary)
            }
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier              = Modifier.clickable { },
            ) {
                Icon(Icons.Default.ChatBubbleOutline, "Comment", tint = TextSecondary,
                    modifier = Modifier.size(16.dp))
                Text("${report.comments} comments", fontFamily = PoppinsFamily,
                    fontSize = 11.sp, color = TextSecondary)
            }
        }
    }
}
