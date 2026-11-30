package com.example.resq.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Signpost
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.data.CitizenReport
import com.example.resq.data.DummyReports
import com.example.resq.ui.components.AdminBottomNavBar
import com.example.resq.ui.components.InitialAvatar
import com.example.resq.ui.theme.BackgroundLight
import com.example.resq.ui.theme.PoppinsFamily
import com.example.resq.ui.theme.ResQRed
import com.example.resq.ui.theme.TextPrimary
import com.example.resq.ui.theme.TextSecondary

// Forward declaration — TotalUserScreen lives in the same package
// (imported implicitly; no explicit import needed within the same package)

private data class AdminStatItem(
    val icon  : ImageVector,
    val value : String,
    val label : String,
    val route : String,
)

private data class AdminUserRow(
    val name     : String,
    val email    : String,
    val contacts : Int,
)

private val dummyAdminUsers = listOf(
    AdminUserRow("ForestGump", "gumpfor@gmail.com", 3),
    AdminUserRow("Budi Santoso", "budi.santoso@gmail.com", 2),
    AdminUserRow("Siti Rahma", "siti.rahma@gmail.com", 3),
    AdminUserRow("Andi Wijaya", "andi.wijaya@gmail.com", 1),
)

/**
 * Root Admin Screen with 5-tab AdminBottomNavBar:
 * - home    : Admin Dashboard (2x2 stat cards matching mockup)
 * - guide   : Operational Guides management
 * - users   : Registered Users list
 * - report  : Incident Reports feed moderation
 * - profile : Admin profile & Logout
 */
