package com.indonesiatravelog.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable
data class ProfileDto(
    val id: String = "",
    val username: String? = null,
    @SerialName("full_name") val fullName: String = "Traveler",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("banner_url") val bannerUrl: String? = null,
    @SerialName("reviews_count") val reviewsCount: Int = 0,
    @SerialName("dark_mode") val darkMode: Boolean = true,
    @SerialName("preferred_language") val preferredLanguage: String = "en",
    @SerialName("preferred_currency") val preferredCurrency: String = "USD",
    @SerialName("notifications_enabled") val notificationsEnabled: Boolean = true,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class ProfileUpdateDto(
    val username: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("banner_url") val bannerUrl: String? = null,
    @SerialName("dark_mode") val darkMode: Boolean? = null,
    @SerialName("preferred_language") val preferredLanguage: String? = null,
    @SerialName("preferred_currency") val preferredCurrency: String? = null,
    @SerialName("notifications_enabled") val notificationsEnabled: Boolean? = null
)

@Serializable
data class IslandDto(
    val id: String = "",
    val slug: String = "",
    val name: String = "",
    @SerialName("country_subtitle") val countrySubtitle: String = "Indonesia",
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
    @SerialName("display_order") val displayOrder: Int = 0
)

@Serializable
data class ProvinceDto(
    val id: String = "",
    @SerialName("island_id") val islandId: String = "",
    val slug: String = "",
    val name: String = "",
    @SerialName("banner_image_url") val bannerImageUrl: String? = null,
    @SerialName("coat_of_arms_url") val coatOfArmsUrl: String? = null,
    val about: String? = null,
    @SerialName("display_order") val displayOrder: Int = 0
)

@Serializable
data class ProvinceFoodDto(
    val id: String = "",
    @SerialName("province_id") val provinceId: String = "",
    val name: String = "",
    val description: String? = null,
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("display_order") val displayOrder: Int = 0
)

@Serializable
data class NestedProvinceRef(
    val id: String = "",
    val name: String = "",
    val slug: String = ""
)

@Serializable
data class DestinationDto(
    val id: String = "",
    @SerialName("province_id") val provinceId: String = "",
    val slug: String = "",
    val name: String = "",
    @SerialName("city_or_regency") val cityOrRegency: String? = null,
    @SerialName("region_label") val regionLabel: String? = null,
    val description: String? = null,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("google_maps_url") val googleMapsUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("base_price_usd") val basePriceUsd: Double = 0.0,
    @SerialName("is_popular") val isPopular: Boolean = false,
    @SerialName("popular_order") val popularOrder: Int? = null,
    @SerialName("rating_avg") val ratingAvg: Double = 0.0,
    @SerialName("reviews_count") val reviewsCount: Int = 0,
    val provinces: NestedProvinceRef? = null
) {
    fun displayRegion(): String =
        regionLabel?.takeIf { it.isNotBlank() }
            ?: provinces?.name?.takeIf { it.isNotBlank() }
            ?: cityOrRegency?.takeIf { it.isNotBlank() }
            ?: "Indonesia"
}

@Serializable
data class DestinationImageDto(
    val id: String = "",
    @SerialName("destination_id") val destinationId: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("layout_slot") val layoutSlot: Int = 1,
    val caption: String? = null
)

@Serializable
data class WishlistDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("province_id") val provinceId: String? = null,
    @SerialName("destination_id") val destinationId: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class WishlistInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("province_id") val provinceId: String? = null,
    @SerialName("destination_id") val destinationId: String? = null
)

@Serializable
data class ReviewAuthorRef(
    val id: String = "",
    @SerialName("full_name") val fullName: String = "Traveler",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("reviews_count") val reviewsCount: Int = 0
)

@Serializable
data class ReviewPhotoDto(
    val id: String = "",
    @SerialName("review_id") val reviewId: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("display_order") val displayOrder: Int = 0
)

@Serializable
data class ReviewPhotoInsertDto(
    @SerialName("review_id") val reviewId: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("display_order") val displayOrder: Int = 0
)

@Serializable
data class ReviewDto(
    val id: String = "",
    @SerialName("destination_id") val destinationId: String = "",
    @SerialName("user_id") val userId: String = "",
    val rating: Int = 5,
    val comment: String? = null,
    val highlights: List<String> = emptyList(),
    @SerialName("likes_count") val likesCount: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    val profiles: ReviewAuthorRef? = null,
    @SerialName("review_photos") val reviewPhotos: List<ReviewPhotoDto> = emptyList(),
    val destinations: DestinationDto? = null
)

@Serializable
data class ReviewUpsertDto(
    @SerialName("destination_id") val destinationId: String,
    @SerialName("user_id") val userId: String,
    val rating: Int,
    val comment: String,
    val highlights: List<String> = emptyList()
)

@Serializable
data class ReviewLikeDto(
    @SerialName("review_id") val reviewId: String,
    @SerialName("user_id") val userId: String
)

enum class TripTab(val label: String) {
    ONGOING("Ongoing"),
    SCHEDULED("Scheduled"),
    HISTORY("History")
}

object TripStatusHelper {
    val highlightTags = listOf("Facility", "Cleanliness", "Price", "Service", "Beauty")

    val ongoingStatuses = listOf(
        "waiting_for_payment",
        "processing",
        "preparing",
        "on_the_way",
        "at_the_inn"
    )

    fun tabForStatus(status: String): TripTab = when (status) {
        "scheduled" -> TripTab.SCHEDULED
        "completed", "cancelled" -> TripTab.HISTORY
        else -> TripTab.ONGOING
    }

