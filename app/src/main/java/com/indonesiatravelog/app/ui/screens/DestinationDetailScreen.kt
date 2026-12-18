package com.indonesiatravelog.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.indonesiatravelog.app.data.DateFormatUtils
import com.indonesiatravelog.app.data.DestinationDetailBundle
import com.indonesiatravelog.app.data.DestinationDto
import com.indonesiatravelog.app.data.ReviewDto
import com.indonesiatravelog.app.ui.components.NetworkImage
import com.indonesiatravelog.app.ui.components.StarRatingBar
import com.indonesiatravelog.app.ui.components.UserAvatar
import com.indonesiatravelog.app.ui.theme.HeartRed
import com.indonesiatravelog.app.ui.theme.StarYellow
import com.indonesiatravelog.app.ui.theme.TravelGreen
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationDetailScreen(
    bundle: DestinationDetailBundle?,
    isWishlisted: Boolean,
    preferredCurrency: String,
    isLoading: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onToggleWishlist: (String) -> Unit,
    onCreateReviewClick: (String) -> Unit,
    onReviewerClick: (String) -> Unit,
    onToggleReviewLike: (String) -> Unit,
    onBookTrip: (DestinationDto, LocalDate?, Int, String?) -> Unit
) {
    val context = LocalContext.current
    var previewPhotoUrl by remember { mutableStateOf<String?>(null) }
    var previewGalleryIndex by remember { mutableStateOf<Int?>(null) }
    var showBookingSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = bundle?.destination?.name ?: "Destination",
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
                    actions = {
                        if (bundle != null) {
                            IconButton(onClick = { onToggleWishlist(bundle.destination.id) }) {
                                Icon(
                                    imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Wishlist",
                                    tint = if (isWishlisted) HeartRed else MaterialTheme.colorScheme.onBackground
                                )
                            }
                            IconButton(
                                onClick = {
                                    val dest = bundle.destination
                                    val mapsUri = dest.googleMapsUrl?.takeIf { it.isNotBlank() }
                                        ?: "https://maps.google.com/?q=${Uri.encode(dest.name)}"
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsUri)))
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = "Open in Google Maps",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            }
        },
        bottomBar = {
            if (bundle != null) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 6.dp
                ) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        Button(
                            onClick = { showBookingSheet = true },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TravelGreen,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                                .height(48.dp)
                        ) {
                            Text("TRAVEL NOW", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                    }
                }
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
            val dest = bundle.destination
            val galleryTrios = bundle.collageImages.chunked(3)

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            galleryTrios.forEachIndexed { trioIdx, trio ->
                                val baseIndex = trioIdx * 3
                                val slot1 = trio.getOrNull(0)?.imageUrl
                                val slot2 = trio.getOrNull(1)?.imageUrl
                                val slot3 = trio.getOrNull(2)?.imageUrl

                                item(key = "trio-$trioIdx") {
                                    Row(
                                        modifier = Modifier
                                            .width(332.dp)
                                            .height(216.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            NetworkImage(
                                                url = slot1,
                                                contentDescription = "${dest.name} photo ${baseIndex + 1}",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { previewGalleryIndex = baseIndex }
                                            )
                                            NetworkImage(
                                                url = slot2,
                                                contentDescription = "${dest.name} photo ${baseIndex + 2}",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable {
                                                        previewGalleryIndex = (baseIndex + 1).coerceAtMost(bundle.collageImages.lastIndex)
                                                    }
                                            )
                                        }
                                        NetworkImage(
                                            url = slot3,
                                            contentDescription = "${dest.name} photo ${baseIndex + 3}",
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    previewGalleryIndex = (baseIndex + 2).coerceAtMost(bundle.collageImages.lastIndex)
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dest.displayRegion(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TravelGreen
                                )
                                if (!dest.cityOrRegency.isNullOrBlank()) {
                                    Text(
                                        text = dest.cityOrRegency,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${String.format("%.1f", dest.ratingAvg)} (${dest.reviewsCount})",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(TravelGreen.copy(alpha = 0.16f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = DateFormatUtils.formatPrice(dest.basePriceUsd, preferredCurrency),
                                        color = TravelGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = dest.description?.takeIf { it.isNotBlank() }
                                ?: "Explore ${dest.name} in ${dest.displayRegion()}, one of Indonesia's must-visit destinations.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = "Review",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onCreateReviewClick(dest.id) }
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                            ) {
                                Text(
                                    text = "Create a Review",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = TextDecoration.Underline
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (bundle.reviews.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "No reviews yet. Tap \"Create a Review\" to share the first review!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(bundle.reviews, key = { it.id }) { review ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                ReviewCard(
                                    review = review,
                                    isLiked = bundle.likedReviewIds.contains(review.id),
                                    onReviewerClick = onReviewerClick,
                                    onToggleLike = { onToggleReviewLike(review.id) },
                                    onPhotoClick = { previewPhotoUrl = it }
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }

    if (previewGalleryIndex != null && bundle != null && bundle.collageImages.isNotEmpty()) {
        val galleryPagerState = rememberPagerState(
            initialPage = previewGalleryIndex!!.coerceIn(0, bundle.collageImages.lastIndex),
            pageCount = { bundle.collageImages.size }
        )
        Dialog(onDismissRequest = { previewGalleryIndex = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                HorizontalPager(state = galleryPagerState) { pageIdx ->
                    NetworkImage(
                        url = bundle.collageImages[pageIdx].imageUrl,
                        contentDescription = "Photo ${pageIdx + 1}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${galleryPagerState.currentPage + 1} / ${bundle.collageImages.size}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(
                    onClick = { previewGalleryIndex = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }

    if (previewPhotoUrl != null) {
        Dialog(onDismissRequest = { previewPhotoUrl = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                NetworkImage(
                    url = previewPhotoUrl,
                    contentDescription = "Photo preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                )
                IconButton(
                    onClick = { previewPhotoUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }

    if (showBookingSheet && bundle != null) {
        BookTripBottomSheet(
            destination = bundle.destination,
            preferredCurrency = preferredCurrency,
            onDismiss = { showBookingSheet = false },
            onConfirm = { scheduledDate, guests, notes ->
                showBookingSheet = false
                onBookTrip(bundle.destination, scheduledDate, guests, notes)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewCard(
    review: ReviewDto,
    isLiked: Boolean,
    onReviewerClick: (String) -> Unit,
    onToggleLike: () -> Unit,
    onPhotoClick: (String) -> Unit
) {
    val authorName = review.profiles?.fullName ?: "Traveler"
    val totalReviews = review.profiles?.reviewsCount ?: 1
    val targetUserId = review.profiles?.id?.takeIf { it.isNotBlank() } ?: review.userId

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = targetUserId.isNotBlank()) { onReviewerClick(targetUserId) }
                .padding(vertical = 4.dp)
        ) {
            UserAvatar(
                avatarUrl = review.profiles?.avatarUrl,
                fullName = authorName,
                size = 40.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = authorName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$totalReviews Reviews",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "View profile",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StarRatingBar(rating = review.rating, starSize = 17.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = DateFormatUtils.formatRelativeDays(review.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (review.highlights.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                review.highlights.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(TravelGreen.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = tag, fontSize = 11.sp, color = TravelGreen, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        if (!review.comment.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (review.reviewPhotos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(review.reviewPhotos, key = { it.id }) { photo ->
                    NetworkImage(
                        url = photo.imageUrl,
                        contentDescription = "Review photo",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onPhotoClick(photo.imageUrl) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { onToggleLike() }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Supporting like",
                tint = if (isLiked) HeartRed else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (review.likesCount > 0) {
                    "Give a supporting like! (${review.likesCount})"
                } else {
                    "Give a supporting like!"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (isLiked) HeartRed else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookTripBottomSheet(
    destination: DestinationDto,
    preferredCurrency: String,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate?, Int, String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isScheduledMode by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(LocalDate.now().plusDays(7)) }
    var showDatePicker by remember { mutableStateOf(false) }
    var guests by remember { mutableIntStateOf(1) }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Book Trip to ${destination.name}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = !isScheduledMode,
                    onClick = { isScheduledMode = false },
                    label = { Text("Go Now (Ongoing)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TravelGreen,
                        selectedLabelColor = Color.Black
                    )
                )
                FilterChip(
                    selected = isScheduledMode,
                    onClick = { isScheduledMode = true },
                    label = { Text("Schedule Later") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TravelGreen,
                        selectedLabelColor = Color.Black
                    )
                )
            }

            if (isScheduledMode) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { showDatePicker = true }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = TravelGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Departure Date: ${DateFormatUtils.formatFigmaDate(selectedDate.toString())}")
                    }
                    Text("Pick", color = TravelGreen, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Travelers", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (guests > 1) guests-- }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                    }
                    Text(
                        text = guests.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    IconButton(onClick = { if (guests < 20) guests++ }) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("Pick-up request, preferences...") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            val totalPrice = destination.basePriceUsd * guests
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Estimated Total", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = DateFormatUtils.formatPrice(totalPrice, preferredCurrency),
                    style = MaterialTheme.typography.titleLarge,
                    color = TravelGreen
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    onConfirm(
                        if (isScheduledMode) selectedDate else null,
                        guests,
                        notes.takeIf { it.isNotBlank() }
                    )
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TravelGreen,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("CONFIRM BOOKING", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) { Text("OK", color = TravelGreen) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
