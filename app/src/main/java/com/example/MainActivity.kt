package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.text.TextStyle
import com.example.data.EditingRequest
import com.example.data.UserProfile
import com.example.ui.theme.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.viewmodel.HRViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HRDashboardScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRDashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: HRViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Database states
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val editingRequests by viewModel.editingRequests.collectAsStateWithLifecycle()

    // Interactive States
    val liveLocation by viewModel.liveLocation.collectAsStateWithLifecycle()
    val isLocationSharing by viewModel.isLocationSharingActive.collectAsStateWithLifecycle()
    val paymentAmount by viewModel.paymentAmount.collectAsStateWithLifecycle()
    val paymentPurpose by viewModel.paymentPurpose.collectAsStateWithLifecycle()

    // Expanded dialog selectors
    var activeSectionDetails by remember { mutableStateOf<Int?>(null) }
    var isEditingFormOpen by remember { mutableStateOf(false) }
    var isProfileEditorOpen by remember { mutableStateOf(false) }
    var isAdminBackendOpen by remember { mutableStateOf(false) }
    var isSectionThreeExpanded by remember { mutableStateOf(true) }
    var isSectionFourExpanded by remember { mutableStateOf(true) }
    var isSectionFiveExpanded by remember { mutableStateOf(true) }

    // Listen to ViewModel live status notifications
    LaunchedEffect(Unit) {
        viewModel.statusMessage.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    // Main scrollable landscape layout with modern Slate background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // APP BAR HEADER
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 2.dp,
                shadowElevation = 4.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // THE BRAND APP LOGO: "Types HR in Logo with Navy Blue branding color"
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NavyPrimary)
                                .border(1.5.dp, SkyBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "HR",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.testTag("app_logo_text")
                            )
                        }

                        Column {
                            Text(
                                text = "HR Information",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavyPrimary,
                                modifier = Modifier.testTag("app_title")
                            )
                            Text(
                                text = "Video Editing & Social Hub",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Gray,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }

                    // Admin backend switch button representation
                    IconButton(
                        onClick = { isAdminBackendOpen = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NavyPrimary.copy(alpha = 0.08f))
                            .testTag("admin_backend_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Admin Backend Console",
                            tint = NavyPrimary
                        )
                    }
                }
            }

            // MAIN INTERACTIVE HUB (5 Sections Dynamic Grid/Scroll Layout)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Section 1: Hero Banner explaining User Profile/Registration & Telegram Connection
                item {
                    HeroProfileBanner(
                        userProfile = userProfile,
                        onEditProfile = { isProfileEditorOpen = true },
                        onRequestEditing = { isEditingFormOpen = true }
                    )
                }

                item {
                    Text(
                        text = "EXPLORE HR SERVICES",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp),
                        letterSpacing = 1.sp
                    )
                }

                // THE FIVE MAIN SECTIONS INTRODUCED GRACEFULLY IN GRID FORM
                // Section 1: Editing Service request
                item {
                    ServiceCard(
                        sectionNumber = "01",
                        title = "Professional Video Editing",
                        subtitle = "Click to order services, register requirement details, or connect directly on Telegram.",
                        bannerTag = "ONLINE",
                        tagColor = SkyBlue,
                        icon = Icons.Default.PlayArrow,
                        accentColor = TelegramBlue,
                        onClick = { activeSectionDetails = 1 }
                    )
                }

                // Section 2: Live Location Tracker
                item {
                    ServiceCard(
                        sectionNumber = "02",
                        title = "Live Location Sharing",
                        subtitle = "Share GPS details with app owner of HR Information (harshit choudhary -hr) instantly.",
                        bannerTag = if (isLocationSharing) "ACTIVE" else "OFFLINE",
                        tagColor = if (isLocationSharing) Color.Green else Color.Red,
                        icon = Icons.Default.Place,
                        accentColor = Color.Red,
                        onClick = { activeSectionDetails = 2 }
                    )
                }

                // Section 3: PhonePe QR Payment Setup
                item {
                    ServiceCard(
                        sectionNumber = "03",
                        title = "PhonePe Payments Center",
                        subtitle = "Verify invoice rates and scan harshit choudhary -hr's official PhonePe QR code.",
                        bannerTag = "PAY SECURE",
                        tagColor = PurplePay,
                        icon = Icons.Default.Done,
                        accentColor = PurplePay,
                        onClick = { activeSectionDetails = 3 }
                    )
                }

                // Section 4: YouTube Guides & Channels
                item {
                    ServiceCard(
                        sectionNumber = "04",
                        title = "YouTube Video Guides",
                        subtitle = "Watch editing tutorials, color grading walkthroughs, and find shared video links.",
                        bannerTag = "TUTORIALS",
                        tagColor = YouTubeRed,
                        icon = Icons.Default.Share,
                        accentColor = YouTubeRed,
                        onClick = { activeSectionDetails = 4 }
                    )
                }

                // Section 5: Instagram ID & Direct Support
                item {
                    ServiceCard(
                        sectionNumber = "05",
                        title = "Instagram ID & Support",
                        subtitle = "Contact @HARSHIT_CHOUDHARY__0011, check customer support details, Snapchat, & Email.",
                        bannerTag = "24/7 SETUP",
                        tagColor = InstagramPink,
                        icon = Icons.Default.Info,
                        accentColor = InstagramPink,
                        onClick = { activeSectionDetails = 5 }
                    )
                }

                // Interactive request counts ticker
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NavyPrimary.copy(alpha = 0.05f))
                            .border(1.dp, NavyPrimary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "My Service Requests: ${editingRequests.filter { it.status == "Pending" || it.status == "In Progress" }.size} Active",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = NavyPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Join over 1,200+ creators getting work customized by HR editors.",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // APP BAR FOOTER
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Owner: harshit choudhary -hr",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    )
                    Text(
                        text = "v1.1 Stable",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            }
        }

        // DYNAMIC SHEET/DIALOG DETAILS FOR SECTIONS
        when (activeSectionDetails) {
            1 -> SectionOneDialog(
                userProfile = userProfile,
                onDismiss = { activeSectionDetails = null },
                onOrderTelegram = { launchUrl(context, "https://t.me/HarshitChoudhary0011") },
                onLaunchRequestForm = {
                    isEditingFormOpen = true
                    activeSectionDetails = null
                }
            )
            2 -> SectionTwoDialog(
                isActive = isLocationSharing,
                liveLocation = liveLocation,
                onToggleSharing = { contextEnabled -> viewModel.toggleLocationSharing(context, contextEnabled) },
                onDismiss = { activeSectionDetails = null }
            )
            3 -> SectionThreeDialog(
                selectedAmount = paymentAmount,
                selectedPurpose = paymentPurpose,
                onAmountChanged = { amount, purpose -> viewModel.setPayment(amount, purpose) },
                onDismiss = { activeSectionDetails = null },
                onNotifyTelegram = {
                    val text = "Hello harshit choudhary -hr, I've seen the PhonePe QR for ₹$paymentAmount regarding '$paymentPurpose' editing project."
                    launchUrl(context, "https://t.me/HarshitChoudhary0011?text=${Uri.encode(text)}")
                }
            )
            4 -> SectionFourDialog(
                onDismiss = { activeSectionDetails = null },
                onOpenChannelMain = { launchUrl(context, "https://www.youtube.com/@harshitchoudhary0011") },
                onOpenChannelHr = { launchUrl(context, "https://www.youtube.com/@harshitchoudhary0011-hr") }
            )
            5 -> SectionFiveDialog(
                onDismiss = { activeSectionDetails = null },
                onOpenInstagram = { launchUrl(context, "https://instagram.com/harshit_choudhary__0011") },
                onOpenSnapchat = { launchUrl(context, "https://snapchat.com/add/hrk_0011") },
                onOpenFacebook = { launchUrl(context, "https://facebook.com/ChoHkvlogs") },
                onSendEmail = {
                    try {
                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:hrcho0011@gmail.com")
                            putExtra(Intent.EXTRA_SUBJECT, "HR Edit Service Inquiry")
                        }
                        context.startActivity(emailIntent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Email client not found. Write to hrcho0011@gmail.com", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }

        // SECTION 1 DETAILS: REQUEST FORM FOR NEW EDIT
        if (isEditingFormOpen) {
            EditRequestFormDialog(
                existingProfile = userProfile,
                onDismiss = { isEditingFormOpen = false },
                onSubmit = { title, desc, type, req ->
                    viewModel.submitEditingRequest(title, desc, type, req)
                    isEditingFormOpen = false
                },
                onRegisterRequired = {
                    isProfileEditorOpen = true
                    isEditingFormOpen = false
                }
            )
        }

        // PROFILE REGISTRATION / EDIT DIALOG
        if (isProfileEditorOpen) {
            ProfileWizardDialog(
                currentProfile = userProfile,
                onDismiss = { isProfileEditorOpen = false },
                onSave = { name, email, telegram, instagram, phone ->
                    viewModel.saveProfile(name, email, telegram, instagram, phone)
                    isProfileEditorOpen = false
                }
            )
        }

        // BACKEND CONTROL CONSOLE (Simulated client-side admin portal to view and process editing requests)
        if (isAdminBackendOpen) {
            AdminBackendConsoleDialog(
                requests = editingRequests,
                onDismiss = { isAdminBackendOpen = false },
                onUpdateStatus = { id, status -> viewModel.updateRequestStatus(id, status) },
                onDelete = { id -> viewModel.deleteRequest(id) }
            )
        }
    }
}

// SHARED COMPONENT: SERVICE INTERACTIVE GRID CARD
@Composable
fun ServiceCard(
    sectionNumber: String,
    title: String,
    subtitle: String,
    bannerTag: String,
    tagColor: Color,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_card_$sectionNumber")
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Section Index Icon Circle
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SECTION $sectionNumber",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                }

                // Status Banner
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tagColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = bannerTag,
                        color = tagColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = NavyDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Configure Features",
                    fontSize = 11.sp,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ExpandableServiceCard(
    sectionNumber: String,
    title: String,
    subtitle: String,
    bannerTag: String,
    tagColor: Color,
    icon: ImageVector,
    accentColor: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    expandedContent: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_card_$sectionNumber")
            .clickable { onToggle() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = if (isExpanded) BorderStroke(1.5.dp, accentColor.copy(alpha = 0.5f)) else null
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Section Index Icon Circle
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SECTION $sectionNumber",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                }

                // Status Banner
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tagColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = bannerTag,
                        color = tagColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = NavyDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray,
                lineHeight = 16.sp,
                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isExpanded) "Tap to hide details" else "Tap to showcase details",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Normal
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isExpanded) "Collapse" else "Showcase",
                        fontSize = 11.sp,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(14.dp))
                    expandedContent()
                }
            }
        }
    }
}

