package com.example.resq.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Signpost
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.model.NavItem
import com.example.resq.ui.theme.NavActiveRed
import com.example.resq.ui.theme.NavInactiveDark
import com.example.resq.ui.theme.PoppinsFamily

val AdminNavItems = listOf(
    NavItem("home",    "Home",    Icons.Outlined.Home),
    NavItem("guide",   "Guide",   Icons.Outlined.Signpost),
    NavItem("users",   "Users",   Icons.Outlined.Groups),
    NavItem("report",  "Report",  Icons.Outlined.Assignment),
    NavItem("profile", "Profile", Icons.Outlined.AccountCircle),
)

/**
 * 5-tab flat rounded-top Bottom Navigation Bar for the Admin Dashboard.
 */
@Composable
fun AdminBottomNavBar(
    selectedRoute  : String           = "home",
    items          : List<NavItem>    = AdminNavItems,
    onItemSelected : (String) -> Unit = {},
    modifier       : Modifier         = Modifier,
) {
    Surface(
        modifier        = modifier.fillMaxWidth(),
        shape           = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color           = Color.White,
        shadowElevation = 12.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val isSelected = item.route == selectedRoute
                val tint = if (isSelected) NavActiveRed else NavInactiveDark

                Column(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onItemSelected(item.route) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector        = item.icon,
                        contentDescription = item.label,
                        tint               = tint,
                        modifier           = Modifier.size(24.dp),
                    )
                    Text(
                        text       = item.label,
                        fontFamily = PoppinsFamily,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize   = 11.sp,
                        color      = tint,
                    )
                }
            }
        }
    }
}
