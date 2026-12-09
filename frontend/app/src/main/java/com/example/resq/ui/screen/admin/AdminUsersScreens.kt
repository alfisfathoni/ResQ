package com.example.resq.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.data.CitizenReport
import com.example.resq.ui.components.InitialAvatar
import com.example.resq.ui.theme.BackgroundLight
import com.example.resq.ui.theme.BadgeGreenSolid
import com.example.resq.ui.theme.PoppinsFamily
import com.example.resq.ui.theme.ResQRed
import com.example.resq.ui.theme.TextPrimary
import com.example.resq.ui.theme.TextSecondary

data class AdminUserRow(
    val name     : String,
    val username : String,
    val email    : String,
    val phone    : String,
    val contacts : Int,
)

val dummyAdminUsersList = listOf(
    AdminUserRow("Forest Gump",   "forrestgump211", "gumpfor@gmail.com",      "+62 812058134379", 3),
    AdminUserRow("Andi Pratama",  "andipratama",   "andi.p@example.com",     "+62 813456789012", 2),
    AdminUserRow("Siti Nurhaliza","sitinurhaliza", "siti.n@example.com",     "+62 815678901234", 3),
    AdminUserRow("Budi Santoso",  "budisantoso",   "budi.santoso@gmail.com", "+62 817890123456", 2),
    AdminUserRow("Andi Wijaya",   "andiwijaya",    "andi.wijaya@gmail.com",  "+62 819012345678", 1),
)

/**
 * Full User List screen (opened from "View all" in TotalUserScreen).
 */
@Composable
fun UserListScreen(
    users       : List<AdminUserRow> = dummyAdminUsersList,
    onBack      : () -> Unit = {},
    onUserClick : (AdminUserRow) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredUsers = remember(users, searchQuery) {
        if (searchQuery.isBlank()) users
        else users.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.username.contains(searchQuery, ignoreCase = true) ||
                it.email.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding(),
    ) {
        // ── Top bar ──────────────────────────────────────────────────────────
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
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
                text       = "User list",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp,
                color      = TextPrimary,
                modifier   = Modifier.padding(start = 4.dp),
            )
        }

        // ── Search bar ───────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(4.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector        = Icons.Default.Search,
                contentDescription = "Search",
                tint               = TextSecondary,
                modifier           = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text       = "Search User",
                        fontFamily = PoppinsFamily,
                        fontSize   = 13.sp,
                        color      = TextSecondary.copy(alpha = 0.6f),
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
                    modifier      = Modifier.fillMaxWidth(),
                )
            }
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

        Spacer(modifier = Modifier.height(14.dp))

        // ── User list ────────────────────────────────────────────────────────
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding      = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(filteredUsers) { user ->
                Card(
                    shape     = RoundedCornerShape(16.dp),
                    colors    = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier  = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onUserClick(user) },
                ) {
                    Row(
                        modifier          = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        InitialAvatar(name = user.name, size = 44.dp, fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text       = user.name,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 14.sp,
                                color      = TextPrimary,
                            )
                            Text(
                                text       = user.email,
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

/**
 * User Detail screen matching "Admin Users - Detail" mockup.
 */
@Composable
fun UserDetailScreen(
    user           : AdminUserRow,
    reports        : List<CitizenReport>,
    onBack         : () -> Unit = {},
    onDeleteReport : (Int) -> Unit = {},
) {
    var showAllReports by remember { mutableStateOf(false) }
    val displayedReports = if (showAllReports) reports else reports.take(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding(),
    ) {
        // ── Top bar ──────────────────────────────────────────────────────────
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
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
                text       = "User Detail",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp,
                color      = TextPrimary,
                modifier   = Modifier.padding(start = 4.dp),
            )
        }

        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding      = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // ── Profile header ───────────────────────────────────────────────
            item {
                Column(
                    modifier            = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        InitialAvatar(name = user.name, size = 104.dp, fontSize = 36.sp)
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(BadgeGreenSolid)
                                .border(2.5.dp, BackgroundLight, CircleShape),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text       = user.username,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 18.sp,
                        color      = TextPrimary,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    UserDetailInfoRow(Icons.Outlined.Person, user.name)
                    UserDetailInfoRow(Icons.Outlined.Phone, user.phone)
                    UserDetailInfoRow(Icons.Outlined.Email, user.email)
                }
            }

            // ── Reports section header ───────────────────────────────────────
            item {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Text(
                        text       = "Reports",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp,
                        color      = TextPrimary,
                    )
                    Row(
                        modifier = Modifier
                            .shadow(4.dp, RoundedCornerShape(50.dp))
                            .clip(RoundedCornerShape(50.dp))
                            .background(ResQRed)
                            .clickable { showAllReports = !showAllReports }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text       = if (showAllReports) "Show less" else "View more",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 12.sp,
                            color      = Color.White,
                        )
                        Icon(
                            imageVector        = if (showAllReports) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint               = Color.White,
                            modifier           = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // ── User report cards ────────────────────────────────────────────
            if (displayedReports.isEmpty()) {
                item {
                    Box(
                        modifier         = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text       = "Belum ada laporan dari user ini",
                            fontFamily = PoppinsFamily,
                            fontSize   = 13.sp,
                            color      = TextSecondary,
                        )
                    }
                }
            } else {
                items(displayedReports, key = { it.id }) { report ->
                    AdminUserReportCard(
                        report         = report,
                        onDeleteReport = { onDeleteReport(report.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun UserDetailInfoRow(icon: ImageVector, text: String) {
    Row(
        modifier              = Modifier.padding(vertical = 2.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector        = icon,
            contentDescription = null,
            tint               = TextSecondary,
            modifier           = Modifier.size(15.dp),
        )
        Text(
            text       = text,
            fontFamily = PoppinsFamily,
            fontSize   = 12.sp,
            color      = TextSecondary,
        )
    }
}

@Composable
private fun AdminUserReportCard(
    report         : CitizenReport,
    onDeleteReport : () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        shape     = RoundedCornerShape(18.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier  = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialAvatar(name = report.authorName, size = 38.dp, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = report.authorName,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 13.sp,
                        color      = TextPrimary,
                    )
                    Text(
                        text       = report.timeAgo,
                        fontFamily = PoppinsFamily,
                        fontSize   = 11.sp,
                        color      = TextSecondary,
                    )
                }
                Box {
                    Icon(
                        imageVector        = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint               = TextSecondary,
                        modifier           = Modifier
                            .size(20.dp)
                            .clickable { showMenu = true },
                    )
                    DropdownMenu(
                        expanded         = showMenu,
                        onDismissRequest = { showMenu = false },
                    ) {
                        DropdownMenuItem(
                            text    = { Text("Hapus Laporan", fontFamily = PoppinsFamily, fontSize = 13.sp, color = ResQRed) },
                            onClick = {
                                showMenu = false
                                onDeleteReport()
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Red category pill
            Row(
                modifier = Modifier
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
                    text       = report.category.label,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 11.sp,
                    color      = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Photo placeholder banner
            val (c1, c2) = report.placeholderGradient ?: Pair(0xFF2D3436L, 0xFF636E72L)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Color(c1), Color(c2)))),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text       = report.description,
                fontFamily = PoppinsFamily,
                fontSize   = 12.sp,
                lineHeight = 17.sp,
                color      = TextPrimary,
            )
        }
    }
}