// REGISTER/PROFILE HERO BANNER
@Composable
fun HeroProfileBanner(
    userProfile: UserProfile?,
    onEditProfile: () -> Unit,
    onRequestEditing: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_banner"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = NavyDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(NavyDark, NavyPrimary)
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WELCOME BACK,",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkyBlue,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = userProfile?.name ?: "Guest Editor",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onEditProfile,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.15f),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Profile", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Secure local registration & fast payment processing integration for video/photo editing commissions.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onRequestEditing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("request_editing_cta_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = NavyDark
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = null,
                    tint = NavyDark
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Submit Editing Request (पहला सेक्शन)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ==========================================
// SECTIONS INTERACTIVE CONFIG DIALOG LAYOUTS
// ==========================================

// SECTION 1: Telegram Order info
@Composable
fun SectionOneDialog(
    userProfile: UserProfile?,
    onDismiss: () -> Unit,
    onOrderTelegram: () -> Unit,
    onLaunchRequestForm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Circular Avatar Telegram representatiom
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(TelegramBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Telegram Avatar",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "First Section: Editing Order",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = NavyPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Telegram Chat & Internal Database Builder",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "अगर किसी को एडिटिंग करवानी है तो इस सेक्शन से आसानी से अपनी डिटेल्स फीड कर सकता है या डायरेक्ट टेलीग्राम पर सन्देश भेजकर आर्डर प्लेस कर सकता है।",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Current Database User: ${userProfile?.name ?: "Guest"}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onLaunchRequestForm,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("Fill Service Request Form", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onOrderTelegram,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TelegramBlue),
                    border = BorderStroke(1.dp, TelegramBlue)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Order via Telegram Chat", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Go Back", color = Color.Gray)
                }
            }
        }
    }
}

