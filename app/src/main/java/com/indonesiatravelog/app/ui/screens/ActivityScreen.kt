package com.indonesiatravelog.app.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import com.indonesiatravelog.app.data.CuratedMediaCatalog
import com.indonesiatravelog.app.data.DateFormatUtils
import com.indonesiatravelog.app.data.TripDto
import com.indonesiatravelog.app.data.TripStatusHelper
import com.indonesiatravelog.app.data.TripTab
import com.indonesiatravelog.app.ui.components.NetworkImage
import com.indonesiatravelog.app.ui.theme.HeartRed
import com.indonesiatravelog.app.ui.theme.TravelGreen
import com.indonesiatravelog.app.ui.theme.WarningAmber
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    trips: List<TripDto>,
    selectedTab: TripTab,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onSelectTab: (TripTab) -> Unit,
    onExploreClick: () -> Unit,
    onDestinationClick: (String) -> Unit,
    onAdvanceTripStatus: (TripDto) -> Unit,
    onRescheduleTrip: (String, LocalDate) -> Unit,
    onCancelTrip: (String) -> Unit,
    onRepeatTrip: (String) -> Unit
) {
    var inspectingTrip by remember { mutableStateOf<TripDto?>(null) }
    var scheduleActionTrip by remember { mutableStateOf<TripDto?>(null) }
    var reschedulingTrip by remember { mutableStateOf<TripDto?>(null) }

    val pagerState = rememberPagerState(
        initialPage = selectedTab.ordinal,
        pageCount = { TripTab.entries.size }
    )

    LaunchedEffect(selectedTab) {
        val targetIdx = selectedTab.ordinal
        if (pagerState.targetPage != targetIdx) {
            val hops = abs(targetIdx - pagerState.currentPage).coerceAtLeast(1)
            pagerState.animateScrollToPage(
                page = targetIdx,
                animationSpec = tween(durationMillis = if (hops > 1) 420 else 280)
            )
        }
    }

    val tabWidth = 98.dp
    val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }
    val rawOffset = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 2f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                TripTab.entries.forEach { tab ->
                    val isSelected = pagerState.targetPage == tab.ordinal
                    Box(
                        modifier = Modifier
                            .width(tabWidth)
                            .clickable {
                                if (tab != selectedTab) {
                                    onSelectTab(tab)
                                }
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .offset { IntOffset((tabWidthPx * rawOffset).roundToInt(), 0) }
                    .width(tabWidth)
                    .height(2.5.dp)
                    .background(TravelGreen)
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val tab = TripTab.entries[page]
            val pageTrips = remember(trips, tab) {
                trips.filter { TripStatusHelper.tabForStatus(it.status) == tab }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                if (pageTrips.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = null,
                                tint = TravelGreen,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No ${tab.label.lowercase()} trips yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Pick a destination and tap TRAVEL NOW to plan your adventure.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onExploreClick,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TravelGreen,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text("Explore Destinations", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(pageTrips, key = { it.id }) { trip ->
                            ActivityTripCard(
                                trip = trip,
                                tab = tab,
                                onCardClick = { onDestinationClick(trip.destinationId) },
                                onActionClick = {
                                    when (tab) {
                                        TripTab.ONGOING -> inspectingTrip = trip
                                        TripTab.SCHEDULED -> scheduleActionTrip = trip
                                        TripTab.HISTORY -> onRepeatTrip(trip.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (inspectingTrip != null) {
        val trip = inspectingTrip!!
        val nextStatus = TripStatusHelper.nextOngoingStatus(trip.status)
        val destName = trip.destinations?.name ?: "Destination"
        AlertDialog(
            onDismissRequest = { inspectingTrip = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(destName, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Booked: ${DateFormatUtils.formatFigmaDate(trip.bookedDate)}")
                    Text("Travelers: ${trip.guestsCount}")
                    Text("Total: ${DateFormatUtils.formatPrice(trip.totalPrice, trip.currency)}")
                    Text(
                        text = "Current Stage: ${TripStatusHelper.statusLabel(trip.status)}",
                        color = TravelGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!trip.notes.isNullOrBlank()) {
                        Text("Notes: ${trip.notes}")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            inspectingTrip = null
                            onDestinationClick(trip.destinationId)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Destination Page")
                    }
                    TextButton(
                        onClick = {
                            inspectingTrip = null
                            onCancelTrip(trip.id)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel Trip", color = HeartRed)
                    }
                }
            },
            confirmButton = {
                if (nextStatus != null) {
                    Button(
                        onClick = {
                            inspectingTrip = null
                            onAdvanceTripStatus(trip)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TravelGreen,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Next: ${TripStatusHelper.statusLabel(nextStatus)}", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectingTrip = null }) { Text("Close") }
            }
        )
    }

    if (scheduleActionTrip != null) {
        val trip = scheduleActionTrip!!
        val destName = trip.destinations?.name ?: "Destination"
        AlertDialog(
            onDismissRequest = { scheduleActionTrip = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Scheduled: $destName", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Departure: ${DateFormatUtils.formatFigmaDate(trip.scheduledDate)}")
                    Text("Total: ${DateFormatUtils.formatPrice(trip.totalPrice, trip.currency)}")
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            scheduleActionTrip = null
                            reschedulingTrip = trip
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TravelGreen,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Change Departure Date", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            scheduleActionTrip = null
                            onAdvanceTripStatus(trip)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start Trip Now (Move to Ongoing)")
                    }
                    TextButton(
                        onClick = {
                            scheduleActionTrip = null
                            onCancelTrip(trip.id)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel Scheduled Trip", color = HeartRed)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { scheduleActionTrip = null }) { Text("Close") }
            }
        )
    }

    if (reschedulingTrip != null) {
        val trip = reschedulingTrip!!
        val initialDate = runCatching { LocalDate.parse(trip.scheduledDate) }
            .getOrElse { LocalDate.now().plusDays(7) }
        val initialMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { reschedulingTrip = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            onRescheduleTrip(trip.id, picked)
                        }
                        reschedulingTrip = null
                    }
                ) {
                    Text("Save Date", color = TravelGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { reschedulingTrip = null }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun ActivityTripCard(
    trip: TripDto,
    tab: TripTab,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val dest = trip.destinations
    val title = dest?.name ?: "Destination"
    val region = dest?.displayRegion() ?: "Indonesia"
    val thumb = dest?.let { CuratedMediaCatalog.resolveDestinationThumbnail(it) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onCardClick() }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateFormatUtils.formatFigmaDate(trip.bookedDate),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = DateFormatUtils.formatPrice(trip.totalPrice, trip.currency),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            NetworkImage(
                url = thumb,
                contentDescription = title,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = region,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val (icon, tint, label) = when (tab) {
                            TripTab.ONGOING -> {
                                val ic = when (trip.status) {
                                    "waiting_for_payment" -> Icons.Filled.Payments
                                    "processing" -> Icons.Filled.Sync
                                    "preparing" -> Icons.Filled.Schedule
                                    "on_the_way" -> Icons.Filled.Flight
                                    else -> Icons.Filled.Apartment
                                }
                                val c = if (trip.status == "waiting_for_payment") WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                Triple(ic, c, TripStatusHelper.statusLabel(trip.status))
                            }
                            TripTab.SCHEDULED -> Triple(
                                Icons.Filled.CalendarMonth,
                                MaterialTheme.colorScheme.onSurfaceVariant,
                                DateFormatUtils.formatFigmaDate(trip.scheduledDate)
                            )
                            TripTab.HISTORY -> Triple(
                                Icons.Filled.CheckCircle,
                                TravelGreen,
                                if (trip.status == "cancelled") "Cancelled" else DateFormatUtils.formatFigmaDate(trip.completedDate ?: trip.bookedDate)
                            )
                        }
                        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = tint,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TravelGreen,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.height(32.dp)
                    ) {
                        val btnLabel = when (tab) {
                            TripTab.ONGOING -> "View"
                            TripTab.SCHEDULED -> "Change"
                            TripTab.HISTORY -> "Repeat"
                        }
                        Text(text = btnLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
