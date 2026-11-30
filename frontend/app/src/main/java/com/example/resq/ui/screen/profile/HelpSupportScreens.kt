package com.example.resq.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.theme.BackgroundLight
import com.example.resq.ui.theme.PoppinsFamily
import com.example.resq.ui.theme.ResQRed
import com.example.resq.ui.theme.TextPrimary
import com.example.resq.ui.theme.TextSecondary

private data class SupportArticle(
    val title: String,
    val body : String,
)

private val popularArticles = listOf(
    SupportArticle(
        title = "How does RESQ work?",
        body  = "RESQ connects you with nearby emergency responders (hospital, police, ambulance, fire department) and your saved emergency contacts. When you trigger SOS, your live location and alert are sent immediately.",
    ),
    SupportArticle(
        title = "What happens after I press HELP?",
        body  = "Holding the HELP button for 3 seconds activates SOS mode. Your current address and emergency alert are prepared for your emergency contacts and emergency dialer (112).",
    ),
    SupportArticle(
        title = "How to create a report",
        body  = "Open the Report tab from the bottom navigation bar, tap 'Report Hazard / Incident', optionally attach a photo, fill in the description and category, then press 'Send Report to Public'.",
    ),
    SupportArticle(
        title = "How to trigger an SOS",
        body  = "On the Home screen, press and hold the red HELP button for 3 full seconds until the countdown ring completes and SOS ON becomes active.",
    ),
    SupportArticle(
        title = "How to cancel an SOS sent by mistake",
        body  = "While SOS is active, swipe the 'Slide to cancel' bar from left to right to immediately deactivate the SOS alert.",
    ),
)

private val operationalGuides = listOf(
    SupportArticle(
        title = "How Instant Help works",
        body  = "1. Open the Home screen.\n2. Under 'Instant Responders', choose Firefighter, Ambulance, Police, or Family.\n3. Or open the Map tab and tap a responder category chip to scan nearby units and navigate directly.",
    ),
    SupportArticle(
        title = "How to add contact",
        body  = "1. Open the Profile tab.\n2. In the 'Emergency Contact (SOS)' card, tap '+ Tambah'.\n3. Fill in the contact's name, relationship, and phone number, then save. You can also manage contacts inside Companion.",
    ),
)

/**
 * 1. Guides Screen — matches mockup "Guides" (SOS Operational Guide).
 */
@Composable
fun GuidesScreen(
    onBack: () -> Unit,
) {
    var selectedArticle by remember { mutableStateOf<SupportArticle?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
    ) {
        SupportTopBar(title = "Guides", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            operationalGuides.forEach { guide ->
                ArticleRowCard(
                    title = guide.title,
                    onClick = { selectedArticle = guide },
                )
            }
        }
    }

    selectedArticle?.let { article ->
        ArticleDetailDialog(article = article, onDismiss = { selectedArticle = null })
    }
}

/**
 * 2. Help & Support Center — matches mockup "Help Center".
 */
@Composable
fun HelpCenterScreen(
    onBack: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedArticle by remember { mutableStateOf<SupportArticle?>(null) }

    val filteredArticles = remember(searchQuery) {
        if (searchQuery.isBlank()) popularArticles
        else popularArticles.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.body.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
    ) {
        SupportTopBar(title = "Help & Support Center", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = "How Can We Help You?",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = TextPrimary,
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search",
                        fontFamily = PoppinsFamily,
                        fontSize = 13.sp,
                        color = TextSecondary.copy(alpha = 0.6f),
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TextSecondary,
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(50.dp)),
                shape = RoundedCornerShape(50.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFE5E7EB),
                    unfocusedBorderColor = Color(0xFFE5E7EB),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = ResQRed,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = PoppinsFamily,
                    fontSize = 13.sp,
                ),
            )

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = Color(0xFFE5E7EB))
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Popular Articles",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = TextPrimary,
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredArticles.isEmpty()) {
                Text(
                    text = "Tidak ada artikel yang cocok dengan \"$searchQuery\".",
                    fontFamily = PoppinsFamily,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredArticles.forEach { article ->
                        ArticleRowCard(
                            title = article.title,
                            onClick = { selectedArticle = article },
                        )
                    }
                }
            }
        }
    }

    selectedArticle?.let { article ->
        ArticleDetailDialog(article = article, onDismiss = { selectedArticle = null })
    }
}

/**
 * 3. Privacy Policy & Terms of Service — matches mockup "Privacy Policy & Terms of Service".
 */
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
    ) {
        SupportTopBar(title = "Privacy Policy & Terms of Service", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Privacy Policy",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary,
                    )

                    PolicySubSection(
                        heading = "What we collect",
                        bullets = listOf(
                            "Account: name, email, phone number.",
                            "Your location when you use SOS or post a report.",
                            "Medical info and emergency contacts, only if you add them.",
                            "Photos and text you post in Community Reports.",
                        ),
                    )

                    PolicySubSection(
                        heading = "How we use it",
                        bullets = listOf(
                            "To send your SOS and location to emergency services and your emergency contacts.",
                            "To show reports near you.",
                            "To keep the app secure and prevent misuse.",
                        ),
                    )

                    PolicySubSection(
                        heading = "Who can see it",
                        bullets = listOf(
                            "Responders and emergency contacts see your location and medical info only while your SOS is active.",
                            "Other users see only the reports you post, or anonymously if you choose.",
                        ),
                    )

                    PolicySubSection(
                        heading = "Your control",
                        bullets = listOf(
                            "We do not sell your data.",
                            "You can edit your data or delete your account anytime in Settings.",
                            "Live SOS location is deleted 7 days after the SOS ends.",
                            "Questions: privacy@resq.id",
                        ),
                    )

                    HorizontalDivider(color = Color(0xFFF0F0F0))

                    Text(
                        text = "Terms of Service",
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary,
                    )

                    PolicySubSection(
                        heading = null,
                        bullets = listOf(
                            "RESQ helps you ask for help, but it does not replace calling 112. We cannot guarantee a response.",
                            "Do not send false SOS alerts or post false, harmful or private content.",
                            "Blur faces and license plates in photos of accidents.",
                            "Only add emergency contacts who agree to be notified.",
                            "We may remove content or suspend accounts that break these rules.",
                            "You must be 18 or older. These Terms follow Indonesian law.",
                        ),
                    )

                    Text(
                        text = "By creating an account, you agree to these Terms and our Privacy Policy. Questions: support@resq.id",
                        fontFamily = PoppinsFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportTopBar(
    title : String,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Back",
                tint = TextPrimary,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = TextPrimary,
        )
    }
}

@Composable
private fun ArticleRowCard(
    title  : String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun PolicySubSection(
    heading: String?,
    bullets: List<String>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (heading != null) {
            Text(
                text = heading,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = TextPrimary,
            )
        }
        bullets.forEach { bullet ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "•",
                    fontFamily = PoppinsFamily,
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
                Text(
                    text = bullet,
                    fontFamily = PoppinsFamily,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ArticleDetailDialog(
    article  : SupportArticle,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = article.title,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary,
            )
        },
        text = {
            Text(
                text = article.body,
                fontFamily = PoppinsFamily,
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 20.sp,
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Tutup",
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = ResQRed,
                )
            }
        },
    )
}