// SECTION 2: Location sharing
@Composable
fun SectionTwoDialog(
    isActive: Boolean,
    liveLocation: com.example.viewmodel.LiveLocationData?,
    onToggleSharing: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pulse Animation Indicator on Map/Target Icon
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 0.8f,
                    targetValue = 1.3f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse"
                )

                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .drawWithContent {
                                    drawCircle(
                                        color = Color.Red.copy(alpha = 0.15f),
                                        radius = size.minDimension / 2 * pulseScale
                                    )
                                }
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (isActive) Color.Red else Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "GPS Tracker",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Second Section: Live Location",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = NavyPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Interactive GPS Transmitter",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Allows app downloaders to stream live GPS coordinates with harshit choudhary -hr (the owner of HR Information).",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Gray.copy(alpha = 0.08f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transmit Coords to Admin",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyDark
                    )
                    Switch(
                        checked = isActive,
                        onCheckedChange = { onToggleSharing(it) },
                        modifier = Modifier.testTag("location_switch")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isActive && liveLocation != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.04f))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "STATUS: ${liveLocation.status}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color.Red
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Latitude:  ${String.format("%.6f", liveLocation.latitude)}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Longitude: ${String.format("%.6f", liveLocation.longitude)}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Accuracy:  ${String.format("%.1fm", liveLocation.accuracy)}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                } else {
                    Text(
                        text = "GPS sharing is currently suspended. Turn switch on to show your live location to harshit choudhary -hr.",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("OK, Close")
                }
            }
        }
    }
}