    fun statusLabel(status: String): String = when (status) {
        "waiting_for_payment" -> "Waiting for payment"
        "processing" -> "Processing"
        "preparing" -> "Preparing"
        "on_the_way" -> "On the way"
        "at_the_inn" -> "At the inn"
        "scheduled" -> "Scheduled"
        "completed" -> "Completed"
        "cancelled" -> "Cancelled"
        else -> status.replace('_', ' ').replaceFirstChar { it.uppercase() }
    }

    fun nextOngoingStatus(current: String): String? = when (current) {
        "waiting_for_payment" -> "processing"
        "processing" -> "preparing"
        "preparing" -> "on_the_way"
        "on_the_way" -> "at_the_inn"
        "at_the_inn" -> "completed"
        "scheduled" -> "waiting_for_payment"
        else -> null
    }
}

@Serializable
data class TripDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("destination_id") val destinationId: String = "",
    val status: String = "waiting_for_payment",
    @SerialName("booked_date") val bookedDate: String = "",
    @SerialName("scheduled_date") val scheduledDate: String? = null,
    @SerialName("completed_date") val completedDate: String? = null,
    @SerialName("guests_count") val guestsCount: Int = 1,
    @SerialName("total_price") val totalPrice: Double = 0.0,
    val currency: String = "USD",
    val notes: String? = null,
    @SerialName("parent_trip_id") val parentTripId: String? = null,
    val destinations: DestinationDto? = null
)

@Serializable
data class TripInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("destination_id") val destinationId: String,
    val status: String,
    @SerialName("booked_date") val bookedDate: String,
    @SerialName("scheduled_date") val scheduledDate: String? = null,
    @SerialName("guests_count") val guestsCount: Int = 1,
    @SerialName("total_price") val totalPrice: Double,
    val currency: String = "USD",
    val notes: String? = null
)

@Serializable
data class TripStatusUpdateDto(
    val status: String,
    @SerialName("completed_date") val completedDate: String? = null,
    @SerialName("scheduled_date") val scheduledDate: String? = null
)

@Serializable
data class SearchHistoryDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val query: String = "",
    @SerialName("input_method") val inputMethod: String = "text",
    @SerialName("searched_at") val searchedAt: String? = null
)

@Serializable
data class SearchHistoryInsertDto(
    @SerialName("user_id") val userId: String,
    val query: String,
    @SerialName("input_method") val inputMethod: String = "text"
)

@Serializable
data class CatalogSearchResultDto(
    @SerialName("entity_type") val entityType: String = "destination",
    val id: String = "",
    val slug: String = "",
    val title: String = "",
    val subtitle: String = "",
    @SerialName("image_url") val imageUrl: String? = null
)

@Serializable
data class ProfileSummaryDto(
    @SerialName("travelled_count") val travelledCount: Long = 0,
    @SerialName("planned_count") val plannedCount: Long = 0,
    @SerialName("wishlist_count") val wishlistCount: Long = 0
)

@Serializable
data class MonthlyTravelStatDto(
    @SerialName("month_num") val monthNum: Int = 1,
    @SerialName("month_label") val monthLabel: String = "Jan",
    @SerialName("travel_count") val travelCount: Long = 0
)

@Serializable
data class AppReportInsertDto(
    @SerialName("user_id") val userId: String,
    val message: String
)

@Serializable
data class AppReportDto(
    val id: String = "",
    @SerialName("user_id") val userId: String? = null,
    val message: String = "",
    val status: String = "open",
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class AppReportMediaInsertDto(
    @SerialName("report_id") val reportId: String,
    @SerialName("media_url") val mediaUrl: String,
    @SerialName("media_type") val mediaType: String = "image"
)

data class ProvinceDetailBundle(
    val province: ProvinceDto,
    val foods: List<ProvinceFoodDto>,
    val attractions: List<DestinationDto>
)

data class DestinationDetailBundle(
    val destination: DestinationDto,
    val collageImages: List<DestinationImageDto>,
    val reviews: List<ReviewDto>,
    val likedReviewIds: Set<String>
)

data class PublicUserProfileBundle(
    val profile: ProfileDto,
    val summary: ProfileSummaryDto,
    val statsByYear: Map<Int, List<MonthlyTravelStatDto>>,
    val reviews: List<ReviewDto>
)

object DateFormatUtils {
    private val figmaFormatter = DateTimeFormatter.ofPattern("MMM, d yyyy", Locale.ENGLISH)

    fun formatFigmaDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return try {
            val date = LocalDate.parse(isoDate.take(10))
            date.format(figmaFormatter)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatRelativeDays(isoTimestamp: String?): String {
        if (isoTimestamp.isNullOrBlank()) return "Recently"
        return try {
            val instant = runCatching { OffsetDateTime.parse(isoTimestamp).toInstant() }
                .getOrElse { Instant.parse(isoTimestamp) }
            val days = Duration.between(instant, Instant.now()).toDays().coerceAtLeast(0)
            when {
                days == 0L -> "Today"
                days == 1L -> "1 Day ago"
                days < 30L -> "$days Days ago"
                else -> "${days / 30} Months ago"
            }
        } catch (_: Exception) {
            "Recently"
        }
    }

    fun formatPrice(amount: Double, currency: String = "USD"): String {
        val rounded = if (amount % 1.0 == 0.0) amount.toInt().toString() else String.format(Locale.US, "%.2f", amount)
        return when (currency.uppercase(Locale.US)) {
            "IDR" -> "Rp ${amount.toLong() * 15500}"
            else -> "$$rounded"
        }
    }
}
