package com.example.resq.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.components.InitialAvatar
import com.example.resq.ui.theme.BackgroundLight
import com.example.resq.ui.theme.PoppinsFamily
import com.example.resq.ui.theme.ResQRed
import com.example.resq.ui.theme.TextPrimary
import com.example.resq.ui.theme.TextSecondary

// ── Dummy data ────────────────────────────────────────────────────────────────

private data class NewUserEntry(val name: String, val email: String, val timeLabel: String)

private enum class UserPeriod(val label: String) {
    TODAY("Today"), WEEKLY("Weekly"), MONTHLY("Monthly")
}

private data class PeriodData(
    val totalGrowthLabel : String,       // e.g. "+1.0% from yesterday"
    val activeUsers      : String,
    val newUsersLabel    : String,
    val chartBars        : List<Float>,  // relative heights 0..1
    val barLabels        : List<String>,
    val chartTitle       : String,       // "128 registrations"
    val newestTitle      : String,       // "Newest users today"
    val newestUsers      : List<NewUserEntry>,
)

private val periodDataMap = mapOf(
    UserPeriod.TODAY to PeriodData(
        totalGrowthLabel = "+1.0% from yesterday",
        activeUsers      = "1.248",
        newUsersLabel    = "128",
        chartBars        = listOf(0.3f, 0.4f, 0.35f, 1.0f, 0.55f, 0.5f),
        barLabels        = listOf("00", "02", "04", "06", "08", "10"),
        chartTitle       = "128 registrations",
        newestTitle      = "Newest users today",
        newestUsers      = listOf(
            NewUserEntry("Andi Pratama",  "andi.p@example.com",  "12:45"),
            NewUserEntry("Siti Nurhaliza","siti.n@example.com",  "12:32"),
            NewUserEntry("Budi Santoso",  "budi.s@example.com",  "11:50"),
        ),
    ),
    UserPeriod.WEEKLY to PeriodData(
        totalGrowthLabel = "+1.0% from last week",
        activeUsers      = "1.248",
        newUsersLabel    = "1.283",
        chartBars        = listOf(0.4f, 0.5f, 0.45f, 1.0f, 0.6f, 0.55f, 0.7f),
        barLabels        = listOf("Sun", "Mon", "Tues", "Wed", "Thu", "Fri", "Sat"),
        chartTitle       = "1.2k registrations",
        newestTitle      = "Newest users this week",
        newestUsers      = listOf(
            NewUserEntry("Andi Pratama",  "andi.p@example.com",  "Sat"),
            NewUserEntry("Siti Nurhaliza","siti.n@example.com",  "Sat"),
            NewUserEntry("Rina Kartika",  "rina.k@example.com",  "Fri"),
        ),
    ),
    UserPeriod.MONTHLY to PeriodData(
        totalGrowthLabel = "+1.0% from last month",
        activeUsers      = "1.248",
        newUsersLabel    = "5.324",
        chartBars        = listOf(0.5f, 0.65f, 0.8f, 1.0f),
        barLabels        = listOf("Mgg1", "Mgg2", "Mgg3", "Mgg4"),
        chartTitle       = "5.3k registrations",
        newestTitle      = "Newest users this month",
        newestUsers      = listOf(
            NewUserEntry("Andi Pratama",  "andi.p@example.com",  "Mgg4"),
            NewUserEntry("Siti Nurhaliza","siti.n@example.com",  "Mgg4"),
            NewUserEntry("Hendra Gunawan","hendra.g@example.com","Mgg3"),
        ),
    ),
)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun TotalUserScreen(
    onBack         : () -> Unit = {},
    onViewAllClick : () -> Unit = {},
    onUserClick    : (AdminUserRow) -> Unit = {},
) {
    var selectedPeriod by remember { mutableStateOf(UserPeriod.TODAY) }
    val data = periodDataMap[selectedPeriod]!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
    ) {
        // ── Top bar ──────────────────────────────────────────────────────────
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint               = TextPrimary,
                )
            }
            Text(
                text       = "Total User",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp,
                color      = TextPrimary,
                modifier   = Modifier.padding(start = 4.dp),
            )
        }

        // ── Period pill tabs ─────────────────────────────────────────────────
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            UserPeriod.entries.forEach { period ->
                val active = period == selectedPeriod
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) Color(0xFF1A1A1A) else Color(0xFFE8E8E8))
                        .clickable { selectedPeriod = period }
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text       = period.label,
                        fontFamily = PoppinsFamily,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize   = 13.sp,
                        color      = if (active) Color.White else TextSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Scrollable content ───────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Summary card ─────────────────────────────────────────────────
            Card(
                shape    = RoundedCornerShape(18.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text       = "Total User",
                        fontFamily = PoppinsFamily,
                        fontSize   = 12.sp,
                        color      = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text       = "144k",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 32.sp,
                            color      = TextPrimary,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        // Growth badge
                        Row(
                            modifier          = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector        = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint               = Color(0xFF2E7D32),
                                modifier           = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text       = data.totalGrowthLabel,
                                fontFamily = PoppinsFamily,
                                fontSize   = 10.sp,
                                color      = Color(0xFF2E7D32),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        StatMiniItem(
                            label  = when (selectedPeriod) {
                                UserPeriod.TODAY   -> "Active users"
                                UserPeriod.WEEKLY  -> "Active users"
                                UserPeriod.MONTHLY -> "Active users aktif"
                            },
                            value  = data.activeUsers,
                            modifier = Modifier.weight(1f),
                        )
                        StatMiniItem(
                            label  = "New user",
                            value  = data.newUsersLabel,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // ── New Users chart card ──────────────────────────────────────────
            Card(
                shape    = RoundedCornerShape(18.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text       = "New Users",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 15.sp,
                                color      = TextPrimary,
                            )
                            Text(
                                text       = data.chartTitle,
                                fontFamily = PoppinsFamily,
                                fontSize   = 11.sp,
                                color      = TextSecondary,
                            )
                        }
                        Text(
                            text       = selectedPeriod.label,
                            fontFamily = PoppinsFamily,
                            fontSize   = 11.sp,
                            color      = TextSecondary,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Bar chart
                    SimpleBarChart(
                        bars      = data.chartBars,
                        labels    = data.barLabels,
                        maxHeight = 80.dp,
                    )
                }
            }

            // ── Newest users card ─────────────────────────────────────────────
            Card(
                shape    = RoundedCornerShape(18.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        Text(
                            text       = data.newestTitle,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 14.sp,
                            color      = TextPrimary,
                        )
                        Text(
                            text     = "View all",
                            fontFamily = PoppinsFamily,
                            fontSize = 12.sp,
                            color    = ResQRed,
                            modifier = Modifier.clickable { onViewAllClick() },
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    data.newestUsers.forEachIndexed { index, user ->
                        if (index > 0) HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color    = Color(0xFFF5F5F5),
                        )
                        Row(
                            modifier          = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val matched = dummyAdminUsersList.find {
                                        it.name.equals(user.name, ignoreCase = true)
                                    } ?: AdminUserRow(
                                        name     = user.name,
                                        username = user.name.lowercase().replace(" ", ""),
                                        email    = user.email,
                                        phone    = "+62 81205813437",
                                        contacts = 2,
                                    )
                                    onUserClick(matched)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InitialAvatar(name = user.name, size = 38.dp, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text       = user.name,
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize   = 13.sp,
                                    color      = TextPrimary,
                                )
                                Text(
                                    text       = user.email,
                                    fontFamily = PoppinsFamily,
                                    fontSize   = 11.sp,
                                    color      = TextSecondary,
                                )
                            }
                            Text(
                                text       = user.timeLabel,
                                fontFamily = PoppinsFamily,
                                fontSize   = 11.sp,
                                color      = TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

@Composable
private fun StatMiniItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text       = label,
            fontFamily = PoppinsFamily,
            fontSize   = 10.sp,
            color      = TextSecondary,
        )
        Text(
            text       = value,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize   = 18.sp,
            color      = TextPrimary,
        )
    }
}

@Composable
private fun SimpleBarChart(
    bars      : List<Float>,
    labels    : List<String>,
    maxHeight : Dp = 80.dp,
) {
    Column {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .height(maxHeight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment     = Alignment.Bottom,
        ) {
            bars.forEachIndexed { index, ratio ->
                val isMax = ratio == bars.max()
                Column(
                    horizontalAlignment   = Alignment.CenterHorizontally,
                    verticalArrangement   = Arrangement.Bottom,
                    modifier              = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .fillMaxHeight(ratio)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                if (isMax) ResQRed else Color(0xFFFFCDD2)
                            ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // X-axis labels
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            labels.forEach { lbl ->
                Text(
                    text       = lbl,
                    fontFamily = PoppinsFamily,
                    fontSize   = 9.sp,
                    color      = TextSecondary,
                    modifier   = Modifier.weight(1f),
                )
            }
        }
    }
}