// SECTION 3: PhonePe Payment Center + custom QR drawing
@Composable
fun SectionThreeDialog(
    selectedAmount: Int,
    selectedPurpose: String,
    onAmountChanged: (Int, String) -> Unit,
    onDismiss: () -> Unit,
    onNotifyTelegram: () -> Unit
) {
    var customAmount by remember { mutableStateOf("") }
    var purposeText by remember { mutableStateOf(selectedPurpose) }
    var isVerifiedPaid by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // PHONEPE TOP BAR DESIGN
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PurplePay)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Pay symbol drawing
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("पे", color = PurplePay, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PhonePe Secure UPI pay",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "harshit choudhary -hr is accepting payments via QR below.",
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(12.dp))

                // HIGH FIDELITY PhonePe QR Code CARD Drawing in Canvas
                Card(
                    modifier = Modifier
                        .width(260.dp)
                        .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Brand Info
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(PurplePay),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("पे", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PhonePe", fontWeight = FontWeight.Black, color = PurplePay, fontSize = 15.sp)
                        }

                        Text(
                            text = "ACCEPTED HERE",
                            color = PurplePay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // QR CODE CUSTOM CANVAS DRAWING
                        Canvas(
                            modifier = Modifier
                                .size(160.dp)
                                .background(Color.White)
                                .padding(8.dp)
                                .testTag("phonepe_qr_canvas")
                        ) {
                            val w = size.width
                            val h = size.height

                            // Draw outermost QR boundaries
                            drawRoundRect(
                                color = Color.Black,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Square),
                                size = size,
                                cornerRadius = CornerRadius(4.dp.toPx())
                            )

                            // Quick mock of top-left square anchor
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(10f, 10f),
                                size = Size(35f, 35f)
                            )
                            drawRect(
                                color = Color.White,
                                topLeft = Offset(17f, 17f),
                                size = Size(21f, 21f)
                            )
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(22f, 22f),
                                size = Size(11f, 11f)
                            )

                            // Top-right anchor
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(w - 45f, 10f),
                                size = Size(35f, 35f)
                            )
                            drawRect(
                                color = Color.White,
                                topLeft = Offset(w - 38f, 17f),
                                size = Size(21f, 21f)
                            )
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(w - 33f, 22f),
                                size = Size(11f, 11f)
                            )

                            // Bottom-left anchor
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(10f, h - 45f),
                                size = Size(35f, 35f)
                            )
                            drawRect(
                                color = Color.White,
                                topLeft = Offset(17f, h - 38f),
                                size = Size(21f, 21f)
                            )
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(22f, h - 33f),
                                size = Size(11f, 11f)
                            )

                            // Draw central PhonePe symbol (पे) circle anchor
                            drawCircle(
                                color = PurplePay,
                                radius = 22f,
                                center = Offset(w / 2f, h / 2f)
                            )

                            // Simulated random QR pixels lines
                            val spacing = 12f
                            for (x in 2..11) {
                                for (y in 2..11) {
                                    if ((x + y) % 3 == 0 || (x * y) % 5 == 1 && (x > 4 || y > 4)) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(x * spacing + 12f, y * spacing + 12f),
                                            size = Size(8f, 8f)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "HARSHIT CHOUDHARY -HR",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                        Text(
                            text = "Scan & Pay Using any UPI/PhonePe App",
                            fontSize = 8.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive rate simulator
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Gray.copy(alpha = 0.05f))
                        .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Interactive Price Estimator",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = PurplePay
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Edit Project Title/Purpose:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = purposeText,
                        onValueChange = { purposeText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        textStyle = TextStyle(fontSize = 13.sp),
                        placeholder = { Text("E.g. Shorts Editing package") }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Selected Price: ₹$selectedAmount",
                        fontWeight = FontWeight.Bold,
                        color = NavyDark,
                        fontSize = 13.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(199, 499, 999, 2499).forEach { price ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selectedAmount == price) PurplePay else Color.White)
                                    .border(
                                        1.dp,
                                        if (selectedAmount == price) PurplePay else Color.LightGray,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onAmountChanged(price, purposeText) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "₹$price",
                                    color = if (selectedAmount == price) Color.White else Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tip: Choose corresponding budget package rate and scan QR to process transaction successfully.",
                        fontSize = 9.sp,
                        color = Color.Gray,
                        lineHeight = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onNotifyTelegram,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePay)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Notify harshit choudhary -hr on Telegram", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Go Back", color = Color.Gray)
                }
            }
        }
    }
}

