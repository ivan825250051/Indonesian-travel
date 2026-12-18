package com.indonesiatravelog.app.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.LocalDate
import java.util.UUID

class TravelRepository(
    private val client: SupabaseClient = SupabaseModule.client
) {
    fun currentUserId(): String? = client.auth.currentUserOrNull()?.id

    fun currentUserEmail(): String? = client.auth.currentUserOrNull()?.email

    suspend fun signInWithEmail(emailInput: String, passwordInput: String) {
        client.auth.signInWith(Email) {
            email = emailInput.trim()
            password = passwordInput
        }
    }

    suspend fun signUpWithEmail(emailInput: String, passwordInput: String): Boolean {
        client.auth.signUpWith(Email) {
            email = emailInput.trim()
            password = passwordInput
        }
        return client.auth.currentSessionOrNull() != null
    }

    suspend fun signInWithGoogle() {
        client.auth.signInWith(Google)
    }

    suspend fun signOut() {
        client.auth.signOut()
    }

    suspend fun getOrCreateProfile(): ProfileDto? {
        val user = client.auth.currentUserOrNull() ?: return null
        val existing = client.from("profiles")
            .select {
                filter { eq("id", user.id) }
            }
            .decodeList<ProfileDto>()
            .firstOrNull()

        if (existing != null) return existing

        val defaultName = user.email?.substringBefore('@')?.takeIf { it.isNotBlank() } ?: "Traveler"
        return client.from("profiles")
            .upsert(ProfileDto(id = user.id, fullName = defaultName)) {
                select()
            }
            .decodeSingle<ProfileDto>()
    }

    suspend fun updateProfile(update: ProfileUpdateDto): ProfileDto {
        val existing = getOrCreateProfile() ?: error("Sesi pengguna belum aktif")
        val patch = buildJsonObject {
            update.username?.let { put("username", it) }
            update.fullName?.takeIf { it.isNotBlank() }?.let { put("full_name", it) }
            update.avatarUrl?.let { put("avatar_url", it) }
            update.bannerUrl?.let { put("banner_url", it) }
            update.darkMode?.let { put("dark_mode", it) }
            update.preferredLanguage?.let { put("preferred_language", it) }
            update.preferredCurrency?.let { put("preferred_currency", it) }
            update.notificationsEnabled?.let { put("notifications_enabled", it) }
        }
        if (patch.isEmpty()) return existing

        return client.from("profiles")
            .update(patch) {
                filter { eq("id", existing.id) }
                select()
            }
            .decodeSingle<ProfileDto>()
    }

    suspend fun uploadUserMedia(bucket: String, bytes: ByteArray, ext: String = "jpg"): String {
        val userId = currentUserId() ?: error("Sesi pengguna belum aktif")
        val fileName = "${UUID.randomUUID()}.$ext"
        val objectPath = "$userId/$fileName"
        client.storage.from(bucket).upload(path = objectPath, data = bytes) {
            upsert = true
        }
        return if (bucket == "report-media") {
            objectPath
        } else {
            client.storage.from(bucket).publicUrl(objectPath)
        }
    }

    suspend fun getIslands(): List<IslandDto> =
        client.from("islands")
            .select {
                order("display_order", Order.ASCENDING)
            }
            .decodeList<IslandDto>()

    suspend fun getProvincesByIsland(islandId: String): List<ProvinceDto> =
        client.from("provinces")
            .select {
                filter { eq("island_id", islandId) }
                order("display_order", Order.ASCENDING)
            }
            .decodeList<ProvinceDto>()

    suspend fun getAllProvinces(): List<ProvinceDto> =
        client.from("provinces")
            .select {
                order("name", Order.ASCENDING)
            }
            .decodeList<ProvinceDto>()

    suspend fun getPopularDestinations(): List<DestinationDto> =
        client.from("destinations")
            .select(columns = Columns.raw("*, provinces(id, name, slug)")) {
                filter { eq("is_popular", true) }
                order("popular_order", Order.ASCENDING)
            }
            .decodeList<DestinationDto>()

    suspend fun getAllDestinations(): List<DestinationDto> =
        client.from("destinations")
            .select(columns = Columns.raw("*, provinces(id, name, slug)")) {
                order("name", Order.ASCENDING)
            }
            .decodeList<DestinationDto>()

    suspend fun getProvinceDetail(provinceId: String): ProvinceDetailBundle {
        val province = client.from("provinces")
            .select {
                filter { eq("id", provinceId) }
            }
            .decodeSingle<ProvinceDto>()

        val foods = runCatching {
            client.from("province_foods")
                .select {
                    filter { eq("province_id", provinceId) }
                    order("display_order", Order.ASCENDING)
                }
                .decodeList<ProvinceFoodDto>()
        }.getOrDefault(emptyList())

        val attractions = runCatching {
            client.from("destinations")
                .select(columns = Columns.raw("*, provinces(id, name, slug)")) {
                    filter { eq("province_id", provinceId) }
                    order("name", Order.ASCENDING)
                }
                .decodeList<DestinationDto>()
        }.getOrDefault(emptyList())

        return ProvinceDetailBundle(
            province = province,
            foods = CuratedMediaCatalog.resolveProvinceFoods(province, foods),
            attractions = attractions
        )
    }

    suspend fun getDestinationDetail(destinationId: String): DestinationDetailBundle {
        val destination = client.from("destinations")
            .select(columns = Columns.raw("*, provinces(id, name, slug)")) {
                filter { eq("id", destinationId) }
            }
            .decodeSingle<DestinationDto>()

        val images = runCatching {
            client.from("destination_images")
                .select {
                    filter { eq("destination_id", destinationId) }
                    order("layout_slot", Order.ASCENDING)
                }
                .decodeList<DestinationImageDto>()
        }.getOrDefault(emptyList())

        val reviews = runCatching {
            client.from("reviews")
                .select(
                    columns = Columns.raw(
                        "*, profiles:profiles!reviews_user_id_fkey(id, full_name, avatar_url, reviews_count), review_photos(id, review_id, image_url, display_order)"
                    )
                ) {
                    filter { eq("destination_id", destinationId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<ReviewDto>()
        }.getOrDefault(emptyList())

        val userId = currentUserId()
        val likedIds = if (userId != null && reviews.isNotEmpty()) {
            runCatching {
                client.from("review_likes")
                    .select {
                        filter { eq("user_id", userId) }
                    }
                    .decodeList<ReviewLikeDto>()
                    .map { it.reviewId }
                    .toSet()
            }.getOrDefault(emptySet())
        } else {
            emptySet()
        }

        return DestinationDetailBundle(
            destination = destination,
            collageImages = CuratedMediaCatalog.resolveDestinationCollage(destination, images),
            reviews = reviews,
            likedReviewIds = likedIds
        )
    }

    suspend fun getUserWishlists(): List<WishlistDto> {
        val userId = currentUserId() ?: return emptyList()
        return client.from("wishlists")
            .select {
                filter { eq("user_id", userId) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<WishlistDto>()
    }

    suspend fun toggleProvinceWishlist(provinceId: String): Boolean {
        val userId = currentUserId() ?: error("Silakan login untuk menyimpan wishlist")
        val existing = client.from("wishlists")
            .select {
                filter {
                    eq("user_id", userId)
                    eq("province_id", provinceId)
                }
            }
            .decodeList<WishlistDto>()
            .firstOrNull()

        return if (existing != null) {
            client.from("wishlists").delete {
                filter { eq("id", existing.id) }
            }
            false
        } else {
            client.from("wishlists").insert(
                WishlistInsertDto(userId = userId, provinceId = provinceId)
            )
            true
        }
    }

    suspend fun toggleDestinationWishlist(destinationId: String): Boolean {
        val userId = currentUserId() ?: error("Silakan login untuk menyimpan wishlist")
        val existing = client.from("wishlists")
            .select {
                filter {
                    eq("user_id", userId)
                    eq("destination_id", destinationId)
                }
            }
            .decodeList<WishlistDto>()
            .firstOrNull()

        return if (existing != null) {
            client.from("wishlists").delete {
                filter { eq("id", existing.id) }
            }
            false
        } else {
            client.from("wishlists").insert(
                WishlistInsertDto(userId = userId, destinationId = destinationId)
            )
            true
        }
    }

    suspend fun submitOrUpdateReview(
        destinationId: String,
        rating: Int,
        comment: String,
        highlights: List<String>,
        photoBytesList: List<ByteArray>
    ) {
        val userId = currentUserId() ?: error("Silakan login untuk mengirim review")
        getOrCreateProfile()
        val existing = client.from("reviews")
            .select {
                filter {
                    eq("destination_id", destinationId)
                    eq("user_id", userId)
                }
            }
            .decodeList<ReviewDto>()
            .firstOrNull()

        val payload = ReviewUpsertDto(
            destinationId = destinationId,
            userId = userId,
            rating = rating.coerceIn(1, 5),
            comment = comment.trim(),
            highlights = highlights.distinct()
        )

        val savedReview = if (existing != null) {
            client.from("reviews")
                .update(payload) {
                    filter { eq("id", existing.id) }
                    select()
                }
                .decodeSingle<ReviewDto>()
        } else {
            client.from("reviews")
                .insert(payload) {
                    select()
                }
                .decodeSingle<ReviewDto>()
        }

        photoBytesList.forEachIndexed { idx, bytes ->
            val publicUrl = uploadUserMedia(bucket = "review-photos", bytes = bytes, ext = "jpg")
            client.from("review_photos").insert(
                ReviewPhotoInsertDto(
                    reviewId = savedReview.id,
                    imageUrl = publicUrl,
                    displayOrder = idx + 1
                )
            )
        }
    }

    suspend fun toggleReviewLike(reviewId: String, currentlyLiked: Boolean): Boolean {
        val userId = currentUserId() ?: error("Silakan login untuk menyukai ulasan")
        return if (currentlyLiked) {
            client.from("review_likes").delete {
                filter {
                    eq("review_id", reviewId)
                    eq("user_id", userId)
                }
            }
            false
        } else {
            client.from("review_likes").insert(
                ReviewLikeDto(reviewId = reviewId, userId = userId)
            )
            true
        }
    }

    suspend fun getSearchHistory(): List<SearchHistoryDto> {
        val userId = currentUserId() ?: return emptyList()
        return client.from("search_histories")
            .select {
                filter { eq("user_id", userId) }
                order("searched_at", Order.DESCENDING)
                limit(20)
            }
            .decodeList<SearchHistoryDto>()
    }

    suspend fun recordSearchQuery(query: String, inputMethod: String = "text") {
        val trimmed = query.trim()
        val userId = currentUserId()
        if (trimmed.isEmpty() || userId == null) return

        client.from("search_histories").delete {
            filter {
                eq("user_id", userId)
                eq("query", trimmed)
            }
        }
        client.from("search_histories").insert(
            SearchHistoryInsertDto(
                userId = userId,
                query = trimmed,
                inputMethod = inputMethod
            )
        )
    }

    suspend fun deleteSearchHistoryItem(historyId: String) {
        client.from("search_histories").delete {
            filter { eq("id", historyId) }
        }
    }

    suspend fun clearAllSearchHistory() {
        val userId = currentUserId() ?: return
        client.from("search_histories").delete {
            filter { eq("user_id", userId) }
        }
    }

    suspend fun searchCatalog(query: String): List<CatalogSearchResultDto> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return client.postgrest.rpc(
            function = "search_travel_catalog",
            parameters = buildJsonObject {
                put("p_query", trimmed)
            }
        ).decodeList<CatalogSearchResultDto>()
    }

    suspend fun getUserTrips(): List<TripDto> {
        val userId = currentUserId() ?: return emptyList()
        return client.from("trips")
            .select(columns = Columns.raw("*, destinations(*, provinces(id, name, slug))")) {
                filter { eq("user_id", userId) }
                order("booked_date", Order.DESCENDING)
            }
            .decodeList<TripDto>()
    }

    suspend fun createTrip(
        destination: DestinationDto,
        scheduledDate: LocalDate?,
        guestsCount: Int,
        notes: String?,
        currency: String
    ): TripDto {
        val userId = currentUserId() ?: error("Silakan login untuk memesan perjalanan")
        getOrCreateProfile()
        val status = if (scheduledDate != null) "scheduled" else "waiting_for_payment"
        val total = destination.basePriceUsd * guestsCount.coerceAtLeast(1)

        return client.from("trips")
            .insert(
                TripInsertDto(
                    userId = userId,
                    destinationId = destination.id,
                    status = status,
                    bookedDate = LocalDate.now().toString(),
                    scheduledDate = scheduledDate?.toString(),
                    guestsCount = guestsCount.coerceAtLeast(1),
                    totalPrice = total,
                    currency = currency,
                    notes = notes?.takeIf { it.isNotBlank() }
                )
            ) {
                select()
            }
            .decodeSingle<TripDto>()
    }

    suspend fun updateTripStatus(tripId: String, newStatus: String) {
        val patch = buildJsonObject {
            put("status", newStatus)
            if (newStatus == "completed") {
                put("completed_date", LocalDate.now().toString())
            }
        }
        client.from("trips").update(patch) {
            filter { eq("id", tripId) }
        }
    }

    suspend fun cancelTrip(tripId: String) {
        val patch = buildJsonObject {
            put("status", "cancelled")
        }
        client.from("trips").update(patch) {
            filter { eq("id", tripId) }
        }
    }

    suspend fun rescheduleTrip(tripId: String, newScheduledDate: LocalDate) {
        val patch = buildJsonObject {
            put("status", "scheduled")
            put("scheduled_date", newScheduledDate.toString())
        }
        client.from("trips").update(patch) {
            filter { eq("id", tripId) }
        }
    }

    suspend fun repeatTrip(tripId: String, scheduledDate: LocalDate? = null): String =
        client.postgrest.rpc(
            function = "repeat_trip",
            parameters = buildJsonObject {
                put("p_trip_id", tripId)
                if (scheduledDate != null) {
                    put("p_scheduled_date", scheduledDate.toString())
                }
            }
        ).decodeAs<String>()

    suspend fun getProfileSummary(): ProfileSummaryDto {
        if (currentUserId() == null) return ProfileSummaryDto()
        return client.postgrest.rpc("get_profile_summary")
            .decodeList<ProfileSummaryDto>()
            .firstOrNull()
            ?: ProfileSummaryDto()
    }

    suspend fun getTravelStatistics(year: Int): List<MonthlyTravelStatDto> {
        if (currentUserId() == null) return emptyList()
        return client.postgrest.rpc(
            function = "get_travel_statistics",
            parameters = buildJsonObject {
                put("p_year", year)
            }
        ).decodeList<MonthlyTravelStatDto>()
    }

    suspend fun getPublicUserProfile(userId: String, years: List<Int>): PublicUserProfileBundle {
        val profile = client.from("profiles")
            .select {
                filter { eq("id", userId) }
            }
            .decodeList<ProfileDto>()
            .firstOrNull()
            ?: ProfileDto(id = userId, fullName = "Traveler")

        val reviews = runCatching {
            client.from("reviews")
                .select(
                    columns = Columns.raw(
                        "*, profiles:profiles!reviews_user_id_fkey(id, full_name, avatar_url, reviews_count), review_photos(id, review_id, image_url, display_order), destinations(*, provinces(id, name, slug))"
                    )
                ) {
                    filter { eq("user_id", userId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<ReviewDto>()
        }.getOrDefault(emptyList())

        val isSelf = currentUserId() == userId
        val summary = if (isSelf) {
            runCatching { getProfileSummary() }.getOrElse { ProfileSummaryDto() }
        } else {
            runCatching {
                client.postgrest.rpc(
                    function = "get_public_profile_summary",
                    parameters = buildJsonObject { put("p_user_id", userId) }
                ).decodeList<ProfileSummaryDto>().firstOrNull()
            }.getOrNull() ?: ProfileSummaryDto(
                travelledCount = reviews.size.toLong(),
                plannedCount = 0L,
                wishlistCount = 0L
            )
        }

        val statsByYear = mutableMapOf<Int, List<MonthlyTravelStatDto>>()
        years.forEach { year ->
            val stats = if (isSelf) {
                runCatching { getTravelStatistics(year) }.getOrNull()
            } else {
                runCatching {
                    client.postgrest.rpc(
                        function = "get_public_travel_statistics",
                        parameters = buildJsonObject {
                            put("p_user_id", userId)
                            put("p_year", year)
                        }
                    ).decodeList<MonthlyTravelStatDto>()
                }.getOrNull()
            }
            if (stats != null) {
                statsByYear[year] = stats
            }
        }

        return PublicUserProfileBundle(
            profile = profile,
            summary = summary,
            statsByYear = statsByYear,
            reviews = reviews
        )
    }

    suspend fun submitAppReport(
        message: String,
        mediaBytesList: List<Pair<ByteArray, String>>
    ): AppReportDto {
        val userId = currentUserId() ?: error("Silakan login untuk mengirim laporan")
        val report = client.from("app_reports")
            .insert(AppReportInsertDto(userId = userId, message = message.trim())) {
                select()
            }
            .decodeSingle<AppReportDto>()

        mediaBytesList.forEach { (bytes, mediaType) ->
            val ext = if (mediaType == "video") "mp4" else "jpg"
            val path = uploadUserMedia(bucket = "report-media", bytes = bytes, ext = ext)
            client.from("app_report_media").insert(
                AppReportMediaInsertDto(
                    reportId = report.id,
                    mediaUrl = path,
                    mediaType = mediaType
                )
            )
        }
        return report
    }

    suspend fun getUserReports(): List<AppReportDto> {
        val userId = currentUserId() ?: return emptyList()
        return client.from("app_reports")
            .select {
                filter { eq("user_id", userId) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<AppReportDto>()
    }
}
