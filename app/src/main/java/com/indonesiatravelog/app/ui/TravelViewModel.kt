package com.indonesiatravelog.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.indonesiatravelog.app.data.AppReportDto
import com.indonesiatravelog.app.data.CatalogSearchResultDto
import com.indonesiatravelog.app.data.CuratedMediaCatalog
import com.indonesiatravelog.app.data.DestinationDetailBundle
import com.indonesiatravelog.app.data.DestinationDto
import com.indonesiatravelog.app.data.ErrorFormatter
import com.indonesiatravelog.app.data.IslandDto
import com.indonesiatravelog.app.data.MonthlyTravelStatDto
import com.indonesiatravelog.app.data.ProfileDto
import com.indonesiatravelog.app.data.ProfileSummaryDto
import com.indonesiatravelog.app.data.ProfileUpdateDto
import com.indonesiatravelog.app.data.ProvinceDetailBundle
import com.indonesiatravelog.app.data.ProvinceDto
import com.indonesiatravelog.app.data.PublicUserProfileBundle
import com.indonesiatravelog.app.data.SearchHistoryDto
import com.indonesiatravelog.app.data.SupabaseModule
import com.indonesiatravelog.app.data.ThemeMode
import com.indonesiatravelog.app.data.ThemePreferenceManager
import com.indonesiatravelog.app.data.TravelRepository
import com.indonesiatravelog.app.data.TripDto
import com.indonesiatravelog.app.data.TripTab
import com.indonesiatravelog.app.data.TripStatusHelper
import com.indonesiatravelog.app.data.WishlistDto
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface AuthSessionState {
    data object Initializing : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val needsProfileSetup: Boolean) : AuthSessionState
}

data class TravelUiState(
    val authState: AuthSessionState = AuthSessionState.Initializing,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isAuthBusy: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPublicProfileLoading: Boolean = false,
    val profile: ProfileDto? = null,
    val islands: List<IslandDto> = emptyList(),
    val provincesByIsland: Map<String, List<ProvinceDto>> = emptyMap(),
    val allProvinces: List<ProvinceDto> = emptyList(),
    val popularDestinations: List<DestinationDto> = emptyList(),
    val allDestinations: List<DestinationDto> = emptyList(),
    val wishlists: List<WishlistDto> = emptyList(),
    val trips: List<TripDto> = emptyList(),
    val selectedActivityTab: TripTab = TripTab.ONGOING,
    val searchHistory: List<SearchHistoryDto> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<CatalogSearchResultDto> = emptyList(),
    val isSearching: Boolean = false,
    val profileSummary: ProfileSummaryDto = ProfileSummaryDto(),
    val statsByYear: Map<Int, List<MonthlyTravelStatDto>> = emptyMap(),
    val selectedProvinceDetail: ProvinceDetailBundle? = null,
    val selectedDestinationDetail: DestinationDetailBundle? = null,
    val selectedPublicProfile: PublicUserProfileBundle? = null,
    val userReports: List<AppReportDto> = emptyList(),
    val message: String? = null
) {
    val wishlistProvinceIds: Set<String>
        get() = wishlists.mapNotNull { it.provinceId }.toSet()

    val wishlistDestinationIds: Set<String>
        get() = wishlists.mapNotNull { it.destinationId }.toSet()
}

object HybridSearchHelper {
    private val stopWords = setOf("in", "di", "ke", "the", "a", "an", "and", "of", "for", "at")

    fun mergeResults(
        query: String,
        remoteResults: List<CatalogSearchResultDto>,
        provinces: List<ProvinceDto>,
        destinations: List<DestinationDto>
    ): List<CatalogSearchResultDto> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return emptyList()