// SECTION 4: YouTube Guides & Channel
@Composable
fun SectionFourDialog(
    onDismiss: () -> Unit,
    onOpenChannelMain: () -> Unit,
    onOpenChannelHr: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(YouTubeRed.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "YouTube logo",
                        tint = YouTubeRed,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Fourth Section: YouTube Setup",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = NavyPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "@harshitchoudhary0011 & @harshitchoudhary0011-hr",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "इस सेक्शन में हर्षित के यूट्यूब चैनल्स के लिंक्स दिए गए हैं। आप इन पर जाकर उनके लेटेस्ट वीडियो एडिटिंग ट्यूटोरियल, वीलॉग और सिनेमाटिक टेकनीक देख सकते हैं।",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // YouTube tutorial playlist mock
                Text(
                    text = "AVAILABLE CHANNELS & TUTORIALS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Link 1
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChannelMain },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = YouTubeRed)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Main Channel: @harshitchoudhary0011", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Latest Vlogs & Creative tutorials", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Link 2
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChannelHr },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = YouTubeRed)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("HR Special channel: @harshitchoudhary0011-hr", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Advanced Editing guides / Client requests", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onOpenChannelMain,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YouTubeRed)
                ) {
                    Text("Launch YouTube Channel Primary", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onOpenChannelHr,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = YouTubeRed),
                    border = BorderStroke(1.dp, YouTubeRed)
                ) {
                    Text("Launch YouTube Channel HR Special", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Go Back", color = Color.Gray)
                }
            }
        }
    }
}

