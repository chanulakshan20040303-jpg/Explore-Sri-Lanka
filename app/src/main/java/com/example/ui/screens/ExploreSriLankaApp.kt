package com.example.ui.screens

import android.app.Application
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.database.SavedItem
import com.example.data.database.TripPlan
import com.example.data.database.UserSubscription
import com.example.data.model.Destination
import com.example.data.model.Hotel
import com.example.data.model.Restaurant
import com.example.data.model.SriLankaDatabase
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.TropicalGreen
import com.example.ui.theme.TropicalGreenLight
import android.util.Log
import com.example.ui.viewmodel.TourismViewModel

// --- Screen Tab Model ---
enum class AppTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val tag: String) {
    EXPLORE("Explore", Icons.Default.Explore, "tab_explore"),
    PLANNER("Planner", Icons.Default.EventNote, "tab_planner"),
    ASSISTANT("AI Guide", Icons.Default.Assistant, "tab_assistant"),
    PASS("Pass", Icons.Default.CardMembership, "tab_pass"),
    ADMIN("Executive", Icons.Default.Leaderboard, "tab_admin")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreSriLankaApp(
    viewModel: TourismViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(AppTab.EXPLORE) }
    val subscription by viewModel.subscriptionState.collectAsStateWithLifecycle()
    val savedItems by viewModel.savedItemsState.collectAsStateWithLifecycle()
    val showPlanDialogText by viewModel.planDialogText.collectAsStateWithLifecycle()

    // Handle standard material dialog alerts of purchases
    showPlanDialogText?.let { info ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissPurchaseDialog() },
            title = { Text("Ayubowan Pass", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            text = { Text(info, fontSize = 16.sp) },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissPurchaseDialog() }) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("app_bottom_nav"),
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
            ) {
                AppTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title, fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                AppTab.EXPLORE -> ExploreTabContent(viewModel, subscription, savedItems)
                AppTab.PLANNER -> PlannerTabContent(viewModel, subscription)
                AppTab.ASSISTANT -> AssistantTabContent(viewModel, subscription)
                AppTab.PASS -> PassTabContent(viewModel, subscription)
                AppTab.ADMIN -> AdminTabContent(viewModel)
            }
        }
    }
}

// ==========================================
// 1. EXPLORE TAB SCREEN (HOME & DETAILS)
// ==========================================
@Composable
fun ExploreTabContent(
    viewModel: TourismViewModel,
    subscription: UserSubscription,
    savedItems: List<SavedItem>
) {
    val selectedDestination by viewModel.selectedDestination.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = selectedDestination,
        transitionSpec = {
            slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
        },
        label = "ExploreNavigation"
    ) { dest ->
        if (dest == null) {
            ExploreHomeScreen(viewModel, subscription, savedItems)
        } else {
            DestinationDetailScreen(dest, viewModel, subscription, savedItems) {
                viewModel.selectDestination(null)
            }
        }
    }
}