        val tokens = trimmed.split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in stopWords }
            .ifEmpty { listOf(trimmed) }

        val localDestinations = destinations.filter { dest ->
            val haystack = listOfNotNull(
                dest.name,
                dest.cityOrRegency,
                dest.regionLabel,
                dest.provinces?.name,
                dest.description
            ).joinToString(" ").lowercase()
            tokens.any { haystack.contains(it) } ||
                (trimmed.contains("beach") && haystack.contains("ancol")) ||
                (trimmed.contains("resort") && haystack.contains("bali"))
        }.map { dest ->
            CatalogSearchResultDto(
                entityType = "destination",
                id = dest.id,
                slug = dest.slug,
                title = dest.name,
                subtitle = dest.displayRegion(),
                imageUrl = CuratedMediaCatalog.resolveDestinationThumbnail(dest)
            )
        }

        val localProvinces = provinces.filter { prov ->
            val haystack = "${prov.name} ${prov.about.orEmpty()}".lowercase()
            tokens.any { haystack.contains(it) }
        }.map { prov ->
            CatalogSearchResultDto(
                entityType = "province",
                id = prov.id,
                slug = prov.slug,
                title = prov.name,
                subtitle = "Indonesia",
                imageUrl = CuratedMediaCatalog.resolveProvinceBanner(prov)
            )
        }

        val combined = LinkedHashMap<String, CatalogSearchResultDto>()
        (remoteResults + localDestinations + localProvinces).forEach { item ->
            val key = "${item.entityType}:${item.id}"
            if (!combined.containsKey(key)) {
                combined[key] = item
            }
        }
        return combined.values.take(30)
    }
}

class TravelViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TravelRepository = TravelRepository()
    private val themePrefs: ThemePreferenceManager = ThemePreferenceManager(application)

    private val _uiState = MutableStateFlow(
        TravelUiState(themeMode = themePrefs.themeMode.value)
    )
    val uiState: StateFlow<TravelUiState> = _uiState.asStateFlow()

    private var pendingProfileSetupAfterEmailSignUp = false

    val chartYears = listOf(
        LocalDate.now().year,
        LocalDate.now().year - 1,
        LocalDate.now().year - 2
    )

    init {
        observeThemeMode()
        observeAuthSession()
        loadPublicCatalog()
    }

    private fun observeThemeMode() {
        viewModelScope.launch {
            themePrefs.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
    }

    private fun observeAuthSession() {
        viewModelScope.launch {
            SupabaseModule.client.auth.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Initializing -> {
                        _uiState.update { it.copy(authState = AuthSessionState.Initializing) }
                    }
                    is SessionStatus.Authenticated -> {
                        val setupNeeded = pendingProfileSetupAfterEmailSignUp
                        _uiState.update {
                            it.copy(
                                authState = AuthSessionState.Authenticated(needsProfileSetup = setupNeeded),
                                isAuthBusy = false
                            )
                        }
                        refreshUserBundle()
                    }
                    is SessionStatus.NotAuthenticated,
                    is SessionStatus.RefreshFailure -> {
                        pendingProfileSetupAfterEmailSignUp = false
                        _uiState.update {
                            it.copy(
                                authState = AuthSessionState.Unauthenticated,
                                isAuthBusy = false,
                                profile = null,
                                wishlists = emptyList(),
                                trips = emptyList(),
                                searchHistory = emptyList(),
                                profileSummary = ProfileSummaryDto(),
                                statsByYear = emptyMap(),
                                userReports = emptyList()
                            )
                        }
                    }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(message = msg) }
    }

    fun selectActivityTab(tab: TripTab) {
        _uiState.update { it.copy(selectedActivityTab = tab) }
    }

    fun setThemeMode(mode: ThemeMode) {
        themePrefs.setThemeMode(mode)
        if (repository.currentUserId() != null && mode != ThemeMode.SYSTEM) {
            val isDark = mode == ThemeMode.DARK
            viewModelScope.launch {
                runCatching {
                    val updated = repository.updateProfile(ProfileUpdateDto(darkMode = isDark))
                    _uiState.update { it.copy(profile = updated) }
                }.onFailure { err ->
                    showMessage(ErrorFormatter.clean(err, "Tema diperbarui secara lokal."))
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            showMessage("Masukkan email yang valid dan password minimal 6 karakter.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true) }
            runCatching {
                pendingProfileSetupAfterEmailSignUp = false
                repository.signInWithEmail(email, password)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        message = ErrorFormatter.clean(err, "Gagal masuk. Periksa email dan password Anda.")
                    )
                }
            }
        }
    }

    fun signUpWithEmail(email: String, password: String, confirmPassword: String) {
        if (email.isBlank() || !email.contains("@")) {
            showMessage("Masukkan alamat email yang valid.")
            return
        }
        if (password.length < 6) {
            showMessage("Password minimal 6 karakter.")
            return
        }
        if (password != confirmPassword) {
            showMessage("Konfirmasi password tidak sama.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true) }
            runCatching {
                pendingProfileSetupAfterEmailSignUp = true
                val hasSession = repository.signUpWithEmail(email, password)
                if (!hasSession) {
                    pendingProfileSetupAfterEmailSignUp = false
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            message = "Akun dibuat! Silakan cek inbox email Anda untuk konfirmasi lalu login."
                        )
                    }
                }
            }.onFailure { err ->
                pendingProfileSetupAfterEmailSignUp = false
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        message = ErrorFormatter.clean(err, "Gagal mendaftarkan akun.")
                    )
                }
            }
        }
    }

    fun signInWithGoogle() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true) }
            runCatching {
                pendingProfileSetupAfterEmailSignUp = false
                repository.signInWithGoogle()
                _uiState.update { it.copy(isAuthBusy = false) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        message = ErrorFormatter.clean(err, "Gagal membuka login Google.")
                    )
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            runCatching { repository.signOut() }
                .onFailure { err -> showMessage(ErrorFormatter.clean(err, "Gagal keluar.")) }
        }
    }

    fun saveProfile(
        fullName: String,
        username: String,
        preferredCurrency: String,
        preferredLanguage: String,
        avatarBytes: ByteArray?,
        bannerBytes: ByteArray?,
        onCompleted: () -> Unit
    ) {
        if (fullName.isBlank()) {
            showMessage("Nama lengkap wajib diisi.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                val avatarUrl = avatarBytes?.let { repository.uploadUserMedia("avatars", it, "jpg") }
                    ?: _uiState.value.profile?.avatarUrl
                val bannerUrl = bannerBytes?.let { repository.uploadUserMedia("avatars", it, "jpg") }
                    ?: _uiState.value.profile?.bannerUrl

                val cleanUsername = username.trim().ifBlank { null }
                val updated = repository.updateProfile(
                    ProfileUpdateDto(
                        fullName = fullName.trim(),
                        username = cleanUsername,
                        avatarUrl = avatarUrl,
                        bannerUrl = bannerUrl,
                        preferredCurrency = preferredCurrency,
                        preferredLanguage = preferredLanguage
                    )
                )
                pendingProfileSetupAfterEmailSignUp = false
                _uiState.update {
                    it.copy(
                        profile = updated,
                        authState = AuthSessionState.Authenticated(needsProfileSetup = false),
                        isLoading = false,
                        message = "Profil berhasil disimpan"
                    )
                }
                onCompleted()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = ErrorFormatter.clean(err, "Gagal menyimpan profil.")
                    )
                }
            }
        }
    }

    fun updateSettings(
        notificationsEnabled: Boolean? = null,
        preferredCurrency: String? = null,
        preferredLanguage: String? = null
    ) {
        viewModelScope.launch {
            runCatching {
                val updated = repository.updateProfile(
                    ProfileUpdateDto(
                        notificationsEnabled = notificationsEnabled,
                        preferredCurrency = preferredCurrency,
                        preferredLanguage = preferredLanguage
                    )
                )
                _uiState.update { it.copy(profile = updated) }
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal menyimpan pengaturan."))
            }
        }
    }

    fun loadPublicCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                val islands = repository.getIslands()
                val popular = repository.getPopularDestinations()
                val provinces = repository.getAllProvinces()
                val destinations = repository.getAllDestinations()
                _uiState.update {
                    it.copy(
                        islands = islands,
                        popularDestinations = popular,
                        allProvinces = provinces,
                        allDestinations = destinations,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = ErrorFormatter.clean(err, "Gagal memuat katalog wisata.")
                    )
                }
            }
        }
    }

    fun refreshUserBundle() {
        viewModelScope.launch {
            runCatching { repository.getOrCreateProfile() }
                .onSuccess { p -> _uiState.update { it.copy(profile = p) } }

            runCatching { repository.getUserWishlists() }
                .onSuccess { w -> _uiState.update { it.copy(wishlists = w) } }

            runCatching { repository.getUserTrips() }
                .onSuccess { t -> _uiState.update { it.copy(trips = t) } }

            runCatching { repository.getSearchHistory() }
                .onSuccess { h -> _uiState.update { it.copy(searchHistory = h) } }

            runCatching { repository.getUserReports() }
                .onSuccess { r -> _uiState.update { it.copy(userReports = r) } }

            refreshProfileMetrics()
        }
    }

    fun refreshProfileMetrics() {
        viewModelScope.launch {
            runCatching { repository.getProfileSummary() }
                .onSuccess { summary -> _uiState.update { it.copy(profileSummary = summary) } }

            val loadedStats = mutableMapOf<Int, List<MonthlyTravelStatDto>>()
            chartYears.forEach { year ->
                runCatching { repository.getTravelStatistics(year) }
                    .onSuccess { list -> loadedStats[year] = list }
            }
            _uiState.update { it.copy(statsByYear = loadedStats) }
        }
    }

    fun loadProvincesForIsland(islandId: String, forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.provincesByIsland.containsKey(islandId)) return
        viewModelScope.launch {
            if (forceRefresh) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update { it.copy(isLoading = true) }
            }
            runCatching { repository.getProvincesByIsland(islandId) }
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            provincesByIsland = it.provincesByIsland + (islandId to list),
                            isLoading = false,
                            isRefreshing = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            message = ErrorFormatter.clean(err, "Gagal memuat daftar provinsi.")
                        )
                    }
                }
        }
    }

    fun loadProvinceDetail(provinceId: String, isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update { it.copy(isLoading = true, selectedProvinceDetail = null) }
            }
            runCatching { repository.getProvinceDetail(provinceId) }
                .onSuccess { bundle ->
                    _uiState.update {
                        it.copy(
                            selectedProvinceDetail = bundle,
                            isLoading = false,
                            isRefreshing = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            message = ErrorFormatter.clean(err, "Gagal memuat detail provinsi.")
                        )
                    }
                }
        }
    }

    fun loadDestinationDetail(destinationId: String, isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update { it.copy(isLoading = true, selectedDestinationDetail = null) }
            }
            runCatching { repository.getDestinationDetail(destinationId) }
                .onSuccess { bundle ->
                    _uiState.update {
                        it.copy(
                            selectedDestinationDetail = bundle,
                            isLoading = false,
                            isRefreshing = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            message = ErrorFormatter.clean(err, "Gagal memuat detail destinasi.")
                        )
                    }
                }
        }
    }

    fun loadPublicProfile(userId: String, isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update { it.copy(isPublicProfileLoading = true, selectedPublicProfile = null) }
            }
            runCatching { repository.getPublicUserProfile(userId, chartYears) }
                .onSuccess { bundle ->
                    _uiState.update {
                        it.copy(
                            selectedPublicProfile = bundle,
                            isPublicProfileLoading = false,
                            isRefreshing = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isPublicProfileLoading = false,
                            isRefreshing = false,
                            message = ErrorFormatter.clean(err, "Gagal memuat profil pengguna.")
                        )
                    }
                }
        }
    }

    fun refreshHome() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            runCatching {
                val islands = repository.getIslands()
                val popular = repository.getPopularDestinations()
                val provinces = repository.getAllProvinces()
                val destinations = repository.getAllDestinations()
                val profile = runCatching { repository.getOrCreateProfile() }.getOrNull()
                _uiState.update {
                    it.copy(
                        islands = islands,
                        popularDestinations = popular,
                        allProvinces = provinces,
                        allDestinations = destinations,
                        profile = profile ?: it.profile,
                        isRefreshing = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        message = ErrorFormatter.clean(err, "Gagal menyegarkan beranda.")
                    )
                }
            }
        }
    }

    fun refreshSearch() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            runCatching {
                val history = repository.getSearchHistory()
                val currentQuery = _uiState.value.searchQuery.trim()
                val merged = if (currentQuery.isNotEmpty()) {
                    val remote = runCatching { repository.searchCatalog(currentQuery) }.getOrDefault(emptyList())
                    HybridSearchHelper.mergeResults(
                        query = currentQuery,
                        remoteResults = remote,
                        provinces = _uiState.value.allProvinces,
                        destinations = _uiState.value.allDestinations
                    )
                } else {
                    emptyList()
                }
                _uiState.update {
                    it.copy(
                        searchHistory = history,
                        searchResults = merged,
                        isRefreshing = false
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun refreshActivity() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            runCatching { repository.getUserTrips() }
                .onSuccess { trips ->
                    _uiState.update { it.copy(trips = trips, isRefreshing = false) }
                    refreshProfileMetrics()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            message = ErrorFormatter.clean(err, "Gagal menyegarkan aktivitas.")
                        )
                    }
                }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            runCatching {
                val profile = runCatching { repository.getOrCreateProfile() }.getOrNull()
                val wishlists = runCatching { repository.getUserWishlists() }.getOrNull()
                val summary = runCatching { repository.getProfileSummary() }.getOrNull()
                val loadedStats = mutableMapOf<Int, List<MonthlyTravelStatDto>>()
                chartYears.forEach { year ->
                    runCatching { repository.getTravelStatistics(year) }
                        .onSuccess { list -> loadedStats[year] = list }
                }
                _uiState.update {
                    it.copy(
                        profile = profile ?: it.profile,
                        wishlists = wishlists ?: it.wishlists,
                        profileSummary = summary ?: it.profileSummary,
                        statsByYear = if (loadedStats.isNotEmpty()) loadedStats else it.statsByYear,
                        isRefreshing = false
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun toggleProvinceWishlist(provinceId: String) {
        viewModelScope.launch {
            runCatching {
                val added = repository.toggleProvinceWishlist(provinceId)
                val updated = repository.getUserWishlists()
                _uiState.update {
                    it.copy(
                        wishlists = updated,
                        message = if (added) "Ditambahkan ke Wishlist" else "Dihapus dari Wishlist"
                    )
                }
                refreshProfileMetrics()
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal memperbarui wishlist."))
            }
        }
    }

    fun toggleDestinationWishlist(destinationId: String) {
        viewModelScope.launch {
            runCatching {
                val added = repository.toggleDestinationWishlist(destinationId)
                val updated = repository.getUserWishlists()
                _uiState.update {
                    it.copy(
                        wishlists = updated,
                        message = if (added) "Destinasi disimpan ke Wishlist" else "Destinasi dihapus dari Wishlist"
                    )
                }
                refreshProfileMetrics()
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal memperbarui wishlist."))
            }
        }
    }

    fun toggleReviewLike(reviewId: String) {
        val currentBundle = _uiState.value.selectedDestinationDetail ?: return
        val currentlyLiked = currentBundle.likedReviewIds.contains(reviewId)
        viewModelScope.launch {
            runCatching {
                repository.toggleReviewLike(reviewId, currentlyLiked)
                val refreshed = repository.getDestinationDetail(currentBundle.destination.id)
                _uiState.update { it.copy(selectedDestinationDetail = refreshed) }
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal menyukai ulasan."))
            }
        }
    }

    fun submitReview(
        destinationId: String,
        rating: Int,
        comment: String,
        highlights: List<String>,
        photoBytesList: List<ByteArray>,
        onSuccess: () -> Unit
    ) {
        if (comment.isBlank()) {
            showMessage("Tuliskan pengalaman Anda terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                repository.submitOrUpdateReview(
                    destinationId = destinationId,
                    rating = rating,
                    comment = comment,
                    highlights = highlights,
                    photoBytesList = photoBytesList
                )
                val refreshed = repository.getDestinationDetail(destinationId)
                val refreshedProfile = repository.getOrCreateProfile()
                _uiState.update {
                    it.copy(
                        selectedDestinationDetail = refreshed,
                        profile = refreshedProfile,
                        isLoading = false,
                        message = "Review berhasil dikirim!"
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = ErrorFormatter.clean(err, "Gagal mengirim review.")
                    )
                }
            }
        }
    }

    fun bookTrip(
        destination: DestinationDto,
        scheduledDate: LocalDate?,
        guestsCount: Int,
        notes: String?,
        onBooked: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                val currency = _uiState.value.profile?.preferredCurrency ?: "USD"
                repository.createTrip(
                    destination = destination,
                    scheduledDate = scheduledDate,
                    guestsCount = guestsCount,
                    notes = notes,
                    currency = currency
                )
                val trips = repository.getUserTrips()
                val targetTab = if (scheduledDate != null) TripTab.SCHEDULED else TripTab.ONGOING
                _uiState.update {
                    it.copy(
                        trips = trips,
                        selectedActivityTab = targetTab,
                        isLoading = false,
                        message = if (scheduledDate != null) "Perjalanan dijadwalkan!" else "Booking berhasil dibuat!"
                    )
                }
                refreshProfileMetrics()
                onBooked()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = ErrorFormatter.clean(err, "Gagal membuat perjalanan.")
                    )
                }
            }
        }
    }

    fun advanceTripStatus(trip: TripDto) {
        val next = TripStatusHelper.nextOngoingStatus(trip.status) ?: return
        viewModelScope.launch {
            runCatching {
                repository.updateTripStatus(trip.id, next)
                val trips = repository.getUserTrips()
                val nextTab = TripStatusHelper.tabForStatus(next)
                _uiState.update {
                    it.copy(
                        trips = trips,
                        selectedActivityTab = nextTab,
                        message = "Status: ${TripStatusHelper.statusLabel(next)}"
                    )
                }
                refreshProfileMetrics()
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal memperbarui status."))
            }
        }
    }

    fun cancelTrip(tripId: String) {
        viewModelScope.launch {
            runCatching {
                repository.cancelTrip(tripId)
                val trips = repository.getUserTrips()
                _uiState.update {
                    it.copy(trips = trips, message = "Perjalanan dibatalkan.")
                }
                refreshProfileMetrics()
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal membatalkan perjalanan."))
            }
        }
    }

    fun rescheduleTrip(tripId: String, newDate: LocalDate) {
        viewModelScope.launch {
            runCatching {
                repository.rescheduleTrip(tripId, newDate)
                val trips = repository.getUserTrips()
                _uiState.update {
                    it.copy(trips = trips, message = "Jadwal perjalanan berhasil diubah!")
                }
                refreshProfileMetrics()
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal mengubah jadwal."))
            }
        }
    }

    fun repeatTrip(tripId: String) {
        viewModelScope.launch {
            runCatching {
                repository.repeatTrip(tripId)
                val trips = repository.getUserTrips()
                _uiState.update {
                    it.copy(
                        trips = trips,
                        selectedActivityTab = TripTab.ONGOING,
                        message = "Perjalanan dipesan ulang di tab Ongoing!"
                    )
                }
                refreshProfileMetrics()
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal memesan ulang."))
            }
        }
    }

    fun updateSearchQuery(query: String, recordHistory: Boolean = false, inputMethod: String = "text") {
        _uiState.update { it.copy(searchQuery = query) }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val remote = runCatching {
                if (recordHistory) {
                    repository.recordSearchQuery(trimmed, inputMethod)
                    val history = repository.getSearchHistory()
                    _uiState.update { it.copy(searchHistory = history) }
                }
                repository.searchCatalog(trimmed)
            }.getOrDefault(emptyList())

            val merged = HybridSearchHelper.mergeResults(
                query = trimmed,
                remoteResults = remote,
                provinces = _uiState.value.allProvinces,
                destinations = _uiState.value.allDestinations
            )
            _uiState.update { it.copy(searchResults = merged, isSearching = false) }
        }
    }

    fun deleteSearchHistoryItem(historyId: String) {
        viewModelScope.launch {
            runCatching {
                repository.deleteSearchHistoryItem(historyId)
                val history = repository.getSearchHistory()
                _uiState.update { it.copy(searchHistory = history) }
            }
        }
    }

    fun clearAllSearchHistory() {
        viewModelScope.launch {
            runCatching {
                repository.clearAllSearchHistory()
                _uiState.update { it.copy(searchHistory = emptyList()) }
            }.onFailure { err ->
                showMessage(ErrorFormatter.clean(err, "Gagal menghapus riwayat pencarian."))
            }
        }
    }

    fun loadUserReports() {
        viewModelScope.launch {
            runCatching { repository.getUserReports() }
                .onSuccess { list -> _uiState.update { it.copy(userReports = list) } }
        }
    }

    fun submitAppReport(
        message: String,
        mediaBytesList: List<Pair<ByteArray, String>>,
        onSuccess: () -> Unit
    ) {
        if (message.isBlank()) {
            showMessage("Tuliskan laporan Anda terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                repository.submitAppReport(message, mediaBytesList)
                val reports = runCatching { repository.getUserReports() }.getOrDefault(_uiState.value.userReports)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userReports = reports,
                        message = "Terima kasih! Laporan Anda telah terkirim."
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = ErrorFormatter.clean(err, "Gagal mengirim laporan.")
                    )
                }
            }
        }
    }
}