// SECTION 5: Instagram support portal + ID QR Code representation
@Composable
fun SectionFiveDialog(
    onDismiss: () -> Unit,
    onOpenInstagram: () -> Unit,
    onOpenSnapchat: () -> Unit,
    onOpenFacebook: () -> Unit,
    onSendEmail: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // INSTAGRAM QR CODE CARD BEAUTIFULLY RENDERED
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF833AB4), // Purple
                                    Color(0xFFF77737), // Orange
                                    Color(0xFFE1306C)  // Pink
                                )
                            )
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF833AB4), Color(0xFFE1306C))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Instagram Connection", fontWeight = FontWeight.Bold, color = Color.DarkGray, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Vector representation of Instagram QR Code
                        Canvas(modifier = Modifier.size(110.dp)) {
                            val w = size.width
                            val h = size.height

                            // Draw rounded instagram camera center
                            drawRoundRect(
                                color = InstagramPink,
                                style = Stroke(width = 4.dp.toPx()),
                                topLeft = Offset(15f, 15f),
                                size = Size(w - 30f, h - 30f),
                                cornerRadius = CornerRadius(24f)
                            )
                            drawCircle(
                                color = InstagramPink,
                                radius = 22f,
                                center = Offset(w / 2f, h / 2f),
                                style = Stroke(width = 3.dp.toPx())
                            )
                            drawCircle(
                                color = InstagramPink,
                                radius = 5f,
                                center = Offset(w - 35f, 35f)
                            )

                            // Anchor points
                            for (dotX in listOf(15f, w - 15f)) {
                                for (dotY in listOf(15f, h - 15f)) {
                                    drawCircle(color = InstagramPink.copy(alpha = 0.5f), radius = 6f, center = Offset(dotX, dotY))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "@HARSHIT_CHOUDHARY__0011",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = InstagramPink,
                            letterSpacing = 0.2.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Fifth Section: Support & Channels",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = NavyPrimary
                )
                Text(
                    text = "Contact Desk: instead of customer care, directly contact the creator via social handles or secure business email.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // DIRECT CHAT LINKS LIST
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Instagram
                    ActionContactItem(
                        icon = Icons.Default.MailOutline,
                        title = "Message Instagram ID",
                        description = "@HARSHIT_CHOUDHARY__0011",
                        tint = InstagramPink,
                        onClick = onOpenInstagram
                    )

                    // Email Support
                    ActionContactItem(
                        icon = Icons.Default.Email,
                        title = "🛑 CONTACT EMAIL 🛑",
                        description = "hrcho0011@gmail.com",
                        tint = Color.DarkGray,
                        onClick = onSendEmail
                    )

                    // Snapchat
                    ActionContactItem(
                        icon = Icons.Default.Face,
                        title = "Add on Snapchat",
                        description = "hrk_0011",
                        tint = Color(0xFFFFFC00),
                        onClick = onOpenSnapchat
                    )

                    // Facebook
                    ActionContactItem(
                        icon = Icons.Default.Person,
                        title = "Connect on Facebook",
                        description = "ChoHkvlogs (Harshit)",
                        tint = Color(0xFF1877F2),
                        onClick = onOpenFacebook
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("OK, Close")
                }
            }
        }
    }
}

