package com.indonesiatravelog.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.indonesiatravelog.app.data.CuratedMediaCatalog
import com.indonesiatravelog.app.data.DateFormatUtils
import com.indonesiatravelog.app.data.DestinationDto
import com.indonesiatravelog.app.data.MonthlyTravelStatDto
import com.indonesiatravelog.app.data.ProfileDto
import com.indonesiatravelog.app.data.ProfileSummaryDto
import com.indonesiatravelog.app.data.ProvinceDto
import com.indonesiatravelog.app.data.PublicUserProfileBundle
import com.indonesiatravelog.app.data.TripTab
import com.indonesiatravelog.app.data.WishlistDto
import com.indonesiatravelog.app.ui.components.NetworkImage
import com.indonesiatravelog.app.ui.components.StarRatingBar
import com.indonesiatravelog.app.ui.components.TravelLineChart
import com.indonesiatravelog.app.ui.components.UserAvatar
import com.indonesiatravelog.app.ui.theme.HeartRed
import com.indonesiatravelog.app.ui.theme.TravelGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: ProfileDto?,
    summary: ProfileSummaryDto,
    chartYears: List<Int>,
    statsByYear: Map<Int, List<MonthlyTravelStatDto>>,
    wishlists: List<WishlistDto>,
    allProvinces: List<ProvinceDto>,
    allDestinations: List<DestinationDto>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onEditProfileClick: () -> Unit,
    onNavigateToActivityTab: (TripTab) -> Unit,
    onProvinceClick: (String) -> Unit,
    onDestinationClick: (String) -> Unit,
    onRemoveWishlistProvince: (String) -> Unit,
    onRemoveWishlistDestination: (String) -> Unit
) {
    var showAvatarPreview by remember { mutableStateOf(false) }
    var showWishlistSheet by remember { mutableStateOf(false) }

    val displayName = profile?.fullName?.takeIf { it.isNotBlank() } ?: "Traveler"
    val bgColor = MaterialTheme.colorScheme.background

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                ) {
                    NetworkImage(
                        url = CuratedMediaCatalog.sanitizeImageUrl(profile?.bannerUrl) ?: CuratedMediaCatalog.DEFAULT_BANNER_URL,
                        contentDescription = "Profile Banner",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(166.dp)
                    )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, bgColor.copy(alpha = 0.85f), bgColor)
                            )
                        )
                )

                IconButton(
                    onClick = onEditProfileClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit Profile",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .border(4.dp, bgColor, CircleShape)
                ) {
                    UserAvatar(
                        avatarUrl = profile?.avatarUrl,
                        fullName = displayName,
                        size = 104.dp,
                        onClick = { showAvatarPreview = true }
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!profile?.username.isNullOrBlank()) {
                    Text(
                        text = "@${profile?.username}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TravelGreen
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileMetricColumn(
                        value = summary.travelledCount.toString(),
                        label = "Travelled",
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onNavigateToActivityTab(TripTab.HISTORY) }
                            .padding(vertical = 6.dp)
                    )
                    VerticalDivider(
                        modifier = Modifier.height(34.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    ProfileMetricColumn(
                        value = summary.plannedCount.toString(),
                        label = "Planned",
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onNavigateToActivityTab(TripTab.ONGOING) }
                            .padding(vertical = 6.dp)
                    )
                    VerticalDivider(
                        modifier = Modifier.height(34.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    ProfileMetricColumn(
                        value = summary.wishlistCount.toString(),
                        label = "Wishlist",
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showWishlistSheet = true }
                            .padding(vertical = 6.dp)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Travels Statistics",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        items(chartYears) { year ->
            TravelLineChart(
                year = year,
                stats = statsByYear[year].orEmpty(),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }
        }
    }

    if (showAvatarPreview) {
        Dialog(onDismissRequest = { showAvatarPreview = false }) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    UserAvatar(
                        avatarUrl = profile?.avatarUrl,
                        fullName = displayName,
                        size = 210.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(displayName, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            showAvatarPreview = false
                            onEditProfileClick()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TravelGreen,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Change Photo / Edit Profile", fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(
                    onClick = { showAvatarPreview = false },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }
        }
    }

    if (showWishlistSheet) {
        val provinceById = remember(allProvinces) { allProvinces.associateBy { it.id } }
        val destinationById = remember(allDestinations) { allDestinations.associateBy { it.id } }
        ModalBottomSheet(
            onDismissRequest = { showWishlistSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text("Saved Wishlist", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                if (wishlists.isEmpty()) {
                    Text(
                        text = "Your wishlist is empty. Tap the heart icon on any province or destination!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(wishlists, key = { it.id }) { item ->
                            val prov = item.provinceId?.let { provinceById[it] }
                            val dest = item.destinationId?.let { destinationById[it] }
                            val title = dest?.name ?: prov?.name ?: "Saved Place"
                            val subtitle = if (dest != null) "Destination • ${dest.displayRegion()}" else "Province"
                            val imageUrl = when {
                                dest != null -> CuratedMediaCatalog.resolveDestinationThumbnail(dest)
                                prov != null -> CuratedMediaCatalog.resolveProvinceBanner(prov)
                                else -> CuratedMediaCatalog.DEFAULT_BANNER_URL
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        showWishlistSheet = false
                                        if (dest != null) onDestinationClick(dest.id)
                                        else if (prov != null) onProvinceClick(prov.id)
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NetworkImage(
                                    url = imageUrl,
                                    contentDescription = title,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium)
                                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(
                                    onClick = {
                                        if (dest != null) onRemoveWishlistDestination(dest.id)
                                        else if (prov != null) onRemoveWishlistProvince(prov.id)
                                    }
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Remove wishlist", tint = HeartRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetricColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileScreen(
    bundle: PublicUserProfileBundle?,
    chartYears: List<Int>,
    isLoading: Boolean,
    isRefreshing: Boolean,
    isOwnProfile: Boolean,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onDestinationClick: (String) -> Unit
) {
    var showAvatarPreview by remember { mutableStateOf(false) }
    val bgColor = MaterialTheme.colorScheme.background
    val profile = bundle?.profile
    val displayName = profile?.fullName?.takeIf { it.isNotBlank() } ?: "Traveler"

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isOwnProfile) "Your Profile" else displayName,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            }
        }
    ) { padding ->
        if (isLoading || bundle == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TravelGreen)
            }
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(216.dp)
                        ) {
                            NetworkImage(
                                url = CuratedMediaCatalog.sanitizeImageUrl(profile?.bannerUrl) ?: CuratedMediaCatalog.DEFAULT_BANNER_URL,
                                contentDescription = "Profile Banner",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(166.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(166.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, bgColor.copy(alpha = 0.85f), bgColor)
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .border(4.dp, bgColor, CircleShape)
                            ) {
                                UserAvatar(
                                    avatarUrl = profile?.avatarUrl,
                                    fullName = displayName,
                                    size = 104.dp,
                                    onClick = { showAvatarPreview = true }
                                )
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (!profile?.username.isNullOrBlank()) {
                                Text(
                                    text = "@${profile?.username}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TravelGreen
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(TravelGreen.copy(alpha = 0.14f))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${bundle.reviews.size.coerceAtLeast(profile?.reviewsCount ?: 0)} Reviews",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TravelGreen
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProfileMetricColumn(
                                    value = bundle.summary.travelledCount.toString(),
                                    label = "Travelled",
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(
                                    modifier = Modifier.height(34.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                )
                                ProfileMetricColumn(
                                    value = bundle.summary.plannedCount.toString(),
                                    label = "Planned",
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(
                                    modifier = Modifier.height(34.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                )
                                ProfileMetricColumn(
                                    value = bundle.summary.wishlistCount.toString(),
                                    label = "Wishlist",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (bundle.statsByYear.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(22.dp))
                            Text(
                                text = "Travels Statistics",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }

                        items(chartYears.filter { bundle.statsByYear.containsKey(it) }) { year ->
                            TravelLineChart(
                                year = year,
                                stats = bundle.statsByYear[year].orEmpty(),
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(22.dp))
                        Text(
                            text = "Reviews (${bundle.reviews.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }

                    if (bundle.reviews.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "$displayName hasn't posted any destination reviews yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(bundle.reviews, key = { it.id }) { review ->
                            val dest = review.destinations
                            val destName = dest?.name ?: "Destination"
                            val thumb = dest?.let { CuratedMediaCatalog.resolveDestinationThumbnail(it) }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onDestinationClick(review.destinationId) }
                                    .padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NetworkImage(
                                        url = thumb,
                                        contentDescription = destName,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = destName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = dest?.displayRegion() ?: "Indonesia",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TravelGreen
                                        )
                                    }
                                    Text(
                                        text = DateFormatUtils.formatRelativeDays(review.createdAt),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                StarRatingBar(rating = review.rating, starSize = 16.dp)
                                if (!review.comment.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = review.comment,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAvatarPreview) {
        Dialog(onDismissRequest = { showAvatarPreview = false }) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    UserAvatar(
                        avatarUrl = profile?.avatarUrl,
                        fullName = displayName,
                        size = 210.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(displayName, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(
                    onClick = { showAvatarPreview = false },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }
        }
    }
}