@Composable
fun AdminScreen(
    adminName  : String = "Admin ResQ",
    adminEmail : String = "admin@resq.id",
    onLogout   : () -> Unit = {},
) {
    var selectedRoute   by remember { mutableStateOf("home") }
    var showTotalUser   by remember { mutableStateOf(false) }
    var guides by remember {
        mutableStateOf(
            listOf(
                "SOS Operational Guide" to "Hold HELP button for 3 seconds to send emergency alert & location.",
            )
        )
    }
    var reports by remember { mutableStateOf(DummyReports.all) }

    // ── Show TotalUserScreen as a full overlay when triggered ─────────────────
    if (showTotalUser) {
        TotalUserScreen(onBack = { showTotalUser = false })
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
    ) {
        when (selectedRoute) {
            "home" -> AdminDashboardTab(
                guidesCount     = guides.size,
                onCardClick     = { route -> selectedRoute = route },
                onTotalUserClick = { showTotalUser = true },
            )
            "guide" -> AdminGuideTab(
                guides     = guides,
                onAddGuide = { title, desc -> guides = guides + (title to desc) },
            )
            "users" -> AdminUsersTab(users = dummyAdminUsers)
            "report" -> AdminReportTab(
                reports        = reports,
                onDeleteReport = { id -> reports = reports.filterNot { it.id == id } },
            )
            "profile" -> AdminProfileTab(
                adminName  = adminName,
                adminEmail = adminEmail,
                onLogout   = onLogout,
            )
        }

        AdminBottomNavBar(
            selectedRoute  = selectedRoute,
            onItemSelected = { selectedRoute = it },
            modifier       = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun AdminDashboardTab(
    guidesCount      : Int,
    onCardClick      : (String) -> Unit,
    onTotalUserClick : () -> Unit = {},
) {
    val stats = listOf(
        AdminStatItem(Icons.Outlined.PersonOutline, "114k", "Total user in app", "users"),
        AdminStatItem(Icons.Outlined.Signpost, "$guidesCount", "Total Guides", "guide"),
        AdminStatItem(Icons.Outlined.Assignment, "225k", "Total incident reports", "report"),
        AdminStatItem(Icons.Outlined.Groups, "419k", "Total Emergency Contacts", "users"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 100.dp),
    ) {
        Text(
            text       = "Dashboard",
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize   = 24.sp,
            color      = TextPrimary,
        )

        Spacer(modifier = Modifier.height(22.dp))

        // 2x2 Grid matching mockup
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            stats.chunked(2).forEach { rowItems ->
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    rowItems.forEach { item ->
                        AdminStatCard(
                            item     = item,
                            onClick  = {
                                // "Total user in app" card → dedicated detail screen
                                if (item.label == "Total user in app") onTotalUserClick()
                                else onCardClick(item.route)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    item     : AdminStatItem,
    onClick  : () -> Unit,
    modifier : Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .height(152.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(18.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(ResQRed, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector        = item.icon,
                    contentDescription = item.label,
                    tint               = Color.White,
                    modifier           = Modifier.size(22.dp),
                )
            }

            Column {
                Text(
                    text       = item.value,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 26.sp,
                    color      = TextPrimary,
                )
                Text(
                    text       = item.label,
                    fontFamily = PoppinsFamily,
                    fontSize   = 11.sp,
                    color      = TextSecondary,
                    lineHeight = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun AdminGuideTab(
    guides     : List<Pair<String, String>>,
    onAddGuide : (String, String) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 100.dp),
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Text(
                text       = "Guides",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize   = 22.sp,
                color      = TextPrimary,
            )
            Button(
                onClick = { showAddDialog = true },
                shape   = RoundedCornerShape(10.dp),
                colors  = ButtonDefaults.buttonColors(containerColor = ResQRed),
            ) {
                Text("+ Add Guide", fontFamily = PoppinsFamily, fontSize = 12.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(guides) { (title, desc) ->
                Card(
                    shape  = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(title, fontFamily = PoppinsFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(desc, fontFamily = PoppinsFamily, fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor   = Color.White,
            title            = { Text("Add Guide", fontFamily = PoppinsFamily, fontWeight = FontWeight.Bold) },
            text             = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value         = title,
                        onValueChange = { title = it },
                        label         = { Text("Title", fontFamily = PoppinsFamily) },
                        singleLine    = true,
                    )
                    OutlinedTextField(
                        value         = desc,
                        onValueChange = { desc = it },
                        label         = { Text("Description", fontFamily = PoppinsFamily) },
                    )
                }
            },
            confirmButton    = {
                TextButton(onClick = {
                    if (title.isNotBlank() && desc.isNotBlank()) {
                        onAddGuide(title.trim(), desc.trim())
                        showAddDialog = false
                    }
                }) {
                    Text("Save", color = ResQRed, fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton    = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = TextSecondary, fontFamily = PoppinsFamily)
                }
            },
        )
    }
}

@Composable
private fun AdminUsersTab(users: List<AdminUserRow>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 100.dp),
    ) {
        Text(
            text       = "Users",
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize   = 22.sp,
            color      = TextPrimary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(users) { user ->
                Card(
                    shape  = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier          = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        InitialAvatar(name = user.name, size = 42.dp, fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.name, fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
                            Text(user.email, fontFamily = PoppinsFamily, fontSize = 11.sp, color = TextSecondary)
                        }
                        Text(
                            text       = "${user.contacts} SOS",
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 11.sp,
                            color      = ResQRed,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReportTab(
    reports        : List<CitizenReport>,
    onDeleteReport : (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 100.dp),
    ) {
        Text(
            text       = "Incident Reports",
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Bold,
            fontSize   = 22.sp,
            color      = TextPrimary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(reports, key = { it.id }) { report ->
                Card(
                    shape  = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier          = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text       = "${report.category.label} · ${report.authorName}",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 13.sp,
                                color      = ResQRed,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text       = report.description,
                                fontFamily = PoppinsFamily,
                                fontSize   = 12.sp,
                                color      = TextPrimary,
                                maxLines   = 2,
                                overflow   = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { onDeleteReport(report.id) }) {
                            Icon(
                                imageVector        = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete Report",
                                tint               = ResQRed,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminProfileTab(
    adminName  : String,
    adminEmail : String,
    onLogout   : () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 100.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFEB2A2E), Color(0xFFD01B20))))
                .statusBarsPadding()
                .padding(20.dp),
            contentAlignment = Alignment.BottomStart,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialAvatar(name = adminName, size = 56.dp, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(adminName, fontFamily = PoppinsFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                    Text(adminEmail, fontFamily = PoppinsFamily, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick  = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(50.dp),
            shape  = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ResQRed, contentColor = Color.White),
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout", fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}