@Composable
fun ActionContactItem(
    icon: ImageVector,
    title: String,
    description: String,
    tint: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Gray.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = if (tint == Color(0xFFFFFC00)) Color.Black else tint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Text(text = description, fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}

// PROFILE CREATOR DIAG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileWizardDialog(
    currentProfile: com.example.data.UserProfile?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile?.name ?: "") }
    var email by remember { mutableStateOf(currentProfile?.email ?: "") }
    var telegram by remember { mutableStateOf(currentProfile?.telegramHandle ?: "") }
    var instagram by remember { mutableStateOf(currentProfile?.instagramHandle ?: "") }
    var phone by remember { mutableStateOf(currentProfile?.phone ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Profile Registry",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NavyPrimary
                )
                Text(
                    text = "Configure your profile details to register requests.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Contact Email Address") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = telegram,
                    onValueChange = { telegram = it },
                    label = { Text("Telegram handle (e.g. @username)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = instagram,
                    onValueChange = { instagram = it },
                    label = { Text("Instagram handle (e.g. @username)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile/PhonePe Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || email.isBlank()) {
                            // Quick local check
                        } else {
                            onSave(name, email, telegram, instagram, phone)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("Save & Synchronize", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        }
    }
}

// EDIT SERVICE REQUEST INPUT DIALOG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRequestFormDialog(
    existingProfile: com.example.data.UserProfile?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit,
    onRegisterRequired: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var customRequirements by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf("Video Editing") }

    val categories = listOf("Video Editing", "Photo Editing", "Cinematic Vlog", "Color Grading", "Graphic Banner")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Submit Editing Request",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = NavyPrimary
                )
                Text(
                    text = "Please formulate editing objectives, visual goals, or sound requirements.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (existingProfile == null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.05f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Profile Not Synchronized", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 12.sp)
                            Text("Please configure a core profile first so harshit choudhary -hr knows who is submitting.", fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(onClick = onRegisterRequired, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                                Text("Register Profile Now", fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text("Service Type Category:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))

                // Selectable column for service categories
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.forEach { category ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (serviceType == category) NavyPrimary.copy(alpha = 0.08f) else Color.Transparent)
                                .clickable { serviceType = category }
                                .padding(8.dp)
                        ) {
                            RadioButton(
                                selected = (serviceType == category),
                                onClick = { serviceType = category }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(category, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Editing Project Title") },
                    placeholder = { Text("Cinematic short for Instagram...") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Service Requirements / Goals") },
                    placeholder = { Text("I want 3 transitions, color grade like Matrix style...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = customRequirements,
                    onValueChange = { customRequirements = it },
                    label = { Text("Deliverables Format/Aspect Ratio") },
                    placeholder = { Text("16:9 vertical 1080p, deliver in 3 days") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (title.isNotBlank() && description.isNotBlank()) {
                            onSubmit(title, description, serviceType, customRequirements)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("Submit Commission Request", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel", color = Color.Gray, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// CLIENT-SIDE ADMIN BACKEND CONSOLE
@Composable
fun AdminBackendConsoleDialog(
    requests: List<EditingRequest>,
    onDismiss: () -> Unit,
    onUpdateStatus: (Int, String) -> Unit,
    onDelete: (Int) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Admin Backend Console",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Simulating admin backend database controls",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Dashboard")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavyPrimary.copy(alpha = 0.05f))
                ) {
                    Text(
                        text = "Total Active Client Orders in DB: ${requests.size}",
                        modifier = Modifier.padding(12.dp),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = NavyDark
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (requests.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No Service Requests Submitted to Local SQLite DB.", color = Color.Gray, fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(requests) { req ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = req.serviceType,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = NavyPrimary
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    when (req.status) {
                                                        "Completed" -> Color.Green.copy(alpha = 0.2f)
                                                        "In Progress" -> SkyBlue.copy(alpha = 0.2f)
                                                        else -> Color.Gray.copy(alpha = 0.2f)
                                                    }
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = req.status,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when (req.status) {
                                                    "Completed" -> Color(0xFF2E7D32)
                                                    "In Progress" -> NavyPrimary
                                                    else -> Color.DarkGray
                                                }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = req.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = req.description, fontSize = 12.sp, color = Color.DarkGray)
                                    if (req.requirements.isNotBlank()) {
                                        Text(
                                            text = "Specs: ${req.requirements}",
                                            fontSize = 10.sp,
                                            color = Color.Gray,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Action triggers to change status simulated
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Set Status:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        listOf("Pending", "In Progress", "Completed").forEach { statusLabel ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (req.status == statusLabel) NavyPrimary else Color.Gray.copy(alpha = 0.1f))
                                                    .clickable { onUpdateStatus(req.id, statusLabel) }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = statusLabel,
                                                    color = if (req.status == statusLabel) Color.White else Color.Black,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.weight(1f))

                                        IconButton(
                                            onClick = { onDelete(req.id) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color.Red,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("Close Panel")
                }
            }
        }
    }
}

// Global Intent Action Helper
fun launchUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open link. Install corresponding application.", Toast.LENGTH_SHORT).show()
    }
}