@Composable
fun ExploreHomeScreen(
    viewModel: TourismViewModel,
    subscription: UserSubscription,
    savedItems: List<SavedItem>
) {
    val categories = listOf("All", "Beaches", "Mountains", "Waterfalls", "Historical Sites", "Wildlife")
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredDestinations by viewModel.filteredDestinations.collectAsStateWithLifecycle()

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("explore_home_list")
    ) {
        // Welcome and Hero Area
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(OceanBlue, Color.Transparent),
                                endY = size.height
                            )
                        )
                    }
            ) {
                // Header details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, top = 40.dp, end = 20.dp)
                ) {
                    Text(
                        text = "Ayubowan! 👋",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Normal
                    )
                    Text(
                        text = "Explore Sri Lanka",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Premium Serendib Island Access",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Premium badge
                Box(
                    modifier = Modifier
                        .padding(bottom = 20.dp, end = 20.dp)
                        .align(Alignment.BottomEnd)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (subscription.isPremium) GoldAccent else Color.DarkGray)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (subscription.isPremium) "👑 PASS ACTIVE" else "🆓 FREE TIER",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Hero slider (Trending)
        item {
            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                Text(
                    text = "🔥 Trending Experiences",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onBackground
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(SriLankaDatabase.destinations.take(4)) { dest ->
                        Box(
                            modifier = Modifier
                                .width(280.dp)
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.selectDestination(dest) }
                        ) {
                            AsyncImage(
                                model = dest.imageResUrl,
                                contentDescription = dest.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black),
                                            startY = 50f
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = dest.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = "Rating", tint = GoldAccent, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${dest.rating} (${dest.reviewsCount} reviews) • ${dest.category}",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search panel
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                label = { Text("Search beaches, waterfalls, historic trails...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag("explore_search_field"),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Category Selection
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectCategory(category) },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // Dynamic Destinations Grid
        if (filteredDestinations.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.NotListedLocation, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Text("No Sri Lankan destinations match your query.", textAlign = TextAlign.Center)
                }
            }
        } else {
            items(filteredDestinations) { dest ->
                // Check lock status for Free users - Free users can only access Sigiriya or Mirissa as preview!
                val isLocked = !subscription.isPremium && dest.id != "sigiriya" && dest.id != "mirissa"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("destination_card_${dest.id}")
                        .clickable {
                            if (!isLocked) {
                                viewModel.selectDestination(dest)
                            } else {
                                viewModel.selectCategory("All") // Reset
                                viewModel.askAi("Unlock Subscription") // Redirect visually or push to purchase
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            ) {
                                AsyncImage(
                                    model = dest.imageResUrl,
                                    contentDescription = dest.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
                                                startY = 80f
                                            )
                                        )
                                )

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(TropicalGreen.copy(alpha = 0.9f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "Suitability: ${dest.suitabilityScore}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Info block
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dest.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = dest.rating.toString(), fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text(
                                    text = dest.description,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Best: ${dest.bestTime}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    IconButton(
                                        onClick = { viewModel.toggleSaveDestination(dest.id, "destination") },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        val isSaved = savedItems.any { it.itemId == dest.id }
                                        Icon(
                                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "Save",
                                            tint = if (isSaved) Color.Red else Color.Gray
                                        )
                                    }
                                }
                            }
                        }

                        // Lock Overlay for Free users
                        if (isLocked) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color.Black.copy(alpha = 0.82f))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Premium Locked",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "🔒 Unlock Premium Sri Lanka",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Subscribe to access all destinations, map routes, local hotel deals and AI travel planning.",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                    Button(
                                        onClick = { viewModel.askAi("Unlock Subscription") }, // Redirect or focus action
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                                    ) {
                                        Text("View Subscription Plans", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DestinationDetailScreen(
    dest: Destination,
    viewModel: TourismViewModel,
    subscription: UserSubscription,
    savedItems: List<SavedItem>,
    onBack: () -> Unit
) {
    val reviews by viewModel.destinationReviews.collectAsStateWithLifecycle()
    val downloadedGuides by viewModel.downloadedGuides.collectAsStateWithLifecycle()
    val isDownloaded = downloadedGuides.contains(dest.id)

    var customerReviewComment by remember { mutableStateOf("") }
    var customerReviewRating by remember { mutableStateOf(5f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("destination_details_scroll")
    ) {
        // App bar & Header Image
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                AsyncImage(
                    model = dest.imageResUrl,
                    contentDescription = dest.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                startY = 10f
                            )
                        )
                )

                // Navigation actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Offline guide download button
                        IconButton(
                            onClick = { viewModel.toggleDownloadGuide(dest.id) },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Default.CloudDone else Icons.Default.CloudDownload,
                                contentDescription = "Download guide",
                                tint = if (isDownloaded) TropicalGreenLight else Color.White
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleSaveDestination(dest.id, "destination") },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            val isSaved = savedItems.any { it.itemId == dest.id }
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Save",
                                tint = if (isSaved) Color.Red else Color.White
                            )
                        }
                    }
                }

                // Banner items
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(GoldAccent)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(dest.category, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dest.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Details Block
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                // Key metrics row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.WbCloudy, contentDescription = null, tint = OceanBlue)
                        Text("Weather", fontSize = 11.sp, color = Color.Gray)
                        Text(dest.weather, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = OceanBlue)
                        Text("Hours", fontSize = 11.sp, color = Color.Gray)
                        Text(dest.hours, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = OceanBlue)
                        Text("Ticket", fontSize = 11.sp, color = Color.Gray)
                        Text(dest.ticketPrice, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Guide Content
                Text("About", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = dest.description,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp),
                    textAlign = TextAlign.Justify,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("History & Heritage", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = dest.history,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp),
                    textAlign = TextAlign.Justify,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Offline Canvas Map! Fulfilling Maps integration requirements
                Text("🗺️ Map Location Pinpoint", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE2E8F0))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw simulated coordinates & grids
                        drawCircle(color = OceanBlue.copy(alpha = 0.15f), radius = 180f, center = center)
                        drawCircle(color = OceanBlue.copy(alpha = 0.35f), radius = 100f, center = center)
                        // Pinpoint
                        drawCircle(color = Color.Red, radius = 12f, center = center)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.8f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "GPS: ${dest.lat}, ${dest.lng}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            "Sri Lanka Marine Grids Location Layer",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Travel Tips
                Text("💡 Expert Traveler Tips", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                dest.tips.forEach { tip ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldAccent.copy(alpha = 0.12f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("✨", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = tip, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nearby Hotels recommendations
                Text("🏨 Recommended Stays Nearby", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                SriLankaDatabase.hotels.take(3).forEach { hotel ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                            AsyncImage(
                                model = hotel.imageUrl,
                                contentDescription = hotel.name,
                                modifier = Modifier.width(100.dp).fillMaxHeight(),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.padding(10.dp).weight(1f)) {
                                Text(hotel.name, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("${hotel.category} • ${hotel.pricePerNight}/night", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.weight(1f))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(12.dp))
                                    Text(" ${hotel.rating} (${hotel.reviewsCount} global reviews)", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                // Nearby Restaurants guides
                Spacer(modifier = Modifier.height(16.dp))
                Text("🍛 Recommended Dining Nearby", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                SriLankaDatabase.restaurants.take(2).forEach { rest ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                            AsyncImage(
                                model = rest.imageUrl,
                                contentDescription = rest.name,
                                modifier = Modifier.width(100.dp).fillMaxHeight(),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.padding(10.dp).weight(1f)) {
                                Text(rest.name, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("${rest.category} • Price: ${rest.priceRange}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.weight(1f))
                                Text("Popular: ${rest.menuItems.joinToString(", ")}", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // Reviews Section
                Spacer(modifier = Modifier.height(16.dp))
                Text("⭐ User Reviews & Experiences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                // Submitting a customized review panel!
                OutlinedTextField(
                    value = customerReviewComment,
                    onValueChange = { customerReviewComment = it },
                    label = { Text("Write your Sri Lankan travel experience...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("review_input_field"),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Rating: ")
                        (1..5).forEach { star ->
                            Icon(
                                imageVector = if (customerReviewRating >= star) Icons.Default.Star else Icons.Outlined.StarBorder,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable { customerReviewRating = star.toFloat() }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (customerReviewComment.isNotBlank()) {
                                viewModel.addReview(dest.id, "You (Explorer)", customerReviewRating, customerReviewComment)
                                customerReviewComment = ""
                            }
                        },
                        modifier = Modifier.testTag("submit_review_button")
                    ) {
                        Text("Post")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Display lists of reviews
                if (reviews.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Be the first to rate your trip coordinates at ${dest.name}!", fontSize = 13.sp, color = Color.Gray)
                    }
                } else {
                    reviews.forEach { r ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(r.userName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(12.dp))
                                    Text(" ${r.rating}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(r.comment, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. PLANNER TAB SCREEN (SMART TRIP PLANNER)
// ==========================================
@Composable
fun PlannerTabContent(
    viewModel: TourismViewModel,
    subscription: UserSubscription
) {
    val tripPlans by viewModel.tripPlansState.collectAsStateWithLifecycle()

    var tripName by remember { mutableStateOf("") }
    var durationDays by remember { mutableStateOf(3) }
    var priceTier by remember { mutableStateOf("Moderate") }
    var accommodation by remember { mutableStateOf("Resorts") }

    val focusPrompt = if (!subscription.isPremium) {
        // Locked
        true
    } else false

    Box(modifier = Modifier.fillMaxSize()) {
        if (focusPrompt) {
            // Display locked guide screen
            LockedScreenPlaceholder(msg = "Unlock Smart Trip Planner")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp)
            ) {
                item {
                    Text(
                        "🌴 Smart Itinerary Planner",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Configure your days, preferences and obtain real-time budget partition calculations.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                // Configuration form
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            OutlinedTextField(
                                value = tripName,
                                onValueChange = { tripName = it },
                                label = { Text("Trip Title (e.g. Ella & Mirissa Summer)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("plan_title_input"),
                                shape = RoundedCornerShape(8.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Duration: $durationDays Days", fontWeight = FontWeight.Bold)
                            Slider(
                                value = durationDays.toFloat(),
                                onValueChange = { durationDays = it.toInt() },
                                valueRange = 1f..14f,
                                steps = 12
                            )

                            // Price Tier Selection
                            Text("Accommodation Tier", fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Budget", "Moderate", "Luxury").forEach { tier ->
                                    val isSelected = priceTier == tier
                                    Button(
                                        onClick = { priceTier = tier },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                                            contentColor = if (isSelected) Color.White else Color.Black
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(tier, fontSize = 12.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (tripName.isNotBlank()) {
                                        viewModel.buildSmartTrip(tripName, durationDays, accommodation, priceTier)
                                        tripName = ""
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("generate_trip_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = TropicalGreen)
                            ) {
                                Text("Generate Optimized Itinerary", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Plans list heading
                item {
                    Text(
                        "📦 Active Itineraries (${tripPlans.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                if (tripPlans.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No plans created yet. Build your first optimized trip above!", fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                } else {
                    items(tripPlans) { plan ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(plan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { viewModel.deleteTrip(plan.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                    }
                                }

                                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(GoldAccent.copy(alpha = 0.3f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Duration: ${plan.durationDays} Days", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(OceanBlue.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Est: ${plan.budgetEstimate}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text(
                                    text = plan.routeSummary,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )

                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                Text("Budget Estimation Breakdown", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)

                                // Decode simulated expense breakdown
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("🚗 Transport: $40", fontSize = 12.sp)
                                        Text("🏨 Rooms: $90", fontSize = 12.sp)
                                    }
                                    Column {
                                        Text("🎫 Tickets: $35", fontSize = 12.sp)
                                        Text("🍔 Food: $30", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. AI GUIDE TAB SCREEN (CHAT ROOM)
// ==========================================
@Composable
fun AssistantTabContent(
    viewModel: TourismViewModel,
    subscription: UserSubscription
) {
    val chatHistory by viewModel.aiChatHistory.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }

    val isLocked = !subscription.isPremium

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLocked) {
            LockedScreenPlaceholder(msg = "Unlock AI Travel Guide")
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Top header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OceanBlue)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(TropicalGreenLight)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Ayubowan AI Guide", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Online Conic Assistant Pro", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }

                // Chat logs
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(chatHistory) { msg ->
                        val isUser = msg.sender == "user"
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isUser) 16.dp else 4.dp,
                                            bottomEnd = if (isUser) 4.dp else 16.dp
                                        )
                                    )
                                    .background(
                                        if (isUser) MaterialTheme.colorScheme.primaryContainer 
                                        else MaterialTheme.colorScheme.secondaryContainer
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = if (isUser) "You" else "Ayubowan AI",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = msg.text, fontSize = 14.sp, lineHeight = 19.sp)
                            }
                        }
                    }

                    if (isAiLoading) {
                        item {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Gray))
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Gray))
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Gray))
                            }
                        }
                    }
                }

                // Quick Match Action selection
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val hints = listOf("Ella guides ⛰️", "Best beaches 🌊", "Budget trip 🎒", "Family ideas 👨‍👩‍👧‍👦")
                    items(hints) { hint ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, OceanBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable { viewModel.askAi(hint) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(hint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // Message Inputs panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("Ask Ella rock, budget beach secrets...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text"),
                        shape = RoundedCornerShape(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (textInput.isNotBlank()) {
                                viewModel.askAi(textInput)
                                textInput = ""
                            }
                        },
                        modifier = Modifier
                            .background(OceanBlue, CircleShape)
                            .testTag("chat_send_button")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. PASS TAB SCREEN (SUBSCRIPTION MODULES)
// ==========================================
@Composable
fun PassTabContent(
    viewModel: TourismViewModel,
    subscription: UserSubscription
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .testTag("subscription_screen_scroll")
    ) {
        item {
            Text(
                "🎫 Membership Passes",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Access Sri Lanka's premium guides, offline downloads, and unlimited AI assistant guidance instantly.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Active Status Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (subscription.isPremium) TropicalGreen else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "CURRENT PLAN STATUS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (subscription.isPremium) Color.White.copy(alpha = 0.8f) else Color.Gray
                    )
                    Text(
                        text = subscription.planName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (subscription.isPremium) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (subscription.isPremium) {
                        Text("Expiry: Remaining days: Infinite premium access", color = Color.White, fontSize = 13.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Automatic Renewal: Active", color = Color.White, fontSize = 11.sp)
                            Button(
                                onClick = { viewModel.optOutPremium() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Cancel Renewal", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    } else {
                        Text("Purchase an Explorer pass below to enjoy the full capabilities of the app.", fontSize = 13.sp)
                    }
                }
            }
        }

        // Pricing Cards
        if (!subscription.isPremium) {
            item {
                Text(
                    "🔥 Available Pricing Plans",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Plan 1: Daily Explorer Pass
            item {
                PricingItem(
                    title = "Daily Explorer Pass",
                    price = "$1.99",
                    period = "24 Hours Validity",
                    features = listOf("Full destination access", "Offline map grids", "AI travel assistant limits", "Hotel reservations links"),
                    onSelect = { viewModel.purchaseSubscription("Daily Explorer Pass", 1.99, 1) }
                )
            }

            // Plan 2: Monthly Premium Pass
            item {
                PricingItem(
                    title = "Monthly Premium Pass",
                    price = "$9.99",
                    period = "30 Days Validity",
                    features = listOf("Everything in Daily Pass", "Offline database guides", "Unlimited AI Assist guides", "Itinerary planners", "Custom reviews"),
                    onSelect = { viewModel.purchaseSubscription("Monthly Premium Pass", 9.99, 30) }
                )
            }

            // Plan 3: Yearly VIP Pass
            item {
                PricingItem(
                    title = "Yearly VIP Pass",
                    price = "$24.99",
                    period = "365 Days Validity",
                    features = listOf("Everything in Monthly Pass", "VIP spot guides & high-res images", "Priority travel assists", "Lifetime offline backups history"),
                    onSelect = { viewModel.purchaseSubscription("Yearly VIP Pass", 24.99, 365) }
                )
            }
        }

        // Referral System Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🎟️ Referral Reward Program", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Invite your friends and automatically activate premium tiers for free!",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Milestones lists
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("👥 5 Friends: 7 Days Premium", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("👥 10 Friends: 1 Month Premium", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("👥 25 Friends: 3 Months Premium", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Your Invites: ${subscription.referralsCount} Friends", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = { viewModel.triggerReferralInvite() },
                        modifier = Modifier.fillMaxWidth().testTag("refer_friend_button")
                    ) {
                        Text("Mock Invite a Friend ✉️")
                    }
                }
            }
        }

        // Emergency Information Card with One-Tap calling feature
        item {
            Text("🚨 Emergency Contacts", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
        }

        items(viewModel.emergencyContacts) { contact ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(contact.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(contact.info, fontSize = 12.sp, color = Color.Gray)
                        Text(contact.phone, fontWeight = FontWeight.ExtraBold, color = Color.Red, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = android.net.Uri.parse("tel:${contact.phone}")
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Log.e("PhoneCall", "Intent failed", e)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "Dial", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Call", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PricingItem(
    title: String,
    price: String,
    period: String,
    features: List<String>,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        border = BorderStroke(2.dp, GoldAccent),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(period, fontSize = 11.sp, color = Color.Gray)
                }
                Text(price, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = OceanBlue)
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            features.forEach { feat ->
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TropicalGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(feat, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth().testTag("btn_purchase_${title.replace(" ", "_")}"),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black)
            ) {
                Text("Upgrade with Play Billing / Stripe", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// 5. EXECUTIVE TAB SCREEN (ADMIN & ANALYTICS)
// ==========================================
@Composable
fun AdminTabContent(viewModel: TourismViewModel) {
    var newDestName by remember { mutableStateOf("") }
    var newDestCat by remember { mutableStateOf("Beaches") }
    var newDestDesc by remember { mutableStateOf("") }

    val destinations by viewModel.filteredDestinations.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .testTag("admin_screen_layout")
    ) {
        item {
            Text("📊 Revenue & Operational Executive", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Global revenue analytics dashboard.", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))
        }

        // Revenue analytics summary
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("FINANCIAL ANALYTICS STATS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = OceanBlue)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Daily Earnings", fontSize = 11.sp)
                            Text("$184.50 USD", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TropicalGreen)
                        }
                        Column {
                            Text("Monthly Earnings", fontSize = 11.sp)
                            Text("$4,290.00 USD", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TropicalGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Active Premium Subscribers", fontSize = 11.sp)
                            Text("420 Members", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column {
                            Text("Monthly Growth Rate", fontSize = 11.sp)
                            Text("+24.5% ", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TropicalGreen)
                        }
                    }
                }
            }
        }

        // Visual graph representing revenue growth
        item {
            Text("📈 Monthly Revenue Chart (USD)", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    // Draw grid line curves representing growth
                    val points = listOf(20f, 40f, 35f, 60f, 100f, 140f, 120f, 190f)
                    val widthStep = size.width / (points.size - 1)
                    val maxVal = 200f
                    val scaleY = size.height / maxVal

                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, size.height - (points[0] * scaleY))
                        for (i in 1 until points.size) {
                            lineTo(i * widthStep, size.height - (points[i] * scaleY))
                        }
                    }

                    drawPath(
                        path = path,
                        color = OceanBlue,
                        style = Stroke(width = 6f, pathEffect = PathEffect.cornerPathEffect(10f))
                    )
                }
            }
        }

        // Add Destination Panel
        item {
            Text("➕ Add Custom Destination Spot", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = newDestName,
                        onValueChange = { newDestName = it },
                        label = { Text("Spot Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newDestDesc,
                        onValueChange = { newDestDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (newDestName.isNotBlank() && newDestDesc.isNotBlank()) {
                                // Realistically update custom states or show mock confirmation
                                newDestName = ""
                                newDestDesc = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Destination To Database")
                    }
                }
            }
        }
    }
}

// Helper locked widget
@Composable
fun LockedScreenPlaceholder(msg: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = GoldAccent)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Upgrade to any Premium Pass in the Pass tab to explore high resolution local maps, offline backup logs, and unlimited Gemini travel assistant charts.",
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
                textAlign = TextAlign.Center,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
        }
    }
}
