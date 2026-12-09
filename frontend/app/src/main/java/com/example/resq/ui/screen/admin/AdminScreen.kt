package com.example.resq.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.data.CitizenReport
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
    adminName         : String = "Admin ResQ",
    adminEmail        : String = "admin@resq.id",
    totalUsersLabel   : String = "114k",
    totalReportsLabel : String = "225k",
    totalSosLabel     : String = "419k",
    remoteGuides      : List<Pair<String, String>>? = null,
    remoteUsers       : List<AdminUserRow>? = null,
    remoteReports     : List<CitizenReport>? = null,
    onAddGuideApi     : (title: String, content: String) -> Unit = { _, _ -> },
    onDeleteReportApi : (backendId: String) -> Unit = {},
    onLogout          : () -> Unit = {},
) {
    var selectedRoute   by remember { mutableStateOf("home") }
    var showTotalUser   by remember { mutableStateOf(false) }
    var showUserList    by remember { mutableStateOf(false) }
    var selectedUser    by remember { mutableStateOf<AdminUserRow?>(null) }
    var localGuides by remember {
        mutableStateOf(
            listOf(
                "SOS Operational Guide" to "Hold HELP button for 3 seconds to send emergency alert & location.",
            )
        )
    }
    var localReports by remember { mutableStateOf<List<CitizenReport>>(emptyList()) }

    val guides  = remoteGuides ?: localGuides
    val users   = remoteUsers ?: emptyList()
    val reports = remoteReports ?: localReports

    // ── Overlay screens: UserDetail -> UserList -> TotalUser ─────────────────
    selectedUser?.let { user ->
        UserDetailScreen(
            user           = user,
            reports        = reports,
            onBack         = { selectedUser = null },
            onDeleteReport = { id ->
                reports.find { it.id == id }?.backendId?.let { onDeleteReportApi(it) }
                localReports = localReports.filterNot { it.id == id }
            },
        )
        return
    }

    if (showUserList) {
        UserListScreen(
            users       = users,
            onBack      = { showUserList = false },
            onUserClick = { user -> selectedUser = user },
        )
        return
    }

    if (showTotalUser) {
        TotalUserScreen(
            onBack         = { showTotalUser = false },
            onViewAllClick = { showUserList = true },
            onUserClick    = { user -> selectedUser = user },
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
    ) {
        when (selectedRoute) {
            "home" -> AdminDashboardTab(
                totalUsersLabel   = totalUsersLabel,
                guidesCount       = guides.size,
                totalReportsLabel = totalReportsLabel,
                totalSosLabel     = totalSosLabel,
                onCardClick       = { route -> selectedRoute = route },
                onTotalUserClick  = { showTotalUser = true },
            )
            "guide" -> AdminGuideTab(
                guides     = guides,
                onAddGuide = { title, desc ->
                    localGuides = localGuides + (title to desc)
                    onAddGuideApi(title, desc)
                },
            )
            "users" -> AdminUsersTab(
                users       = users,
                onUserClick = { user -> selectedUser = user },
            )
            "report" -> AdminReportTab(
                reports        = reports,
                onDeleteReport = { id ->
                    reports.find { it.id == id }?.backendId?.let { onDeleteReportApi(it) }
                    localReports = localReports.filterNot { it.id == id }
                },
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
    totalUsersLabel   : String = "114k",
    guidesCount       : Int,
    totalReportsLabel : String = "225k",
    totalSosLabel     : String = "419k",
    onCardClick       : (String) -> Unit,
    onTotalUserClick  : () -> Unit = {},
) {
    val stats = listOf(
        AdminStatItem(Icons.Outlined.PersonOutline, totalUsersLabel, "Total user in app", "users"),
        AdminStatItem(Icons.Outlined.Signpost, "$guidesCount", "Total Guides", "guide"),
        AdminStatItem(Icons.Outlined.Assignment, totalReportsLabel, "Total incident reports", "report"),
        AdminStatItem(Icons.Outlined.Groups, totalSosLabel, "Total Emergency Contacts", "users"),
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
private fun AdminUsersTab(
    users       : List<AdminUserRow>,
    onUserClick : (AdminUserRow) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredUsers = remember(users, searchQuery) {
        if (searchQuery.isBlank()) users
        else users.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.email.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ── Header ───────────────────────────────────────────────────────────
        item {
            Text(
                text       = "User Monitoring",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize   = 24.sp,
                color      = TextPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        // ── Summary Card (Total User / Active User / New User) ───────────────
        item {
            Card(
                shape     = RoundedCornerShape(18.dp),
                colors    = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier  = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(18.dp)),
            ) {
                Column(
                    modifier            = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text       = "Total User",
                        fontFamily = PoppinsFamily,
                        fontSize   = 12.sp,
                        color      = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text       = "144k",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 34.sp,
                        color      = TextPrimary,
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier          = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text       = "Active User",
                                fontFamily = PoppinsFamily,
                                fontSize   = 11.sp,
                                color      = TextSecondary,
                            )
                            Text(
                                text       = "1.248",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 18.sp,
                                color      = TextPrimary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(34.dp)
                                .background(Color(0xFFEEEEEE)),
                        )
                        Spacer(modifier = Modifier.width(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text       = "New User",
                                fontFamily = PoppinsFamily,
                                fontSize   = 11.sp,
                                color      = TextSecondary,
                            )
                            Text(
                                text       = "128",
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 18.sp,
                                color      = TextPrimary,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // ── Section Title & Search Bar ───────────────────────────────────────
        item {
            Text(
                text       = "Userlist",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize   = 20.sp,
                color      = TextPrimary,
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
        }

        // ── User Cards ───────────────────────────────────────────────────────
        if (filteredUsers.isEmpty()) {
            item {
                Box(
                    modifier         = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text       = "User tidak ditemukan",
                        fontFamily = PoppinsFamily,
                        fontSize   = 13.sp,
                        color      = TextSecondary,
                    )
                }
            }
        } else {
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
